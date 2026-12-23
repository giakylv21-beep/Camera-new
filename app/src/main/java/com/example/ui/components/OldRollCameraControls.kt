package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraFront
import androidx.compose.material.icons.rounded.CameraRear
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.FlashModeOption
import com.example.model.FocalLengthPreset
import com.example.ui.theme.OpticalMint
import com.example.ui.theme.RangefinderRed
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// PORTRAIT SHELL CONTROLS (Matte Graphite + Emerald Bezel — Image 1)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun PillSettingsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("open_controls_drawer")
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Mở cài đặt thông số máy ảnh" }
    ) {
        // Outer recessed pill trough
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(50.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0E0F0E), Color(0xFF282A27))
                    )
                )
                .border(0.8.dp, Color(0xFF3E403C), RoundedCornerShape(13.dp))
                .padding(2.5.dp)
        ) {
            // Inner raised button cap
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF3C3E3A), Color(0xFF1E201D))
                        )
                    )
                    .border(0.6.dp, Color(0xFF565952), RoundedCornerShape(11.dp))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    tint = Color(0xFFD5D7D2),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
fun ViewfinderSquareIconButton(
    contentDescriptionText: String,
    testTagName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTagName)
            .clickable(onClick = onClick)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xFF1F2120).copy(alpha = 0.72f))
                .border(1.dp, Color.White.copy(alpha = 0.36f), RoundedCornerShape(5.dp))
        ) {
            content()
        }
    }
}

@Composable
fun AspectRatioGlyph(ratioLabel: String, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxSize()
    ) {
        val boxW = when (ratioLabel) {
            "1:1" -> 16.dp
            "3:4" -> 14.dp
            "16:9" -> 21.dp
            else -> 19.dp
        }
        val boxH = when (ratioLabel) {
            "1:1" -> 16.dp
            "3:4" -> 18.dp
            "16:9" -> 12.dp
            else -> 15.dp
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(boxW)
                .height(boxH)
                .border(1.3.dp, Color(0xFFF3F3F0), RoundedCornerShape(1.5.dp))
        ) {
            if (ratioLabel != "Full") {
                Text(
                    text = ratioLabel,
                    fontSize = 5.5.sp,
                    lineHeight = 6.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF3F3F0),
                    maxLines = 1
                )
            } else {
                Box(
                    modifier = Modifier
                        .width(11.dp)
                        .height(7.dp)
                        .background(Color(0xFFF3F3F0), RoundedCornerShape(1.dp))
                )
            }
        }
    }
}

@Composable
fun FilmTriCircleGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val r = size.minDimension * 0.25f
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawCircle(color = Color(0xFFE7BA46), radius = r, center = Offset(cx, cy - r * 0.55f))
        drawCircle(color = Color(0xFFDCE482), radius = r, center = Offset(cx - r * 0.62f, cy + r * 0.48f))
        drawCircle(color = Color(0xFFF6C654), radius = r, center = Offset(cx + r * 0.62f, cy + r * 0.48f))
    }
}

@Composable
fun EvHalfSunGlyph(evIndex: Int, modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path, color = Color(0xFFEAECE8).copy(alpha = 0.22f))
            // Tiny sun on upper right
            val sunCenter = Offset(size.width * 0.72f, size.height * 0.28f)
            val sunR = 3.5.dp.toPx()
            drawCircle(color = if (evIndex != 0) Color(0xFFFFD166) else Color(0xFFF3F3F0), radius = sunR, center = sunCenter)
            for (i in 0 until 8) {
                val a = Math.toRadians(i * 45.0)
                val sx = sunCenter.x + cos(a).toFloat() * (sunR + 1.5.dp.toPx())
                val sy = sunCenter.y + sin(a).toFloat() * (sunR + 1.5.dp.toPx())
                val ex = sunCenter.x + cos(a).toFloat() * (sunR + 3.2.dp.toPx())
                val ey = sunCenter.y + sin(a).toFloat() * (sunR + 3.2.dp.toPx())
                drawLine(
                    color = if (evIndex != 0) Color(0xFFFFD166) else Color(0xFFF3F3F0),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
        if (evIndex != 0) {
            Text(
                text = formatEvHalfStepLabel(evIndex),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD166),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 2.dp, bottom = 1.dp)
            )
        }
    }
}

