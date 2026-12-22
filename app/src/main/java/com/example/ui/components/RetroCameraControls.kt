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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ApertureStop
import com.example.model.CompositionGridType
import com.example.model.FilmStock
import com.example.model.FocalLengthPreset
import com.example.ui.theme.BrassGold
import com.example.ui.theme.OpticalMint
import com.example.ui.theme.RangefinderRed

@Composable
fun PhysicalShutterButton(
    isHalfPressed: Boolean,
    needsAdvance: Boolean,
    onHalfPressChanged: (Boolean) -> Unit,
    onCapture: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pressScale by animateFloatAsState(
        targetValue = if (isHalfPressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "shutterScale"
    )
    val ringColor = when {
        needsAdvance -> RangefinderRed
        isHalfPressed -> OpticalMint
        else -> BrassGold
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(74.dp)
            .testTag("shutter_button")
            .semantics { contentDescription = "Nút chụp cơ học. Nhấn giữ nửa cò để khóa bố cục, thả để chụp." }
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF423D34), Color(0xFF1A1713))
                )
            )
            .border(2.dp, ringColor.copy(alpha = 0.9f), CircleShape)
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
        // Outer recessed metallic collar
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(Color(0xFF100E0C))
                .border(1.dp, Color(0xFF564F43), CircleShape)
        ) {
            // Knurled inner plunger
            Box(
                modifier = Modifier
                    .size((52 * pressScale).dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFE7E1D5),
                                Color(0xFF9C9488),
                                Color(0xFFDFD8CA)
                            ),
                            start = Offset.Zero,
                            end = Offset(120f, 120f)
                        )
                    )
                    .border(1.2.dp, Color(0xFF2B2823), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (isHalfPressed) OpticalMint else RangefinderRed)
                )
            }
        }
    }
}

@Composable
fun AnalogFrameCounterWindow(
    frameCount: Int,
    rollNumber: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0E0D0B),
        border = BorderStroke(1.dp, Color(0xFF4B453C)),
        modifier = modifier.testTag("film_counter_window")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = "R$rollNumber",
                style = MaterialTheme.typography.labelSmall,
                color = BrassGold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${frameCount.toString().padStart(2, '0')}/36",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = Color(0xFFFF9838)
            )
        }
    }
}

@Composable
fun FilmAdvanceLeverControl(
    needsAdvance: Boolean,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val angle by animateFloatAsState(
        targetValue = if (needsAdvance) -38f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 360f),
        label = "advanceAngle"
    )
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (needsAdvance) RangefinderRed.copy(alpha = 0.22f) else Color(0xFF25221D),
        border = BorderStroke(
            1.2.dp,
            if (needsAdvance) RangefinderRed else Color(0xFF4D473D)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("film_advance_lever")
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onAdvance)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .size(20.dp)
                    .rotate(angle)
            ) {
                drawCircle(color = Color(0xFFC5BEB2), radius = 4.dp.toPx(), center = Offset(4.dp.toPx(), size.height / 2))
                drawLine(
                    color = BrassGold,
                    start = Offset(4.dp.toPx(), size.height / 2),
                    end = Offset(size.width - 2.dp.toPx(), 4.dp.toPx()),
                    strokeWidth = 3.dp.toPx()
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (needsAdvance) "Lên phim!" else "Sẵn sàng",
                style = MaterialTheme.typography.labelMedium,
                color = if (needsAdvance) Color(0xFFFFB4AB) else Color(0xFFE5DFD3)
            )
        }
    }
}

