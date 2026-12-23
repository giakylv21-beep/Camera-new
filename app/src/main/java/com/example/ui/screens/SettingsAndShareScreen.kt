package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ai.ensureFirebaseAppInitialized
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOutFromGoogle
import com.example.model.AspectRatioPreset
import com.example.model.CoachFeedbackStyle
import com.example.model.CompositionGridType
import com.example.model.ExperienceMode
import com.example.ui.CloudSyncUiState
import com.example.ui.FiftyMmViewModel
import com.example.ui.theme.AppThemeMode
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsAndShareScreen(
    viewModel: FiftyMmViewModel,
    onAuthChanged: () -> Unit = {}
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val cloudState by viewModel.cloudCritiquesState.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isCloudSyncing.collectAsStateWithLifecycle()
    val syncMessage by viewModel.cloudSyncMessage.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val firebaseReady = remember(context) { ensureFirebaseAppInitialized(context) }
    val currentUser = remember(context, firebaseReady, cloudState) {
        if (firebaseReady) {
            runCatching { Firebase.auth.currentUser }.getOrNull()
        } else {
            null
        }
    }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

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
            // Section 0: Optional Google Account & Firebase Cloud Sync
            item {
                SettingsSectionCard(title = "Tài khoản & Đồng bộ (Tùy chọn)") {
                    if (currentUser == null) {
                        Text(
                            text = "Bạn có thể chụp ảnh và dùng Gemini AI ngay không cần đăng nhập. Đăng nhập Google nếu muốn sao lưu cài đặt và lịch sử điểm AI lên đám mây.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!authError.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = authError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (!firebaseReady) {
                                    authError = "Bản APK này chưa có cấu hình Firebase (google-services.json)."
                                    return@Button
                                }
                                authError = null
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        onAuthChanged()
                                    },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        authError = msg
                                    },
                                    onAuthCancelled = {
                                        isSigningIn = false
                                    }
                                )
                            },
                            enabled = !isSigningIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("google_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isSigningIn) "Đang đăng nhập..." else "Đăng nhập với Google")
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = "Tài khoản Google",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentUser.displayName?.takeIf { it.isNotBlank() }
                                        ?: "Người dùng 50mm",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = currentUser.email ?: "Đã đăng nhập bằng Google",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val statusText = when (val state = cloudState) {
                            is CloudSyncUiState.SignedOut -> "Sẵn sàng đồng bộ."
                            is CloudSyncUiState.Loading -> "Đang kết nối Firebase Firestore..."
                            is CloudSyncUiState.Success -> "Đã đồng bộ ${state.data.size} khung hình & điểm AI trên mây."
                            is CloudSyncUiState.Error -> "Chưa đồng bộ được: ${state.message}"
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (cloudState is CloudSyncUiState.Error) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDone,
                                    contentDescription = null,
                                    tint = if (cloudState is CloudSyncUiState.Error) {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = syncMessage ?: statusText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (cloudState is CloudSyncUiState.Error) {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { viewModel.syncCloudNow() },
                                enabled = !isSyncing,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sync_cloud_button")
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Sync,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSyncing) "Đang đồng bộ..." else "Đồng bộ ngay")
                            }

                            OutlinedButton(
                                onClick = {
                                    signOutFromGoogle(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onSignOutComplete = onAuthChanged
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Đăng xuất")
                            }
                        }
                    }
                }
            }

            // Section 1: Aesthetic Themes (Light / Dark)
            item {
                SettingsSectionCard(title = "Giao diện thẩm mỹ") {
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