fun formatEvHalfStepLabel(evHalfSteps: Int): String {
    val stops = evHalfSteps * 0.5f
    return when {
        evHalfSteps == 0 -> "0"
        stops % 1f == 0f -> if (stops > 0) "+${stops.toInt()}" else "${stops.toInt()}"
        else -> String.format(java.util.Locale.US, "%+.1f", stops)
    }
}

@Composable
fun RecessedGalleryButton(
    latestImagePath: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("latest_frame_thumb")
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Mở ảnh vừa chụp hoặc cuộn phim" }
    ) {
        // Outer recessed seam
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(78.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A0A09), Color(0xFF282926))
                    )
                )
                .padding(2.5.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF363834), Color(0xFF20211E))
                        )
                    )
                    .border(0.7.dp, Color(0xFF4A4D46), RoundedCornerShape(8.dp))
            ) {
                if (latestImagePath != null) {
                    AsyncImage(
                        model = File(latestImagePath),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = Color(0xFF666962),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RecessedCircularIconButton(
    icon: @Composable () -> Unit,
    contentDescriptionText: String,
    testTagName: String,
    onClick: () -> Unit,
    outerSize: Dp = 46.dp,
    highlightBorder: Color = Color(0xFF4B4E47),
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTagName)
            .clickable(onClick = onClick)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        // Deep bevel cavity
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(outerSize)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A0A09), Color(0xFF2E302C))
                    )
                )
                .padding(3.5.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF3E403B), Color(0xFF1A1B19))
                        )
                    )
                    .border(0.8.dp, highlightBorder, CircleShape)
            ) {
                icon()
            }
        }
    }
}

@Composable
fun FlashToggleGlyph(flashMode: FlashModeOption, tint: Color) {
    val icon = when (flashMode) {
        FlashModeOption.OFF -> Icons.Rounded.FlashOff
        FlashModeOption.AUTO -> Icons.Rounded.FlashAuto
        FlashModeOption.ON -> Icons.Rounded.FlashOn
    }
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(19.dp)
    )
}