@Composable
fun CompositionGridPickerStrip(
    selectedGrid: CompositionGridType,
    onSelectGrid: (CompositionGridType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        CompositionGridType.entries.forEach { grid ->
            val selected = grid == selectedGrid
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) Color(0xFF2D2518) else Color(0xFF211E19),
                border = BorderStroke(
                    if (selected) 1.6.dp else 1.dp,
                    if (selected) BrassGold else Color(0xFF3A352D)
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("grid_pick_${grid.name}")
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectGrid(grid) }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 56.dp, height = 40.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF0E0D0B))
                    ) {
                        CompositionGridOverlay(
                            gridType = grid,
                            baseColor = if (selected) BrassGold else Color(0xFFC5BEB2),
                            strokeWidthDp = 1.0f,
                            opacity = 0.9f,
                            isCompositionLocked = false,
                            subjectNormX = 0.5f,
                            subjectNormY = 0.5f,
                            showSubjectGhostGuide = false
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = grid.labelVi,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) BrassGold else Color(0xFFE0D9CC),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun TactileLensAndFilmBarrel(
    focalLength: FocalLengthPreset,
    aperture: ApertureStop,
    filmStock: FilmStock,
    evIndex: Int,
    onSelectFocal: (FocalLengthPreset) -> Unit,
    onSelectAperture: (ApertureStop) -> Unit,
    onSelectFilm: (FilmStock) -> Unit,
    onAdjustEv: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        // Row 1: Focal Length Ring + Aperture Ring + EV Dial
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FocalLengthPreset.entries.forEach { preset ->
                    val selected = preset == focalLength
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("focal_${preset.labelVi}")
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) BrassGold else Color(0xFF28251F))
                            .clickable { onSelectFocal(preset) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = preset.labelVi,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color(0xFF1A1200) else Color(0xFFE5DFD3)
                        )
                    }
                }
            }

            val nextAperture = ApertureStop.entries[
                (ApertureStop.entries.indexOf(aperture) + 1) % ApertureStop.entries.size
            ]
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("aperture_ring")
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF28251F))
                    .border(1.dp, BrassGold.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .clickable { onSelectAperture(nextAperture) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = aperture.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassGold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF28251F))
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ev_minus")
                        .clickable { onAdjustEv(-1) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("-", style = MaterialTheme.typography.labelLarge, color = Color(0xFFE5DFD3))
                }
                Text(
                    text = "EV ${if (evIndex > 0) "+$evIndex" else "$evIndex"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (evIndex == 0) Color(0xFFB5ACA0) else BrassGold
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ev_plus")
                        .clickable { onAdjustEv(1) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("+", style = MaterialTheme.typography.labelLarge, color = Color(0xFFE5DFD3))
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF231F1A),
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "RAW · Màu gốc cảm biến (Không áp bộ lọc)",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassGold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun ModularCameraToolbar(
    leftHanded: Boolean,
    showQuickGrid: Boolean,
    showClutterCheck: Boolean,
    showInspiration: Boolean,
    isAiChecking: Boolean,
    onCycleGrid: () -> Unit,
    onRunAiCheck: () -> Unit,
    onOpenInspiration: () -> Unit,
    onOpenPresetsSheet: () -> Unit,
    onPickPhoto: () -> Unit,
    onSwitchCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    val actions = buildList<@Composable () -> Unit> {
        if (showQuickGrid) {
            add {
                IconButton(
                    onClick = onCycleGrid,
                    modifier = Modifier.testTag("toolbar_grid")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridOn,
                        contentDescription = "Chuyển nhanh lưới bố cục",
                        tint = Color(0xFFF5EFE6)
                    )
                }
            }
        }
        if (showClutterCheck) {
            add {
                IconButton(
                    onClick = onRunAiCheck,
                    enabled = !isAiChecking,
                    modifier = Modifier.testTag("toolbar_ai_coach")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "AI soi bố cục khung ngắm",
                        tint = BrassGold
                    )
                }
            }
        }
        if (showInspiration) {
            add {
                IconButton(
                    onClick = onOpenInspiration,
                    modifier = Modifier.testTag("toolbar_inspiration")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RemoveRedEye,
                        contentDescription = "Xem ảnh mẫu chuyên gia",
                        tint = Color(0xFFF5EFE6)
                    )
                }
            }
        }
        add {
            IconButton(
                onClick = onOpenPresetsSheet,
                modifier = Modifier.testTag("toolbar_presets")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Hồ sơ bối cảnh & Chế độ hiển thị",
                    tint = Color(0xFFF5EFE6)
                )
            }
        }
        add {
            IconButton(
                onClick = onPickPhoto,
                modifier = Modifier.testTag("toolbar_pick_photo")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = "Chọn ảnh từ thư viện để AI phân tích",
                    tint = Color(0xFFF5EFE6)
                )
            }
        }
        add {
            IconButton(
                onClick = onSwitchCamera,
                modifier = Modifier.testTag("toolbar_switch_cam")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FlipCameraAndroid,
                    contentDescription = "Đổi camera trước sau",
                    tint = Color(0xFFF5EFE6)
                )
            }
        }
    }

    val orderedActions = if (leftHanded) actions.reversed() else actions
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        orderedActions.forEach { it() }
    }
}
