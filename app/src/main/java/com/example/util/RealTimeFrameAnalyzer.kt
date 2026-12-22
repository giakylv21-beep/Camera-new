package com.example.util

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.example.model.ClutterEdge
import com.example.model.CoachArrow
import com.example.model.CompositionGridType
import com.example.model.HighlightStatus
import com.example.model.LiveCompositionTelemetry
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt

class RealTimeFrameAnalyzer(
    private val getRollDegrees: () -> Float,
    private val getPitchDegrees: () -> Float,
    private val getSelectedGrid: () -> CompositionGridType,
    private val isContextGridAuto: () -> Boolean,
    private val onTelemetry: (LiveCompositionTelemetry) -> Unit
) : ImageAnalysis.Analyzer {

    private var lastAnalyzedMs = 0L

    override fun analyze(image: ImageProxy) {
        val now = System.currentTimeMillis()
        if (now - lastAnalyzedMs < 110L) {
            image.close()
            return
        }
        lastAnalyzedMs = now

        try {
            val yPlane = image.planes.firstOrNull()
            if (yPlane == null) {
                image.close()
                return
            }

            val buffer = yPlane.buffer
            val rowStride = yPlane.rowStride
            val pixelStride = yPlane.pixelStride
            val width = image.width
            val height = image.height
            val rotation = image.imageInfo.rotationDegrees

            val bins = IntArray(24)
            var totalSamples = 0
            var clippedBright = 0
            var darkShadows = 0
            var weightedX = 0f
            var weightedY = 0f
            var weightSum = 0f

            var leftBorderEnergy = 0f
            var rightBorderEnergy = 0f
            var topBorderEnergy = 0f
            var borderCount = 0

            val stepX = (width / 28).coerceAtLeast(4)
            val stepY = (height / 28).coerceAtLeast(4)

            var prevRowLum = IntArray(width / stepX + 2)
            var rowIndex = 0

            var y = 0
            while (y < height - stepY) {
                var colIndex = 0
                var prevLum = 128
                var x = 0
                while (x < width - stepX) {
                    val idx = y * rowStride + x * pixelStride
                    if (idx in 0 until buffer.limit()) {
                        val lum = buffer.get(idx).toInt() and 0xFF
                        val bin = (lum * 24 / 256).coerceIn(0, 23)
                        bins[bin]++
                        totalSamples++
                        if (lum >= 242) clippedBright++
                        if (lum <= 32) darkShadows++

                        // Compute local edge/contrast energy as proxy for visual saliency
                        val dx = abs(lum - prevLum)
                        val dy = if (rowIndex > 0 && colIndex < prevRowLum.size) abs(lum - prevRowLum[colIndex]) else 0
                        val energy = (dx + dy).toFloat()

                        // Map coordinates according to sensor rotation so HUD aligns with upright screen
                        val rawNx = x.toFloat() / width
                        val rawNy = y.toFloat() / height
                        val (nx, ny) = when (rotation) {
                            90 -> (1f - rawNy) to rawNx
                            180 -> (1f - rawNx) to (1f - rawNy)
                            270 -> rawNy to (1f - rawNx)
                            else -> rawNx to rawNy
                        }

                        if (energy > 18f) {
                            weightedX += nx * energy
                            weightedY += ny * energy
                            weightSum += energy
                        }

                        if (nx < 0.08f) {
                            leftBorderEnergy += energy
                            borderCount++
                        } else if (nx > 0.92f) {
                            rightBorderEnergy += energy
                        }
                        if (ny < 0.08f) {
                            topBorderEnergy += energy
                        }

                        prevLum = lum
                        if (colIndex < prevRowLum.size) {
                            prevRowLum[colIndex] = lum
                        }
                    }
                    colIndex++
                    x += stepX
                }
                rowIndex++
                y += stepY
            }

            val maxBin = bins.maxOrNull()?.coerceAtLeast(1) ?: 1
            val normalizedHistogram = bins.map { (it.toFloat() / maxBin).coerceIn(0.05f, 1f) }

            val brightRatio = if (totalSamples > 0) clippedBright.toFloat() / totalSamples else 0f
            val darkRatio = if (totalSamples > 0) darkShadows.toFloat() / totalSamples else 0f
            val highlightStatus = when {
                brightRatio > 0.16f -> HighlightStatus.OVEREXPOSED
                brightRatio > 0.08f && darkRatio > 0.35f -> HighlightStatus.BACKLIT
                darkRatio in 0.15f..0.40f && brightRatio < 0.08f -> HighlightStatus.GOLDEN_CONTRAST
                else -> HighlightStatus.BALANCED
            }

            val normFactor = borderCount.coerceAtLeast(1).toFloat()
            val clutterEdge = when {
                leftBorderEnergy / normFactor > 28f -> ClutterEdge.LEFT
                rightBorderEnergy / normFactor > 28f -> ClutterEdge.RIGHT
                topBorderEnergy / normFactor > 30f -> ClutterEdge.TOP
                else -> ClutterEdge.NONE
            }

            val subjX = if (weightSum > 1f) (weightedX / weightSum).coerceIn(0.1f, 0.9f) else 0.5f
            val subjY = if (weightSum > 1f) (weightedY / weightSum).coerceIn(0.1f, 0.9f) else 0.5f

            val roll = getRollDegrees()
            val pitch = getPitchDegrees()
            val levelLocked = abs(roll) <= 2.2f

            val activeGrid = getSelectedGrid()
            val suggestedGrid = if (isContextGridAuto()) {
                when {
                    abs(subjX - 0.5f) < 0.08f && abs(subjY - 0.5f) < 0.08f -> CompositionGridType.SYMMETRY
                    clutterEdge != ClutterEdge.NONE -> CompositionGridType.FRAME_IN_FRAME
                    highlightStatus == HighlightStatus.GOLDEN_CONTRAST -> CompositionGridType.GOLDEN_RATIO
                    else -> CompositionGridType.RULE_OF_THIRDS
                }
            } else {
                activeGrid
            }

            // Nearest Rule of Thirds / Golden power point
            val anchors = listOf(
                0.333f to 0.333f,
                0.667f to 0.333f,
                0.333f to 0.667f,
                0.667f to 0.667f
            )
            val nearest = anchors.minBy { (ax, ay) -> hypot(subjX - ax, subjY - ay) }
            val distToPowerPoint = hypot(subjX - nearest.first, subjY - nearest.second)
            val compositionLocked = levelLocked && distToPowerPoint < 0.14f && clutterEdge == ClutterEdge.NONE

            val arrow = when {
                roll > 2.8f -> CoachArrow.LEVEL_CCW
                roll < -2.8f -> CoachArrow.LEVEL_CW
                subjX < nearest.first - 0.11f -> CoachArrow.MOVE_LEFT
                subjX > nearest.first + 0.11f -> CoachArrow.MOVE_RIGHT
                subjY < nearest.second - 0.11f -> CoachArrow.TILT_UP
                subjY > nearest.second + 0.11f -> CoachArrow.TILT_DOWN
                else -> CoachArrow.NONE
            }

            val microTip = when {
                compositionLocked -> "Khớp bố cục chuẩn — Bấm máy!"
                !levelLocked -> "Cân bằng lại đường chân trời"
                clutterEdge == ClutterEdge.LEFT -> "Dịch máy tránh vật thừa mép trái"
                clutterEdge == ClutterEdge.RIGHT -> "Tránh vật thể nhiễu bên mép phải"
                clutterEdge == ClutterEdge.TOP -> "Hạ thấp góc tránh rối phía trên"
                highlightStatus == HighlightStatus.OVEREXPOSED -> "Giảm EV tránh vùng cháy sáng"
                highlightStatus == HighlightStatus.BACKLIT -> "Xoay nhẹ góc tránh ngược sáng"
                arrow == CoachArrow.MOVE_LEFT -> "Dịch máy sang trái vào điểm mạnh"
                arrow == CoachArrow.MOVE_RIGHT -> "Dịch máy sang phải vào điểm mạnh"
                arrow == CoachArrow.TILT_UP -> "Nâng góc máy cân đối điểm 1/3"
                arrow == CoachArrow.TILT_DOWN -> "Hạ thấp góc lấy tiền cảnh"
                else -> "Ánh sáng đẹp — sẵn sàng lấy nét"
            }

            onTelemetry(
                LiveCompositionTelemetry(
                    histogram = normalizedHistogram,
                    rollDegrees = roll,
                    pitchDegrees = pitch,
                    isLevelLocked = levelLocked,
                    highlightStatus = highlightStatus,
                    clutterEdge = clutterEdge,
                    suggestedGrid = suggestedGrid,
                    subjectNormX = subjX,
                    subjectNormY = subjY,
                    isCompositionLocked = compositionLocked,
                    microTip = microTip,
                    arrow = arrow,
                    sceneTag = suggestedGrid.labelVi
                )
            )
        } finally {
            image.close()
        }
    }
}