@Composable
fun FocusSceneSliderSwitch(
    focalLength: FocalLengthPreset,
    onToggle: (FocalLengthPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPortraitMode = focalLength == FocalLengthPreset.MM_50 || focalLength == FocalLengthPreset.MM_35
    val thumbOffset by animateDpAsState(
        targetValue = if (isPortraitMode) 30.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "sceneSliderOffset"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("scene_focal_slider")
            .clickable {
                val next = if (isPortraitMode) FocalLengthPreset.MM_28 else FocalLengthPreset.MM_50
                onToggle(next)
            }
            .semantics {
                contentDescription = if (isPortraitMode) {
                    "Chế độ chân dung 50mm. Chạm để chuyển sang phong cảnh 28mm"
                } else {
                    "Chế độ phong cảnh 28mm. Chạm để chuyển sang chân dung 50mm"
                }
            }
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .width(72.dp)
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Landscape,
                contentDescription = null,
                tint = if (!isPortraitMode) Color(0xFFDDE0DA) else Color(0xFF6B6E67),
                modifier = Modifier.size(18.dp)
            )
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = if (isPortraitMode) Color(0xFFDDE0DA) else Color(0xFF6B6E67),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        // Recessed horizontal switch track
        Box(
            modifier = Modifier
                .width(66.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A0A09), Color(0xFF282A27))
                    )
                )
                .border(0.7.dp, Color(0xFF3E403B), RoundedCornerShape(11.dp))
        ) {
            // Sliding ribbed silver thumb knob
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(x = thumbOffset, y = 2.dp)
                    .width(34.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFC8CBC5), Color(0xFF696C66), Color(0xFFA2A59E))
                        )
                    )
                    .border(0.6.dp, Color(0xFFDDE0D9), RoundedCornerShape(9.dp))
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .width(1.2.dp)
                                .height(8.dp)
                                .background(Color(0xFF3D3F3B))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CameraFlipSliderSwitch(
    useFrontCamera: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (useFrontCamera) 30.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "cameraFlipSliderOffset"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("camera_flip_slider")
            .clickable(onClick = onToggle)
            .semantics {
                contentDescription = if (useFrontCamera) {
                    "Đang dùng camera trước. Chạm để chuyển sang camera sau"
                } else {
                    "Đang dùng camera sau. Chạm để chuyển sang camera trước"
                }
            }
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .width(72.dp)
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CameraRear,
                contentDescription = null,
                tint = if (!useFrontCamera) Color(0xFFDDE0DA) else Color(0xFF6B6E67),
                modifier = Modifier.size(18.dp)
            )
            Icon(
                imageVector = Icons.Rounded.CameraFront,
                contentDescription = null,
                tint = if (useFrontCamera) Color(0xFFDDE0DA) else Color(0xFF6B6E67),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .width(66.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A0A09), Color(0xFF282A27))
                    )
                )
                .border(0.7.dp, Color(0xFF3E403B), RoundedCornerShape(11.dp))
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(x = thumbOffset, y = 2.dp)
                    .width(34.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFC8CBC5), Color(0xFF696C66), Color(0xFFA2A59E))
                        )
                    )
                    .border(0.6.dp, Color(0xFFDDE0D9), RoundedCornerShape(9.dp))
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .width(1.2.dp)
                                .height(8.dp)
                                .background(Color(0xFF3D3F3B))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PillLeatherShutterButton(
    isHalfPressed: Boolean,
    needsAdvance: Boolean,
    onHalfPressChanged: (Boolean) -> Unit,
    onCapture: () -> Unit,
    modifier: Modifier = Modifier
) {
    val leatherBitmap = rememberPebbleLeatherTexture()
    val pressScale by animateFloatAsState(
        targetValue = if (isHalfPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "pillShutterScale"
    )
    val rimColor = when {
        needsAdvance -> RangefinderRed
        isHalfPressed -> OpticalMint
        else -> Color(0xFFD3D6D0)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .width(136.dp)
            .height(66.dp)
            .testTag("shutter_button")
            .semantics { contentDescription = "Nút chụp cơ học. Nhấn giữ để lấy nét, thả để chụp ảnh." }
            .pointerInput(needsAdvance) {
                detectTapGestures(
                    onPress = {
                        onHalfPressChanged(true)
                        val released = tryAwaitRelease()
                        onHalfPressChanged(false)
                        if (released && !needsAdvance) {
                            onCapture()
                        }
                    }
                )
            }
    ) {
        // Outer soft recessed socket shadow
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width((128 * pressScale).dp)
                .height((56 * pressScale).dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A0A0A), Color(0xFF323431))
                    )
                )
                .padding(3.5.dp)
        ) {
            // Chrome bezel ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(25.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(rimColor, Color(0xFF5A5D57), rimColor.copy(alpha = 0.85f))
                        )
                    )
                    .padding(3.dp)
            ) {
                // Pebble-leather inset pad with 3 raised metallic dots
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(22.dp))
                        .drawBehind {
                            val shader = ImageShader(leatherBitmap, TileMode.Repeated, TileMode.Repeated)
                            drawRect(brush = ShaderBrush(shader))
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.14f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.35f)
                                    )
                                )
                            )
                        }
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                Color(0xFFECEEE9),
                                                Color(0xFF7D8079),
                                                Color(0xFF282926)
                                            ),
                                            center = Offset(2f, 2f)
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// LANDSCAPE "50mm M" CLASSIC RANGEFINDER CONTROLS (Silver + Leather — Image 2)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun ClassicMFlashButton(
    flashMode: FlashModeOption,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = flashMode != FlashModeOption.OFF
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("landscape_flash_btn")
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Đèn flash: ${flashMode.labelVi}" }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFECEEF0), Color(0xFF6B6F74), Color(0xFFDADCE0))
                    )
                )
                .border(1.2.dp, Color(0xFF222426), CircleShape)
                .padding(5.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(0xFF131416))
                    .border(2.dp, Color(0xFFBFC3C8), CircleShape)
                    .padding(4.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF424549), Color(0xFF141517))
                            )
                        )
                ) {
                    FlashToggleGlyph(
                        flashMode = flashMode,
                        tint = if (active) Color(0xFFFFD166) else Color(0xFFF1F2F4)
                    )
                }
            }
        }
    }
}

