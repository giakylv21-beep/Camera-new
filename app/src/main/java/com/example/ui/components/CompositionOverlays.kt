package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.model.AspectRatioPreset
import com.example.model.CompositionGridType
import com.example.ui.theme.BrassGold
import com.example.ui.theme.OpticalMint
import com.example.ui.theme.RangefinderRed
import kotlin.math.abs

@Composable
fun CompositionGridOverlay(
    gridType: CompositionGridType,
    baseColor: Color,
    strokeWidthDp: Float,
    opacity: Float,
    isCompositionLocked: Boolean,
    subjectNormX: Float,
    subjectNormY: Float,
    showSubjectGhostGuide: Boolean,
    modifier: Modifier = Modifier,
    aspectRatio: AspectRatioPreset = AspectRatioPreset.RATIO_FULL
) {
    val activeColor by animateColorAsState(
        targetValue = if (isCompositionLocked) OpticalMint else baseColor,
        animationSpec = tween(220),
        label = "gridColor"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val totalW = size.width
        val totalH = size.height
        val strokePx = strokeWidthDp.dp.toPx()
        val clampedOpacity = opacity.coerceIn(0.1f, 1f)
        val lineColor = activeColor.copy(alpha = clampedOpacity)
        val subtleColor = activeColor.copy(alpha = (clampedOpacity * 0.48f).coerceIn(0.05f, 0.72f))

        val isLandscape = totalW > totalH
        val targetAspect: Float? = when (aspectRatio) {
            AspectRatioPreset.RATIO_FULL -> null
            AspectRatioPreset.RATIO_1_1 -> 1f
            AspectRatioPreset.RATIO_3_4 -> if (isLandscape) 4f / 3f else 3f / 4f
            AspectRatioPreset.RATIO_16_9 -> if (isLandscape) 16f / 9f else 9f / 16f
        }

        val ox: Float
        val oy: Float
        val w: Float
        val h: Float

        if (targetAspect == null || totalH <= 0f) {
            ox = 0f
            oy = 0f
            w = totalW
            h = totalH
        } else {
            val containerAspect = totalW / totalH
            if (containerAspect > targetAspect) {
                h = totalH
                w = totalH * targetAspect
            } else {
                w = totalW
                h = totalW / targetAspect
            }
            ox = (totalW - w) / 2f
            oy = (totalH - h) / 2f

            // Matte mask outside the selected aspect ratio frame
            val maskColor = Color.Black.copy(alpha = 0.68f)
            if (oy > 0.5f) {
                drawRect(maskColor, Offset.Zero, Size(totalW, oy))
                drawRect(maskColor, Offset(0f, oy + h), Size(totalW, totalH - (oy + h)))
            }
            if (ox > 0.5f) {
                drawRect(maskColor, Offset(0f, oy), Size(ox, h))
                drawRect(maskColor, Offset(ox + w, oy), Size(totalW - (ox + w), h))
            }
            // Crisp framing border for active aspect ratio
            drawRect(
                color = lineColor,
                topLeft = Offset(ox, oy),
                size = Size(w, h),
                style = Stroke(width = strokePx * 1.15f)
            )
        }

        when (gridType) {
            CompositionGridType.RULE_OF_THIRDS -> {
                val x1 = ox + w / 3f
                val x2 = ox + w * 2f / 3f
                val y1 = oy + h / 3f
                val y2 = oy + h * 2f / 3f

                drawLine(lineColor, Offset(x1, oy), Offset(x1, oy + h), strokeWidth = strokePx)
                drawLine(lineColor, Offset(x2, oy), Offset(x2, oy + h), strokeWidth = strokePx)
                drawLine(lineColor, Offset(ox, y1), Offset(ox + w, y1), strokeWidth = strokePx)
                drawLine(lineColor, Offset(ox, y2), Offset(ox + w, y2), strokeWidth = strokePx)

                listOf(
                    Offset(x1, y1), Offset(x2, y1),
                    Offset(x1, y2), Offset(x2, y2)
                ).forEach { pt ->
                    drawCircle(
                        color = lineColor,
                        radius = 5.dp.toPx(),
                        center = pt,
                        style = Stroke(width = strokePx)
                    )
                    drawCircle(
                        color = (if (isCompositionLocked) OpticalMint else BrassGold).copy(alpha = clampedOpacity),
                        radius = 2.dp.toPx(),
                        center = pt
                    )
                }
            }

            CompositionGridType.GOLDEN_RATIO -> {
                val phi = 0.618f
                val invPhi = 1f - phi
                val x1 = ox + w * invPhi
                val x2 = ox + w * phi
                val y1 = oy + h * invPhi
                val y2 = oy + h * phi

                drawLine(subtleColor, Offset(x1, oy), Offset(x1, oy + h), strokeWidth = strokePx)
                drawLine(subtleColor, Offset(x2, oy), Offset(x2, oy + h), strokeWidth = strokePx)
                drawLine(subtleColor, Offset(ox, y1), Offset(ox + w, y1), strokeWidth = strokePx)
                drawLine(subtleColor, Offset(ox, y2), Offset(ox + w, y2), strokeWidth = strokePx)

                val spiralPath = Path().apply {
                    moveTo(ox, oy + h)
                    cubicTo(ox, oy + h * 0.12f, ox + w * 0.35f, oy, ox + w, oy)
                    cubicTo(ox + w, oy + h * 0.65f, ox + w * 0.72f, oy + h, ox + w * 0.38f, oy + h)
                    cubicTo(ox + w * 0.28f, oy + h * 0.75f, ox + w * 0.38f, oy + h * 0.56f, ox + w * 0.56f, oy + h * 0.58f)
                }
                drawPath(
                    path = spiralPath,
                    color = lineColor,
                    style = Stroke(width = strokePx * 1.25f, cap = StrokeCap.Round)
                )
                drawCircle(
                    color = lineColor,
                    radius = 6.dp.toPx(),
                    center = Offset(ox + w * 0.56f, oy + h * 0.58f),
                    style = Stroke(width = strokePx)
                )
            }

            CompositionGridType.GOLDEN_TRIANGLES -> {
                drawLine(lineColor, Offset(ox, oy + h), Offset(ox + w, oy), strokeWidth = strokePx * 1.15f)
                val denom = w * w + h * h
                if (denom > 0f) {
                    val t1 = (w * w) / denom
                    val p1 = Offset(ox + w * t1, oy + h * (1f - t1))
                    drawLine(subtleColor, Offset(ox, oy), p1, strokeWidth = strokePx)

                    val t2 = (h * h) / denom
                    val p2 = Offset(ox + w * t2, oy + h * (1f - t2))
                    drawLine(subtleColor, Offset(ox + w, oy + h), p2, strokeWidth = strokePx)

                    drawCircle(lineColor, radius = 5.dp.toPx(), center = p1, style = Stroke(strokePx))
                    drawCircle(lineColor, radius = 5.dp.toPx(), center = p2, style = Stroke(strokePx))
                }
            }

            CompositionGridType.LEADING_LINES -> {
                val dash = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                drawLine(subtleColor, Offset(ox, oy + h), Offset(ox + w * 0.5f, oy + h * 0.42f), strokePx, pathEffect = dash)
                drawLine(subtleColor, Offset(ox + w, oy + h), Offset(ox + w * 0.5f, oy + h * 0.42f), strokePx, pathEffect = dash)
                drawLine(subtleColor, Offset(ox, oy), Offset(ox + w, oy + h), strokePx * 0.8f, pathEffect = dash)
                drawLine(subtleColor, Offset(ox + w, oy), Offset(ox, oy + h), strokePx * 0.8f, pathEffect = dash)

                val sCurve = Path().apply {
                    moveTo(ox + w * 0.18f, oy + h * 0.95f)
                    cubicTo(
                        ox + w * 0.82f, oy + h * 0.72f,
                        ox + w * 0.15f, oy + h * 0.48f,
                        ox + w * 0.52f, oy + h * 0.30f
                    )
                }
                drawPath(
                    path = sCurve,
                    color = lineColor,
                    style = Stroke(width = strokePx * 1.4f, cap = StrokeCap.Round)
                )
                drawCircle(
                    color = lineColor,
                    radius = 7.dp.toPx(),
                    center = Offset(ox + w * 0.5f, oy + h * 0.38f),
                    style = Stroke(width = strokePx)
                )
            }

            CompositionGridType.DIAGONAL_DYNAMIC -> {
                drawLine(lineColor, Offset(ox, oy), Offset(ox + w, oy + h), strokeWidth = strokePx)
                drawLine(lineColor, Offset(ox + w, oy), Offset(ox, oy + h), strokeWidth = strokePx)
                val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                drawLine(subtleColor, Offset(ox, oy + h * 0.5f), Offset(ox + w * 0.5f, oy), strokePx, pathEffect = dash)
                drawLine(subtleColor, Offset(ox + w * 0.5f, oy + h), Offset(ox + w, oy + h * 0.5f), strokePx, pathEffect = dash)
                drawLine(subtleColor, Offset(ox + w * 0.5f, oy), Offset(ox + w, oy + h * 0.5f), strokePx, pathEffect = dash)
                drawLine(subtleColor, Offset(ox, oy + h * 0.5f), Offset(ox + w * 0.5f, oy + h), strokePx, pathEffect = dash)
            }

            CompositionGridType.SYMMETRY -> {
                drawLine(lineColor, Offset(ox + w / 2f, oy), Offset(ox + w / 2f, oy + h), strokeWidth = strokePx)
                drawLine(lineColor, Offset(ox, oy + h / 2f), Offset(ox + w, oy + h / 2f), strokeWidth = strokePx)
                drawCircle(
                    color = subtleColor,
                    radius = minOf(w, h) * 0.18f,
                    center = Offset(ox + w / 2f, oy + h / 2f),
                    style = Stroke(width = strokePx)
                )
                val tick = 10.dp.toPx()
                drawLine(lineColor, Offset(ox + w / 2f - tick, oy + h / 2f), Offset(ox + w / 2f + tick, oy + h / 2f), strokePx * 1.4f)
                drawLine(lineColor, Offset(ox + w / 2f, oy + h / 2f - tick), Offset(ox + w / 2f, oy + h / 2f + tick), strokePx * 1.4f)
            }

            CompositionGridType.FRAME_IN_FRAME -> {
                val insetX = w * 0.14f
                val insetY = h * 0.16f
                drawRoundRect(
                    color = lineColor,
                    topLeft = Offset(ox + insetX, oy + insetY),
                    size = Size(w - insetX * 2f, h - insetY * 2f),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    style = Stroke(
                        width = strokePx * 1.2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 12f), 0f)
                    )
                )
                val innerX = w * 0.28f
                val innerY = h * 0.30f
                drawRoundRect(
                    color = subtleColor,
                    topLeft = Offset(ox + innerX, oy + innerY),
                    size = Size(w - innerX * 2f, h - innerY * 2f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(width = strokePx)
                )
            }

            CompositionGridType.CENTER_PORTRAIT -> {
                val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                drawLine(subtleColor, Offset(ox + w / 2f, oy), Offset(ox + w / 2f, oy + h), strokePx, pathEffect = dash)
                val eyeY = oy + h * 0.34f
                drawLine(lineColor, Offset(ox + w * 0.22f, eyeY), Offset(ox + w * 0.78f, eyeY), strokePx)
                drawLine(subtleColor, Offset(ox + w * 0.34f, oy + h * 0.14f), Offset(ox + w * 0.66f, oy + h * 0.14f), strokePx, pathEffect = dash)
                val ovalW = minOf(w, h) * 0.34f
                val ovalH = ovalW * 1.32f
                drawOval(
                    color = lineColor,
                    topLeft = Offset(ox + (w - ovalW) / 2f, oy + h * 0.19f),
                    size = Size(ovalW, ovalH),
                    style = Stroke(width = strokePx * 1.15f, pathEffect = dash)
                )
            }
        }

        if (showSubjectGhostGuide) {
            val sx = ox + (subjectNormX * w).coerceIn(w * 0.12f, w * 0.88f)
            val sy = oy + (subjectNormY * h).coerceIn(h * 0.12f, h * 0.88f)
            val boxSize = 44.dp.toPx()
            val half = boxSize / 2f
            val corner = 12.dp.toPx()
            val ghostColor = if (isCompositionLocked) OpticalMint else BrassGold.copy(alpha = 0.9f)
            val ghostStroke = 2.dp.toPx()

            drawLine(ghostColor, Offset(sx - half, sy - half), Offset(sx - half + corner, sy - half), ghostStroke)
            drawLine(ghostColor, Offset(sx - half, sy - half), Offset(sx - half, sy - half + corner), ghostStroke)
            drawLine(ghostColor, Offset(sx + half, sy - half), Offset(sx + half - corner, sy - half), ghostStroke)
            drawLine(ghostColor, Offset(sx + half, sy - half), Offset(sx + half, sy - half + corner), ghostStroke)
            drawLine(ghostColor, Offset(sx - half, sy + half), Offset(sx - half + corner, sy + half), ghostStroke)
            drawLine(ghostColor, Offset(sx - half, sy + half), Offset(sx - half, sy + half - corner), ghostStroke)
            drawLine(ghostColor, Offset(sx + half, sy + half), Offset(sx + half - corner, sy + half), ghostStroke)
            drawLine(ghostColor, Offset(sx + half, sy + half), Offset(sx + half, sy + half - corner), ghostStroke)
        }
    }
}