class HorizonSensorManager(private val context: Context) {
    fun observeAngles(): Flow<Pair<Float, Float>> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? android.view.WindowManager
        if (sensorManager == null || accelerometer == null) {
            trySend(0f to 0f)
            awaitClose { }
            return@callbackFlow
        }

        var smoothRoll = 0f
        var smoothPitch = 0f
        val alpha = 0.18f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val ax = event.values[0]
                val ay = event.values[1]
                val az = event.values[2]
                @Suppress("DEPRECATION")
                val displayRotation = windowManager?.defaultDisplay?.rotation ?: android.view.Surface.ROTATION_0
                val rollRad = when (displayRotation) {
                    android.view.Surface.ROTATION_90 -> atan2(-ay.toDouble(), ax.toDouble())
                    android.view.Surface.ROTATION_180 -> atan2(-ax.toDouble(), -ay.toDouble())
                    android.view.Surface.ROTATION_270 -> atan2(ay.toDouble(), -ax.toDouble())
                    else -> atan2(ax.toDouble(), ay.toDouble())
                }
                val pitchRad = atan2(az.toDouble(), sqrt((ax * ax + ay * ay).toDouble()))
                val rawRoll = Math.toDegrees(rollRad).toFloat().coerceIn(-45f, 45f)
                val rawPitch = Math.toDegrees(pitchRad).toFloat().coerceIn(-45f, 45f)
                smoothRoll += alpha * (rawRoll - smoothRoll)
                smoothPitch += alpha * (rawPitch - smoothPitch)
                trySend(smoothRoll to smoothPitch)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        awaitClose { sensorManager.unregisterListener(listener) }
    }
}