@Composable
fun ClassicMEvDial(
    evIndex: Int,
    onCycleEv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dialRotation by animateFloatAsState(
        targetValue = (evIndex * 24f).coerceIn(-60f, 60f),
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
        label = "evDialRot"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("landscape_ev_dial")
            .clickable(onClick = onCycleEv)
            .semantics { contentDescription = "Xoay bù trừ sáng EV, hiện tại ${if (evIndex > 0) "+$evIndex" else "$evIndex"}" }
    ) {
        Canvas(modifier = Modifier.size(60.dp)) {
            val r = size.minDimension / 2f
            val center = Offset(r, r)

            // Outer dark knurled socket
            drawCircle(
                color = Color(0xFF101113),
                radius = r,
                center = center
            )
            // Knurled silver gear teeth
            val teeth = 36
            for (i in 0 until teeth) {
                val deg = i * (360f / teeth) + dialRotation
                val rad = Math.toRadians(deg.toDouble())
                val sx = center.x + cos(rad).toFloat() * (r * 0.84f)
                val sy = center.y + sin(rad).toFloat() * (r * 0.84f)
                val ex = center.x + cos(rad).toFloat() * (r * 0.96f)
                val ey = center.y + sin(rad).toFloat() * (r * 0.96f)
                drawLine(
                    color = if (i % 2 == 0) Color(0xFFD8DADE) else Color(0xFF707479),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = 1.6.dp.toPx()
                )
            }

            // Inner brushed silver disc
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFECEDF0), Color(0xFFB4B8BE), Color(0xFFE7E9EC)),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                ),
                radius = r * 0.82f,
                center = center
            )
            drawCircle(
                color = Color(0xFF6B6F75),
                radius = r * 0.82f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // Tick marks for -2, -1, 0, +1, +2
            rotate(degrees = dialRotation, pivot = center) {
                listOf(-48f, -24f, 0f, 24f, 48f).forEach { angleDeg ->
                    val rad = Math.toRadians((angleDeg - 90f).toDouble())
                    val inner = r * 0.56f
                    val outer = r * 0.72f
                    drawLine(
                        color = if (angleDeg == 0f) Color(0xFFC0392B) else Color(0xFF2B2E33),
                        start = Offset(
                            center.x + cos(rad).toFloat() * inner,
                            center.y + sin(rad).toFloat() * inner
                        ),
                        end = Offset(
                            center.x + cos(rad).toFloat() * outer,
                            center.y + sin(rad).toFloat() * outer
                        ),
                        strokeWidth = if (angleDeg == 0f) 2.dp.toPx() else 1.2.dp.toPx()
                    )
                }
            }
            // Fixed top indicator dot
            drawCircle(
                color = Color(0xFFC0392B),
                radius = 2.dp.toPx(),
                center = Offset(center.x, r * 0.25f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "EV",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF26292E),
                lineHeight = 10.sp
            )
            if (evIndex != 0) {
                Text(
                    text = if (evIndex > 0) "+$evIndex" else "$evIndex",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC0392B),
                    lineHeight = 8.sp
                )
            }
        }
    }
}

