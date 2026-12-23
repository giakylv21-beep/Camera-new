package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraRoll
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.local.FilmFrameEntity
import com.example.model.CompositionGridType
import com.example.ui.CritiqueUiState
import com.example.ui.FiftyMmViewModel
import com.example.ui.RollReviewUiState
import com.example.ui.components.CompositionGridOverlay
import com.example.ui.theme.BrassGold
import com.example.ui.theme.OpticalMint
import com.example.ui.theme.RangefinderRed
import java.io.File

@Composable
fun FilmRollScreen(
    viewModel: FiftyMmViewModel,
    onOpenFrame: (Long) -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val allFrames by viewModel.allFrames.collectAsStateWithLifecycle()
    val rollReviewState by viewModel.rollReviewState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val activeRollFrames = remember(allFrames, prefs.activeRollNumber) {
        allFrames.filter { it.rollNumber == prefs.activeRollNumber }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.importPhotoFromPicker(uri, onOpenFrame)
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraRoll,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Cuộn phim #${prefs.activeRollNumber}",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                            }
                            Text(
                                text = "${activeRollFrames.size}/36 kiểu",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { (activeRollFrames.size / 36f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("import_photo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Nhập ảnh chấm điểm")
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.reviewRollWithAi(prefs.activeRollNumber, activeRollFrames)
                                },
                                enabled = activeRollFrames.isNotEmpty() && rollReviewState !is RollReviewUiState.Loading,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("develop_roll_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tráng & Nhận xét")
                            }
                        }

                        if (activeRollFrames.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { viewModel.startNewFilmRoll() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Lắp cuộn phim mới (36 kiểu)")
                            }
                        }
                    }
                }
            }

            // Film Roll AI Review Result Card
            if (rollReviewState !is RollReviewUiState.Idle) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    when (val state = rollReviewState) {
                        RollReviewUiState.Loading -> {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Gemini đang tráng & đánh giá cả cuộn phim...")
                                }
                            }
                        }
                        is RollReviewUiState.Success -> {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "${state.result.rollTitle} · Điểm TB ${state.result.averageScore}/100",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = state.result.summaryVi,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Thế mạnh: ${state.result.strongestSkillVi}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Mục tiêu tiếp theo: ${state.result.nextFocusVi}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        is RollReviewUiState.Error -> {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = state.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        RollReviewUiState.Idle -> Unit
                    }
                }
            }

            if (statusBanner != null) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = statusBanner ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (allFrames.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraRoll,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Cuộn phim đang trống",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Hãy chụp một bức ảnh bằng khung ngắm 50mm hoặc nhấn \"Nhập ảnh chấm điểm\" để Gemini AI phân tích bố cục chi tiết.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(allFrames, key = { it.id }) { frame ->
                    FilmFrameCard(
                        frame = frame,
                        onClick = { onOpenFrame(frame.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilmFrameCard(
    frame: FilmFrameEntity,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF151310)),
        border = BorderStroke(1.dp, Color(0xFF3E382E)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("film_frame_${frame.id}")
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    ) {
        Column {
            // Subtle 35mm film sprocket strip top edge
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0E0D0B))
                    .padding(vertical = 4.dp, horizontal = 6.dp)
            ) {
                repeat(7) {
                    Box(
                        modifier = Modifier
                            .size(width = 10.dp, height = 5.dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(Color(0xFF2B2720))
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(Color.Black)
            ) {
                AsyncImage(
                    model = File(frame.imagePath),
                    contentDescription = "Khung hình ${frame.frameIndex}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "#${frame.frameIndex.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassGold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
                if (frame.aiScore != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = OpticalMint.copy(alpha = 0.9f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "${frame.aiScore}/100",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "${frame.focalLengthLabel} · ${frame.filmStockName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFF5EFE6),
                    maxLines = 1
                )
                Text(
                    text = frame.aiRuleDetected ?: frame.gridUsedName,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB5ACA0),
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrameCritiqueDetailScreen(
    frameId: Long,
    viewModel: FiftyMmViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val allFrames by viewModel.allFrames.collectAsStateWithLifecycle()
    val critiqueState by viewModel.critiqueState.collectAsStateWithLifecycle()
    val frame = remember(allFrames, frameId) { allFrames.firstOrNull { it.id == frameId } }

    var showGridOverlay by remember { mutableStateOf(true) }

    LaunchedEffect(frameId) {
        viewModel.resetCritiqueState()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (frame != null) "Khung #${frame.frameIndex} · Cuộn ${frame.rollNumber}"
                        else "Phân tích bố cục"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("critique_back")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại"
                        )
                    }
                },
                actions = {
                    if (frame != null) {
                        IconButton(onClick = { showGridOverlay = !showGridOverlay }) {
                            Icon(
                                imageVector = Icons.Rounded.GridOn,
                                contentDescription = "Bật tắt lưới phân tích",
                                tint = if (showGridOverlay) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.exportFrameToGallery(frame) }) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = "Lưu vào thư viện"
                            )
                        }
                        IconButton(
                            onClick = {
                                viewModel.deleteFrame(frame.id)
                                onBack()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Xóa ảnh",
                                tint = RangefinderRed
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (frame == null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Text("Không tìm thấy khung hình.")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 640.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(MaterialTheme.shapes.large)
                        .background(Color.Black)
                ) {
                    AsyncImage(
                        model = File(frame.imagePath),
                        contentDescription = "Ảnh cần phân tích",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (showGridOverlay) {
                        val gridType = CompositionGridType.entries.firstOrNull {
                            it.labelVi == frame.gridUsedName
                        } ?: CompositionGridType.RULE_OF_THIRDS
                        CompositionGridOverlay(
                            gridType = gridType,
                            baseColor = BrassGold,
                            strokeWidthDp = 1.4f,
                            opacity = 0.72f,
                            isCompositionLocked = false,
                            subjectNormX = 0.5f,
                            subjectNormY = 0.5f,
                            showSubjectGhostGuide = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(frame.focalLengthLabel, frame.apertureLabel, frame.filmStockName).forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.analyzeFrameWithAi(frame) },
                    enabled = critiqueState !is CritiqueUiState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("run_smart_critique_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (frame.aiScore == null) "Chấm điểm & Phân tích AI"
                        else "Phân tích lại với Gemini AI",
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (val state = critiqueState) {
                    CritiqueUiState.Loading -> {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(18.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Gemini AI đang soi bố cục, ánh sáng và đường dẫn...")
                            }
                        }
                    }
                    is CritiqueUiState.Error -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = state.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    is CritiqueUiState.Success -> {
                        CritiqueReportCard(
                            score = state.result.overallScore,
                            rule = state.result.compositionRuleDetected,
                            lighting = state.result.lightingEvaluation,
                            strengths = state.result.strengths,
                            improvements = state.result.improvements,
                            nextShotTip = state.result.nextShotTip,
                            compositionScore = state.result.compositionScore,
                            lightingScore = state.result.lightingScore,
                            backgroundScore = state.result.backgroundScore,
                            colorTone = state.result.colorToneEvaluation,
                            verdict = state.result.verdictVi
                        )
                    }
                    CritiqueUiState.Idle -> {
                        if (frame.aiScore != null) {
                            CritiqueReportCard(
                                score = frame.aiScore,
                                rule = frame.aiRuleDetected ?: frame.gridUsedName,
                                lighting = frame.aiLightingNote ?: "",
                                strengths = frame.aiStrengthsPipe?.split("||")?.filter { it.isNotBlank() }.orEmpty(),
                                improvements = frame.aiImprovementsPipe?.split("||")?.filter { it.isNotBlank() }.orEmpty(),
                                nextShotTip = frame.aiNextShotTip ?: ""
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CritiqueReportCard(
    score: Int,
    rule: String,
    lighting: String,
    strengths: List<String>,
    improvements: List<String>,
    nextShotTip: String,
    compositionScore: Int? = null,
    lightingScore: Int? = null,
    backgroundScore: Int? = null,
    colorTone: String? = null,
    verdict: String? = null
) {
    val gradeLabel = when {
        score >= 85 -> "Xuất sắc"
        score >= 70 -> "Khá tốt"
        score >= 55 -> "Ổn định"
        else -> "Cần tinh chỉnh"
    }
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("critique_report_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Đánh giá Gemini AI · $gradeLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = rule,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (score >= 75) OpticalMint.copy(alpha = 0.2f) else BrassGold.copy(alpha = 0.2f),
                    border = BorderStroke(1.5.dp, if (score >= 75) OpticalMint else BrassGold)
                ) {
                    Text(
                        text = "$score/100",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (score >= 75) OpticalMint else BrassGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            if (!verdict.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = verdict,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (compositionScore != null || lightingScore != null || backgroundScore != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    compositionScore?.let { AiSubScoreRow("Bố cục", it, OpticalMint) }
                    lightingScore?.let { AiSubScoreRow("Ánh sáng", it, BrassGold) }
                    backgroundScore?.let { AiSubScoreRow("Hậu cảnh", it, MaterialTheme.colorScheme.secondary) }
                }
            }

            if (lighting.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Ánh sáng: $lighting",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!colorTone.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Màu sắc RAW: $colorTone",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (strengths.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text("Điểm làm tốt", style = MaterialTheme.typography.titleMedium, color = OpticalMint)
                Spacer(modifier = Modifier.height(6.dp))
                strengths.forEach { item ->
                    Row(modifier = Modifier.padding(vertical = 3.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = OpticalMint,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = item, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (improvements.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text("Gợi ý cải thiện góc máy", style = MaterialTheme.typography.titleMedium, color = BrassGold)
                Spacer(modifier = Modifier.height(6.dp))
                improvements.forEach { item ->
                    Row(modifier = Modifier.padding(vertical = 3.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = BrassGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = item, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (nextShotTip.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TipsAndUpdates,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Mẹo cho khung tiếp theo: $nextShotTip",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiSubScoreRow(
    label: String,
    score: Int,
    accent: androidx.compose.ui.graphics.Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(72.dp)
        )
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .weight(1f)
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "$score",
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            modifier = Modifier.width(28.dp)
        )
    }
}
