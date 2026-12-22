package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.model.CompositionGridType
import com.example.model.InspirationCategory
import com.example.model.InspirationSample
import com.example.ui.FiftyMmViewModel
import com.example.ui.components.CompositionGridOverlay
import com.example.ui.components.CompositionSketchArtwork
import com.example.ui.components.formatZoomRatioLabel
import com.example.ui.theme.BrassGold
import com.example.ui.theme.OpticalMint

@Composable
fun InspirationGalleryScreen(
    viewModel: FiftyMmViewModel,
    onApplySampleInCamera: (InspirationSample) -> Unit,
    onTryGridDirectly: (CompositionGridType) -> Unit = {}
) {
    val overlayVisibility = remember {
        mutableStateMapOf<String, Boolean>().apply {
            viewModel.inspirationSamples.forEach { put(it.id, true) }
        }
    }
    var selectedCategory by remember { mutableStateOf(InspirationCategory.ALL) }

    val filteredSamples = remember(viewModel.inspirationSamples, selectedCategory) {
        if (selectedCategory == InspirationCategory.ALL) {
            viewModel.inspirationSamples
        } else {
            viewModel.inspirationSamples.filter { it.category == selectedCategory }
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            item {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoGraph,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Thư viện cảm hứng & Bố cục",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${viewModel.inspirationSamples.size} góc máy mẫu kèm sơ đồ lưới, tiêu cự zoom (0.5x–5x) và tỉ lệ khung hình chuẩn RAW.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Interactive 8-Rule Visual Reference Strip
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        CompositionGridType.entries.forEach { grid ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onTryGridDirectly(grid) }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 68.dp, height = 48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF12100D))
                                    ) {
                                        CompositionGridOverlay(
                                            gridType = grid,
                                            baseColor = BrassGold,
                                            strokeWidthDp = 1.1f,
                                            opacity = 0.92f,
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
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Category filter bar
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        InspirationCategory.entries.forEach { cat ->
                            val selected = cat == selectedCategory
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.labelVi) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrassGold,
                                    selectedLabelColor = Color(0xFF1A1200)
                                ),
                                modifier = Modifier.testTag("insp_cat_${cat.name}")
                            )
                        }
                    }
                }
            }

            items(filteredSamples, key = { it.id }) { sample ->
                val showDiagram = overlayVisibility[sample.id] ?: true
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .background(Color.Black)
                        ) {
                            if (sample.drawableRes != null) {
                                Image(
                                    painter = painterResource(id = sample.drawableRes),
                                    contentDescription = sample.titleVi,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (sample.sketchStyle != null) {
                                CompositionSketchArtwork(style = sample.sketchStyle)
                            }
                            if (showDiagram) {
                                CompositionGridOverlay(
                                    gridType = sample.gridType,
                                    baseColor = BrassGold,
                                    strokeWidthDp = 1.6f,
                                    opacity = 0.92f,
                                    isCompositionLocked = true,
                                    subjectNormX = sample.focalPointX,
                                    subjectNormY = sample.focalPointY,
                                    showSubjectGhostGuide = true,
                                    aspectRatio = sample.targetAspectRatio
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.Black.copy(alpha = 0.74f),
                                    border = BorderStroke(0.8.dp, BrassGold.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = sample.ruleLabelVi,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BrassGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.Black.copy(alpha = 0.74f),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f))
                                ) {
                                    Text(
                                        text = "${formatZoomRatioLabel(sample.recommendedZoom)} · ${sample.targetAspectRatio.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFF5EFE6),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = sample.titleVi,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${sample.photographerVi} · ${sample.lensInfo}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            sample.breakdownPointsVi.forEachIndexed { idx, point ->
                                Row(modifier = Modifier.padding(vertical = 3.dp)) {
                                    Text(
                                        text = "${idx + 1}.",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = OpticalMint
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = point,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { overlayVisibility[sample.id] = !showDiagram },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("toggle_diagram_${sample.id}")
                                ) {
                                    Icon(
                                        imageVector = if (showDiagram) Icons.Rounded.VisibilityOff
                                        else Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (showDiagram) "Ẩn biểu đồ" else "Xem biểu đồ")
                                }
                                Button(
                                    onClick = { onApplySampleInCamera(sample) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("try_sample_${sample.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Thử góc máy này")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