@Composable
fun ClassicMModeLever(
    focalLength: FocalLengthPreset,
    needsAdvance: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPortrait = focalLength == FocalLengthPreset.MM_50 || focalLength == FocalLengthPreset.MM_35
    val angle by animateFloatAsState(
        targetValue = when {
            needsAdvance -> -55f
            isPortrait -> -18f
            else -> 28f
        },
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 360f),
        label = "leverAngle"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(56.dp)
            .testTag("classic_m_lever")
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = if (needsAdvance) "Cần gạt lên phim thủ công" else "Gạt đổi tiêu cự ${focalLength.labelVi}"
            }
    ) {
        // Dark socket
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color(0xFF101113))
                .border(1.2.dp, Color(0xFF5D6066), CircleShape)
        )
        // Metallic lever arm rotating from center
        Canvas(
            modifier = Modifier
                .size(52.dp)
                .rotate(angle)
        ) {
            val c = Offset(size.width / 2f, size.height / 2f)
            // Arm shaft
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFF0F1F4), Color(0xFF8A8E94), Color(0xFFE0E2E6))
                ),
                start = c,
                end = Offset(c.x + 19.dp.toPx(), c.y - 12.dp.toPx()),
                strokeWidth = 7.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            // Pivot screw
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF5F6F8), Color(0xFF7D8187))
                ),
                radius = 7.dp.toPx(),
                center = c
            )
            // Tip cap
            drawCircle(
                color = if (needsAdvance) RangefinderRed else Color(0xFFDCDFE3),
                radius = 4.dp.toPx(),
                center = Offset(c.x + 19.dp.toPx(), c.y - 12.dp.toPx())
            )
        }
        Text(
            text = if (needsAdvance) "LÊN" else focalLength.labelVi.removeSuffix("mm"),
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = if (needsAdvance) Color(0xFFFF8F85) else Color(0xFFE2E4E8),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(Color(0xAA0E0F11), RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        )
    }
}

@Composable
fun ClassicMShutterButton(
    isHalfPressed: Boolean,
    needsAdvance: Boolean,
    onHalfPressChanged: (Boolean) -> Unit,
    onCapture: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pressScale by animateFloatAsState(
        targetValue = if (isHalfPressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "classicShutterScale"
    )
    val outerGlowColor = when {
        needsAdvance -> RangefinderRed
        isHalfPressed -> OpticalMint
        else -> Color(0xFFC5C9CE)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(76.dp)
            .testTag("shutter_button")
            .semantics { contentDescription = "Nút chụp cơ học 50mm M" }
            .pointerInput(needsAdvance) {
                detectTapGestures(
                    onPress = {
                        onHalfPressChanged(true)
                        val released = tryAwaitRelease()
                        onHalfPressChanged(false)
                        if (released && !needsAdvance) {
                            onCapture()
                        }
                    }
                )
            }
    ) {
        // Outer dark collar with bevel
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF0A0B0C), Color(0xFF2E3135))
                    )
                )
                .border(1.5.dp, outerGlowColor, CircleShape)
                .padding(5.dp)
        ) {
            // Machined silver disc
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size((58 * pressScale).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFF3F4F6),
                                Color(0xFF9EA2A8),
                                Color(0xFFECEDF0),
                                Color(0xFF83878D)
                            ),
                            start = Offset.Zero,
                            end = Offset(140f, 140f)
                        )
                    )
                    .border(1.5.dp, Color(0xFF43474D), CircleShape)
            ) {
                // Concentric lathe ring
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size((44 * pressScale).dp)
                        .clip(CircleShape)
                        .border(0.9.dp, Color(0xFF6A6E74).copy(alpha = 0.6f), CircleShape)
                ) {
                    Text(
                        text = "50MM",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5A5E64),
                        letterSpacing = 0.8.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun ClassicMGoldFlipButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("quick_flip_btn")
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Đổi camera trước sau" }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFF101112))
                .border(1.2.dp, Color(0xFF565A60), CircleShape)
                .padding(3.5.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFF7D469),
                                Color(0xFFD5A033),
                                Color(0xFF9C6D14)
                            ),
                            center = Offset(24f, 20f)
                        )
                    )
                    .border(1.dp, Color(0xFFFFE594), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cameraswitch,
                    contentDescription = null,
                    tint = Color(0xFF1E1708),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ClassicMSilverGearButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("open_controls_drawer")
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Mở bảng thông số lưới và màu phim" }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color(0xFF111214))
                .border(1.2.dp, Color(0xFF55595E), CircleShape)
                .padding(4.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFFE6E8EC), Color(0xFF9599A0))
                        )
                    )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    tint = Color(0xFF282B30),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun ClassicMRibbedThumbWheel(modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier
            .width(34.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0xFF16181A))
            .border(1.dp, Color(0xFF5A5E64), RoundedCornerShape(5.dp))
            .padding(horizontal = 4.dp, vertical = 5.dp)
    ) {
        repeat(4) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color(0xFF3A3D42))
            )
        }
    }
}