@Composable
fun ElectronicLevelerOverlay(
    rollDegrees: Float,
    isLevelLocked: Boolean,
    modifier: Modifier = Modifier
) {
    val color by animateColorAsState(
        targetValue = if (isLevelLocked) OpticalMint else Color.White.copy(alpha = 0.82f),
        animationSpec = tween(180),
        label = "levelColor"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val wing = 38.dp.toPx()
        val gap = 14.dp.toPx()
        val stroke = 1.6.dp.toPx()

        drawLine(Color.White.copy(alpha = 0.4f), Offset(cx - wing - 14.dp.toPx(), cy), Offset(cx - wing, cy), stroke)
        drawLine(Color.White.copy(alpha = 0.4f), Offset(cx + wing, cy), Offset(cx + wing + 14.dp.toPx(), cy), stroke)

        rotate(degrees = -rollDegrees, pivot = Offset(cx, cy)) {
            drawLine(color, Offset(cx - wing, cy), Offset(cx - gap, cy), stroke * 1.3f, cap = StrokeCap.Round)
            drawLine(color, Offset(cx + gap, cy), Offset(cx + wing, cy), stroke * 1.3f, cap = StrokeCap.Round)
            drawCircle(color, radius = 3.dp.toPx(), center = Offset(cx, cy), style = Stroke(stroke))
        }
    }
}

