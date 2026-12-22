package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AspectRatioPreset
import com.example.model.CoachFeedbackStyle
import com.example.model.CompositionGridType
import com.example.model.ExperienceMode
import com.example.model.GridColorPreset
import com.example.ui.FiftyMmViewModel
import com.example.ui.theme.AppThemeMode
import com.example.util.QrCodeGenerator

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsAndShareScreen(
    viewModel: FiftyMmViewModel
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copiedFeedback by remember { mutableStateOf(false) }

    val qrBitmap = remember(prefs.shareDownloadUrl) {
        QrCodeGenerator.generateQrBitmap(prefs.shareDownloadUrl, sizePx = 512)
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Section 1: QR Code & Web Download / Share Link
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Mã QR & Đường link tải 50mm",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Quét mã QR hoặc sao chép đường link bên dưới để mở trang web ứng dụng trên thiết bị khác (bạn có thể thay bằng link file APK trực tiếp nếu muốn).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        if (qrBitmap != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                modifier = Modifier.padding(4.dp)
                            ) {
                                Image(
                                    bitmap = qrBitmap.asImageBitmap(),
                                    contentDescription = "Mã QR đường link ứng dụng 50mm",
                                    modifier = Modifier
                                        .size(188.dp)
                                        .padding(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = prefs.shareDownloadUrl,
                            onValueChange = { url ->
                                copiedFeedback = false
                                viewModel.updatePreferences { it.copy(shareDownloadUrl = url) }
                            },
                            label = { Text("Đường link web / tải APK") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("share_url_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(prefs.shareDownloadUrl))
                                    copiedFeedback = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("copy_link_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (copiedFeedback) "Đã chép!" else "Chép link")
                            }
                            Button(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Ứng dụng chụp ảnh 50mm")
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Trải nghiệm 50mm - Học chụp ảnh & bố cục AI: ${prefs.shareDownloadUrl}"
                                        )
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Chia sẻ đường link 50mm")
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("share_link_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Chia sẻ")
                            }
                        }
                    }
                }
            }

            // Section 2: Aesthetic Themes (Light / Dark / True Dark OLED)
            item {
                SettingsSectionCard(title = "Giao diện thẩm mỹ (Themes)") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { viewModel.updatePreferences { it.copy(themeMode = mode) } },
                                label = { Text(mode.labelVi) }
                            )
                        }
                    }
                }
            }

            // Section 3: Adaptive Experience Modes & AI Feedback Style
            item {
                SettingsSectionCard(title = "Trình độ & Kiểu gợi ý AI") {
                    Text("Chế độ hiển thị", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExperienceMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.experienceMode == mode,
                                onClick = { viewModel.updatePreferences { it.copy(experienceMode = mode) } },
                                label = { Text(mode.labelVi) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Kiểu phản hồi hướng dẫn AI", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CoachFeedbackStyle.entries.forEach { style ->
                            FilterChip(
                                selected = prefs.coachFeedbackStyle == style,
                                onClick = { viewModel.updatePreferences { it.copy(coachFeedbackStyle = style) } },
                                label = { Text(style.labelVi) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsToggleRow(
                        title = "Lưới động theo ngữ cảnh AI",
                        subtitle = "Tự động chuyển lưới 1/3, Tỷ lệ vàng, Đường dẫn theo cảnh thực tế",
                        checked = prefs.contextAwareGridEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.updatePreferences { it.copy(contextAwareGridEnabled = enabled) }
                        }
                    )
                }
            }

            // Section 4: Viewfinder Grid & Aspect Ratio Customization
            item {
                SettingsSectionCard(title = "Tùy chỉnh khung ngắm & tỉ lệ") {
                    Text("Tỉ lệ khung hình", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AspectRatioPreset.entries.forEach { ratio ->
                            FilterChip(
                                selected = prefs.aspectRatio == ratio,
                                onClick = { viewModel.selectAspectRatio(ratio) },
                                label = { Text(ratio.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Loại lưới bố cục", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompositionGridType.entries.forEach { grid ->
                            FilterChip(
                                selected = prefs.gridType == grid,
                                onClick = {
                                    viewModel.updatePreferences {
                                        it.copy(gridType = grid, contextAwareGridEnabled = false)
                                    }
                                },
                                label = { Text(grid.labelVi) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Màu đường lưới", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GridColorPreset.entries.forEach { preset ->
                            val selected = prefs.gridColor == preset
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(preset.color)
                                    .clickable {
                                        viewModel.updatePreferences { it.copy(gridColor = preset) }
                                    }
                            ) {
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.65f))
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Độ dày nét: ${String.format("%.1f", prefs.gridStrokeWidthDp)} dp",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = prefs.gridStrokeWidthDp,
                        onValueChange = { v -> viewModel.updatePreferences { it.copy(gridStrokeWidthDp = v) } },
                        valueRange = 0.8f..3.0f
                    )

                    Text(
                        text = "Độ trong suốt: ${(prefs.gridOpacity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = prefs.gridOpacity,
                        onValueChange = { v -> viewModel.updatePreferences { it.copy(gridOpacity = v) } },
                        valueRange = 0.25f..1.0f
                    )
                }
            }

            // Section 5: Modular Toolbar & Retro Camera Mechanics
            item {
                SettingsSectionCard(title = "Thanh công cụ & Cơ chế máy phim") {
                    SettingsToggleRow(
                        title = "Bố cục thuận tay trái",
                        subtitle = "Đảo thứ tự nút thanh công cụ khung ngắm",
                        checked = prefs.leftHandedToolbar,
                        onCheckedChange = { v -> viewModel.updatePreferences { it.copy(leftHandedToolbar = v) } }
                    )
                    SettingsToggleRow(
                        title = "Ghim nút chuyển lưới nhanh",
                        subtitle = "Hiển thị trên thanh công cụ khung ngắm",
                        checked = prefs.showQuickGridTool,
                        onCheckedChange = { v -> viewModel.updatePreferences { it.copy(showQuickGridTool = v) } }
                    )
                    SettingsToggleRow(
                        title = "Ghim nút AI soi bố cục",
                        subtitle = "Chụp nhanh khung ngắm gửi Gemini phân tích",
                        checked = prefs.showClutterCheckTool,
                        onCheckedChange = { v -> viewModel.updatePreferences { it.copy(showClutterCheckTool = v) } }
                    )
                    SettingsToggleRow(
                        title = "Âm thanh màn trập cơ khí",
                        subtitle = "Mô phỏng tiếng lạch cạch khi xoay vòng & bấm cò",
                        checked = prefs.shutterSoundEnabled,
                        onCheckedChange = { v -> viewModel.updatePreferences { it.copy(shutterSoundEnabled = v) } }
                    )
                    SettingsToggleRow(
                        title = "Tự động lên phim sau mỗi kiểu",
                        subtitle = "Tắt để dùng cần gạt lên phim thủ công như máy cơ",
                        checked = prefs.autoAdvanceFilm,
                        onCheckedChange = { v -> viewModel.updatePreferences { it.copy(autoAdvanceFilm = v) } }
                    )
                    SettingsToggleRow(
                        title = "In dấu ngày tháng thập niên 90",
                        subtitle = "Đóng dấu cam 'YY MM DD ở góc ảnh đã chụp",
                        checked = prefs.dateStampEnabled,
                        onCheckedChange = { v -> viewModel.updatePreferences { it.copy(dateStampEnabled = v) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