fun buildDeviceZoomStops(minZoom: Float, maxZoom: Float): List<Float> {
    val stops = mutableListOf<Float>()
    if (minZoom < 0.95f) {
        val roundedMin = kotlin.math.round(minZoom * 10f) / 10f
        stops.add(roundedMin)
    }
    stops.add(1.0f)
    if (maxZoom >= 2.0f) stops.add(2.0f)
    if (maxZoom >= 3.0f) stops.add(3.0f)
    if (maxZoom >= 4.5f) stops.add(5.0f)
    return stops.distinct().sorted()
}

fun formatZoomRatioLabel(ratio: Float): String {
    val roundedInt = kotlin.math.round(ratio)
    return if (kotlin.math.abs(ratio - roundedInt) < 0.05f && ratio >= 1.0f) {
        "${roundedInt.toInt()}x"
    } else {
        String.format(java.util.Locale.US, "%.1fx", ratio)
    }
}

@Composable
fun ZoomControlCapsule(
    currentZoom: Float,
    minZoom: Float,
    maxZoom: Float,
    onSelectZoom: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val stops = buildDeviceZoomStops(minZoom, maxZoom)
    val activeStopIndex = stops.indices.minByOrNull { kotlin.math.abs(stops[it] - currentZoom) } ?: 0

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0x9E0E0F10),
        border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.22f)),
        modifier = modifier.testTag("zoom_control_bar")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            stops.forEachIndexed { idx, stop ->
                val isSelected = idx == activeStopIndex
                val label = if (isSelected) formatZoomRatioLabel(currentZoom) else formatZoomRatioLabel(stop)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("zoom_stop_${formatZoomRatioLabel(stop)}")
                        .clip(CircleShape)
                        .background(
                            if (isSelected) Color(0xFFE5A93C) else Color.Transparent
                        )
                        .clickable { onSelectZoom(stop) }
                        .padding(horizontal = 7.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color(0xFF1A1200) else Color(0xFFF2F0EA),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun EvControlCapsule(
    evHalfSteps: Int,
    onSelectEv: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val presets = listOf(-4, -2, 0, 2, 4)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xC20E0F10),
        border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.24f)),
        modifier = modifier.testTag("ev_control_bar")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                presets.forEach { step ->
                    val isSelected = evHalfSteps == step
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ev_stop_$step")
                            .clip(CircleShape)
                            .background(if (isSelected) Color(0xFFE5A93C) else Color.Transparent)
                            .clickable { onSelectEv(step) }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = formatEvHalfStepLabel(step),
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color(0xFF1A1200) else Color(0xFFF2F0EA),
                            maxLines = 1
                        )
                    }
                }
            }
            androidx.compose.material3.Slider(
                value = evHalfSteps.toFloat(),
                onValueChange = { onSelectEv(kotlin.math.round(it).toInt()) },
                valueRange = -4f..4f,
                steps = 7,
                colors = androidx.compose.material3.SliderDefaults.colors(
                    thumbColor = Color(0xFFE5A93C),
                    activeTrackColor = Color(0xFFE5A93C),
                    inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                ),
                modifier = Modifier
                    .width(210.dp)
                    .height(28.dp)
                    .testTag("ev_capsule_slider")
            )
        }
    }
}