@Composable
fun LiveHistogramBar(
    bins: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
    ) {
        if (bins.isEmpty()) return@Canvas
        val barWidth = size.width / bins.size
        bins.forEachIndexed { idx, value ->
            val h = (value.coerceIn(0.04f, 1f)) * size.height
            val color = when {
                idx >= bins.size - 2 && value > 0.7f -> RangefinderRed.copy(alpha = 0.9f)
                idx < 3 -> Color(0xFF9E9689).copy(alpha = 0.85f)
                else -> Color(0xFFF5EFE6).copy(alpha = 0.85f)
            }
            drawRect(
                color = color,
                topLeft = Offset(idx * barWidth + 1f, size.height - h),
                size = Size((barWidth - 2f).coerceAtLeast(1.5f), h)
            )
        }
    }
}

@Composable
fun MechanicalLightMeterNeedle(
    evIndex: Int,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
    ) {
        val cy = size.height * 0.65f
        val left = 12.dp.toPx()
        val right = size.width - 12.dp.toPx()
        val span = right - left

        for (i in -4..4) {
            val t = (i + 4) / 8f
            val x = left + t * span
            val tickH = if (i == 0 || abs(i) == 4) 10.dp.toPx() else 5.dp.toPx()
            drawLine(
                color = if (i == 0) BrassGold else Color.White.copy(alpha = 0.55f),
                start = Offset(x, cy - tickH),
                end = Offset(x, cy),
                strokeWidth = if (i == 0) 2.dp.toPx() else 1.2.dp.toPx()
            )
        }
        val norm = ((evIndex.coerceIn(-4, 4)) + 4) / 8f
        val needleX = left + norm * span
        drawLine(
            color = RangefinderRed,
            start = Offset(needleX, 2.dp.toPx()),
            end = Offset(needleX, cy + 2.dp.toPx()),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = RangefinderRed,
            radius = 3.dp.toPx(),
            center = Offset(needleX, cy + 2.dp.toPx())
        )
    }
}
