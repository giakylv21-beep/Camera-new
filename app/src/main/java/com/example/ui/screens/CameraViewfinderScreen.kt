package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RotateLeft
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.model.AspectRatioPreset
import com.example.model.CoachArrow
import com.example.model.CoachFeedbackStyle
import com.example.model.CompositionGridType
import com.example.model.ExperienceMode
import com.example.model.FilmStock
import com.example.model.FlashModeOption
import com.example.model.FocalLengthPreset
import com.example.model.ScenePreset
import com.example.model.WhiteBalancePreset
import com.example.ui.FiftyMmViewModel
import com.example.ui.LiveAiUiState
import com.example.ui.components.AnalogFrameCounterWindow
import com.example.ui.components.AspectRatioGlyph
import com.example.ui.components.ClassicMEvDial
import com.example.ui.components.ClassicMFlashButton
import com.example.ui.components.ClassicMGoldFlipButton
import com.example.ui.components.ClassicMModeLever
import com.example.ui.components.ClassicMRibbedThumbWheel
import com.example.ui.components.ClassicMShutterButton
import com.example.ui.components.ClassicMSilverGearButton
import com.example.ui.components.CompositionGridOverlay
import com.example.ui.components.CompositionGridPickerStrip
import com.example.ui.components.ElectronicLevelerOverlay
import com.example.ui.components.EvHalfSunGlyph
import com.example.ui.components.FilmAdvanceLeverControl
import com.example.ui.components.FilmTriCircleGlyph
import com.example.ui.components.FlashToggleGlyph
import com.example.ui.components.FocusSceneSliderSwitch
import com.example.ui.components.LiveHistogramBar
import com.example.ui.components.MechanicalLightMeterNeedle
import com.example.ui.components.ModularCameraToolbar
import com.example.ui.components.PillLeatherShutterButton
import com.example.ui.components.PillSettingsButton
import com.example.ui.components.RecessedCircularIconButton
import com.example.ui.components.RecessedGalleryButton
import com.example.ui.components.TactileLensAndFilmBarrel
import com.example.ui.components.ViewfinderSquareIconButton
import com.example.ui.components.ZoomControlCapsule
import com.example.ui.components.formatZoomRatioLabel
import com.example.ui.components.rememberBrushedSilverTexture
import com.example.ui.components.rememberMatteGraphiteTexture
import com.example.ui.components.rememberPebbleLeatherTexture
import com.example.ui.theme.BrassGold
import com.example.ui.theme.OpticalMint
import com.example.ui.theme.RangefinderRed
import com.example.util.RealTimeFrameAnalyzer
import kotlinx.coroutines.delay
import java.io.File
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CameraViewfinderScreen(
    viewModel: FiftyMmViewModel,
    isToolbarOpen: Boolean = false,
    onToggleToolbar: () -> Unit = {},
    onNavigateToFrameCritique: (Long) -> Unit,
    onNavigateToInspiration: () -> Unit,
    onNavigateToFilmRoll: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val configuration = LocalConfiguration.current

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val allFrames by viewModel.allFrames.collectAsStateWithLifecycle()
    val evIndex by viewModel.evIndex.collectAsStateWithLifecycle()
    val zoomRatio by viewModel.zoomRatio.collectAsStateWithLifecycle()
    val minZoomRatio by viewModel.minZoomRatio.collectAsStateWithLifecycle()
    val maxZoomRatio by viewModel.maxZoomRatio.collectAsStateWithLifecycle()
    val flashMode by viewModel.flashMode.collectAsStateWithLifecycle()
    val isHalfPressed by viewModel.isHalfPressed.collectAsStateWithLifecycle()
    val needsAdvance by viewModel.needsManualAdvance.collectAsStateWithLifecycle()
    val liveAiState by viewModel.liveAiState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val matteTexture = rememberMatteGraphiteTexture()
    val leatherTexture = rememberPebbleLeatherTexture()
    val silverTexture = rememberBrushedSilverTexture()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var useFrontCamera by remember { mutableStateOf(false) }
    var showControlsSheet by remember { mutableStateOf(false) }
    var shutterFlashVisible by remember { mutableStateOf(false) }
    var evMin by remember { mutableIntStateOf(-4) }
    var evMax by remember { mutableIntStateOf(4) }
    var showZoomBar by remember { mutableStateOf(false) }
    var zoomInteractionTick by remember { mutableIntStateOf(0) }

    val triggerZoomBar: () -> Unit = {
        showZoomBar = true
        zoomInteractionTick += 1
    }

    LaunchedEffect(zoomInteractionTick) {
        if (zoomInteractionTick > 0) {
            delay(2400L)
            showZoomBar = false
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.importPhotoFromPicker(uri, onNavigateToFrameCritique)
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(shutterFlashVisible) {
        if (shutterFlashVisible) {
            delay(110L)
            shutterFlashVisible = false
        }
    }

    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(2200L)
            viewModel.clearStatusBanner()
        }
    }

    val currentRollFrames = remember(allFrames, prefs.activeRollNumber) {
        allFrames.filter { it.rollNumber == prefs.activeRollNumber }
    }
    val latestThumb = currentRollFrames.firstOrNull()

    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose { analysisExecutor.shutdown() }
    }

    val mapFlashMode: (FlashModeOption) -> Int = { option ->
        when (option) {
            FlashModeOption.OFF -> ImageCapture.FLASH_MODE_OFF
            FlashModeOption.AUTO -> ImageCapture.FLASH_MODE_AUTO
            FlashModeOption.ON -> ImageCapture.FLASH_MODE_ON
        }
    }

    LaunchedEffect(hasCameraPermission, useFrontCamera, configuration.orientation, previewViewRef) {
        val pv = previewViewRef ?: return@LaunchedEffect
        if (!hasCameraPermission) return@LaunchedEffect

        val selector = if (useFrontCamera) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            CameraSelector.DEFAULT_BACK_CAMERA
        }
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val provider = runCatching { providerFuture.get() }.getOrNull() ?: return@addListener
            val targetRotation = pv.display?.rotation ?: Surface.ROTATION_0

            val preview = Preview.Builder()
                .setTargetRotation(targetRotation)
                .build()
                .apply {
                    surfaceProvider = pv.surfaceProvider
                }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .setFlashMode(mapFlashMode(flashMode))
                .setTargetRotation(targetRotation)
                .build()
            imageCaptureRef = capture

            val analysis = ImageAnalysis.Builder()
                .setTargetRotation(targetRotation)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .apply {
                    setAnalyzer(
                        analysisExecutor,
                        RealTimeFrameAnalyzer(
                            getRollDegrees = { viewModel.getRollDegrees() },
                            getPitchDegrees = { viewModel.getPitchDegrees() },
                            getSelectedGrid = { prefs.gridType },
                            isContextGridAuto = { prefs.contextAwareGridEnabled },
                            onTelemetry = { t -> viewModel.onAnalyzerTelemetry(t) }
                        )
                    )
                }

            runCatching {
                provider.unbindAll()
                val cam = provider.bindToLifecycle(
                    lifecycleOwner,
                    selector,
                    preview,
                    capture,
                    analysis
                )
                boundCamera = cam
            }
        }, ContextCompat.getMainExecutor(context))
    }

    LaunchedEffect(flashMode, imageCaptureRef) {
        imageCaptureRef?.flashMode = mapFlashMode(flashMode)
    }

    DisposableEffect(boundCamera, lifecycleOwner) {
        val cam = boundCamera
        val liveData = cam?.cameraInfo?.zoomState
        val observer = androidx.lifecycle.Observer<androidx.camera.core.ZoomState> { state ->
            viewModel.updateZoomBounds(state.minZoomRatio, state.maxZoomRatio)
        }
        liveData?.observe(lifecycleOwner, observer)
        onDispose { liveData?.removeObserver(observer) }
    }

    LaunchedEffect(boundCamera, zoomRatio, evIndex) {
        val cam = boundCamera ?: return@LaunchedEffect
        val zoomState = cam.cameraInfo.zoomState.value
        if (zoomState != null) {
            val targetZoom = zoomRatio.coerceIn(zoomState.minZoomRatio, zoomState.maxZoomRatio)
            cam.cameraControl.setZoomRatio(targetZoom)
        }
        val expState = cam.cameraInfo.exposureState
        if (expState.isExposureCompensationSupported) {
            evMin = expState.exposureCompensationRange.lower.coerceAtLeast(-6)
            evMax = expState.exposureCompensationRange.upper.coerceAtMost(6)
            val clamped = evIndex.coerceIn(evMin, evMax)
            cam.cameraControl.setExposureCompensationIndex(clamped)
        }
    }

    val fireShutter: () -> Unit = {
        val capture = imageCaptureRef
        if (capture != null) {
            shutterFlashVisible = true
            capture.takePicture(
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image: ImageProxy) {
                        val buffer = image.planes[0].buffer
                        val bytes = ByteArray(buffer.remaining())
                        buffer.get(bytes)
                        image.close()
                        viewModel.saveCapturedPhoto(
                            jpegBytes = bytes,
                            isFrontCamera = useFrontCamera,
                            onSaved = { frameId ->
                                onNavigateToFrameCritique(frameId)
                            }
                        )
                    }

                    override fun onError(exception: ImageCaptureException) {
                        viewModel.clearStatusBanner()
                    }
                }
            )
        }
    }

    val openLatestOrRoll: () -> Unit = {
        if (latestThumb != null) {
            onNavigateToFrameCritique(latestThumb.id)
        } else {
            onNavigateToFilmRoll()
        }
    }

    val activeGrid = if (prefs.experienceMode == ExperienceMode.BEGINNER) {
        prefs.gridType
    } else {
        if (prefs.contextAwareGridEnabled) telemetry.suggestedGrid else prefs.gridType
    }

    val viewfinderInnerPreview: @Composable (Boolean) -> Unit = { isLandscapeShell ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(if (isLandscapeShell) 6.dp else 10.dp))
                .background(Color(0xFF070707))
        ) {
            if (hasCameraPermission) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            var wasScaling = false
                            val scaleDetector = ScaleGestureDetector(
                                ctx,
                                object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                                    override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                                        wasScaling = true
                                        triggerZoomBar()
                                        return true
                                    }

                                    override fun onScale(detector: ScaleGestureDetector): Boolean {
                                        val current = boundCamera?.cameraInfo?.zoomState?.value?.zoomRatio
                                            ?: viewModel.zoomRatio.value
                                        val nextZoom = current * detector.scaleFactor
                                        viewModel.setZoomRatio(nextZoom, playFeedback = false)
                                        triggerZoomBar()
                                        return true
                                    }
                                }
                            )
                            setOnTouchListener { _, event ->
                                scaleDetector.onTouchEvent(event)
                                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                                    wasScaling = false
                                }
                                if (event.actionMasked == MotionEvent.ACTION_UP && !wasScaling) {
                                    val factory = meteringPointFactory
                                    val point = factory.createPoint(event.x, event.y)
                                    val action = FocusMeteringAction.Builder(point).build()
                                    boundCamera?.cameraControl?.startFocusAndMetering(action)
                                    performClick()
                                }
                                true
                            }
                        }.also { pv ->
                            previewViewRef = pv
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                // Pure RAW preview: no film stock or white-balance color tint overlays

                CompositionGridOverlay(
                    gridType = activeGrid,
                    baseColor = if (isLandscapeShell) Color(0xFFDCDAD2) else Color(0xFFE6E4DC),
                    strokeWidthDp = prefs.gridStrokeWidthDp.coerceAtMost(1.2f),
                    opacity = prefs.gridOpacity.coerceAtLeast(0.65f),
                    isCompositionLocked = telemetry.isCompositionLocked || isHalfPressed,
                    subjectNormX = telemetry.subjectNormX,
                    subjectNormY = telemetry.subjectNormY,
                    showSubjectGhostGuide = prefs.experienceMode != ExperienceMode.QUEST_FOCUS,
                    aspectRatio = prefs.aspectRatio
                )

                if (prefs.experienceMode == ExperienceMode.PRO) {
                    ElectronicLevelerOverlay(
                        rollDegrees = telemetry.rollDegrees,
                        isLevelLocked = telemetry.isLevelLocked
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .width(88.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x99121210))
                            .padding(4.dp)
                    ) {
                        LiveHistogramBar(bins = telemetry.histogram)
                    }
                }

                // Unified top-right 4 square quick buttons inside viewfinder (portrait & landscape)
                Row(
                    horizontalArrangement = Arrangement.spacedBy((-6).dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 4.dp)
                ) {
                    ViewfinderSquareIconButton(
                        contentDescriptionText = "Đổi tỉ lệ khung hình (${prefs.aspectRatio.label})",
                        testTagName = "quick_aspect_btn",
                        onClick = { viewModel.cycleAspectRatio() }
                    ) {
                        AspectRatioGlyph(ratioLabel = prefs.aspectRatio.label)
                    }

                    ViewfinderSquareIconButton(
                        contentDescriptionText = "Chỉnh bù trừ sáng EV",
                        testTagName = "quick_ev_btn",
                        onClick = { viewModel.cycleEvStep(evMin, evMax) }
                    ) {
                        EvHalfSunGlyph(evIndex = evIndex)
                    }

                    ViewfinderSquareIconButton(
                        contentDescriptionText = "Đổi lưới bố cục (${activeGrid.labelVi})",
                        testTagName = "quick_grid_square_btn",
                        onClick = { viewModel.cycleGrid() }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridOn,
                            contentDescription = null,
                            tint = Color(0xFFF3F3F0),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    ViewfinderSquareIconButton(
                        contentDescriptionText = "Chế độ RAW thuần gốc — chạm để mở thông số",
                        testTagName = "quick_raw_btn",
                        onClick = { showControlsSheet = true }
                    ) {
                        Text(
                            text = "RAW",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD166)
                        )
                    }
                }

                // Minimal floating bottom zoom + coaching stack inside viewfinder
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showZoomBar,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut() + slideOutVertically { it / 2 }
                    ) {
                        ZoomControlCapsule(
                            currentZoom = zoomRatio,
                            minZoom = minZoomRatio,
                            maxZoom = maxZoomRatio,
                            onSelectZoom = { target ->
                                viewModel.setZoomRatio(target, playFeedback = true)
                                triggerZoomBar()
                            }
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0x8810100E),
                            border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("quick_ai_btn")
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = liveAiState !is LiveAiUiState.Loading) {
                                    viewModel.requestLiveAiCoaching(previewViewRef?.bitmap)
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "AI soi bố cục",
                                    tint = BrassGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF5EFE6)
                                )
                            }
                        }

                    if (prefs.coachFeedbackStyle != CoachFeedbackStyle.HAPTIC_ONLY) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (telemetry.isCompositionLocked) {
                                OpticalMint.copy(alpha = 0.88f)
                            } else {
                                Color(0x8810100E)
                            },
                            border = BorderStroke(
                                0.6.dp,
                                if (telemetry.isCompositionLocked) OpticalMint else Color.White.copy(alpha = 0.20f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("quick_grid_btn")
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { viewModel.cycleGrid() }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                val arrowIcon = when (telemetry.arrow) {
                                    CoachArrow.MOVE_LEFT -> Icons.AutoMirrored.Rounded.ArrowBack
                                    CoachArrow.MOVE_RIGHT -> Icons.AutoMirrored.Rounded.ArrowForward
                                    CoachArrow.TILT_UP -> Icons.Rounded.ArrowUpward
                                    CoachArrow.TILT_DOWN -> Icons.Rounded.ArrowDownward
                                    CoachArrow.LEVEL_CW -> Icons.Rounded.RotateRight
                                    CoachArrow.LEVEL_CCW -> Icons.Rounded.RotateLeft
                                    CoachArrow.NONE -> Icons.Rounded.CheckCircle
                                }
                                Icon(
                                    imageVector = arrowIcon,
                                    contentDescription = telemetry.arrow.labelVi,
                                    tint = if (telemetry.isCompositionLocked) Color.Black else BrassGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                if (prefs.coachFeedbackStyle != CoachFeedbackStyle.VISUAL_ICONS) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = telemetry.microTip,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (telemetry.isCompositionLocked) Color.Black else Color(0xFFF5EFE6),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
                }

                // Live AI state pill
                when (val aiState = liveAiState) {
                    is LiveAiUiState.Loading -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xD8121210),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = BrassGold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Gemini đang phân tích...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    is LiveAiUiState.Success -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xE6181611),
                            border = BorderStroke(1.dp, BrassGold),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 44.dp, start = 12.dp, end = 12.dp)
                                .clickable { viewModel.resetLiveAiState() }
                        ) {
                            Text(
                                text = "AI: ${aiState.advice.microTip} (${aiState.advice.suggestedGrid.labelVi})",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    is LiveAiUiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RangefinderRed.copy(alpha = 0.90f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 44.dp, start = 12.dp, end = 12.dp)
                                .clickable { viewModel.resetLiveAiState() }
                        ) {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    LiveAiUiState.Idle -> Unit
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = shutterFlashVisible,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.78f)))
                }
            } else {
                // Permission prompt styled inside the dark retro viewfinder
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = BrassGold,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Khung ngắm quang học 50mm",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFF5EFE6),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Cấp quyền camera để ngắm và chụp, hoặc chọn ảnh để Gemini AI phân tích.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB5ACA0),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrassGold,
                                contentColor = Color(0xFF1A1200)
                            ),
                            modifier = Modifier.testTag("grant_camera_button")
                        ) {
                            Text("Cấp quyền")
                        }
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, BrassGold),
                            modifier = Modifier.testTag("picker_fallback_button")
                        ) {
                            Text("Chọn ảnh", color = BrassGold)
                        }
                    }
                }
            }

            if (statusBanner != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xE81C1B18),
                    border = BorderStroke(0.9.dp, BrassGold.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = statusBanner ?: "",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFF5EFE6),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight

        if (isLandscape) {
            // ═══════════════════════════════════════════════════════════════
            // LANDSCAPE: UNIFIED MATTE GRAPHITE + EMERALD BEZEL BODY
            // Matches portrait design exactly, adapted horizontally
            // ═══════════════════════════════════════════════════════════════
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val shader = ImageShader(matteTexture, TileMode.Repeated, TileMode.Repeated)
                        drawRect(brush = ShaderBrush(shader))
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.04f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.24f)
                                )
                            )
                        )
                    }
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Vertical + WindowInsetsSides.Start
                        )
                    )
            ) {
                // Emerald-bezel recessed viewfinder filling main width
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 6.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF28B463),
                                    Color(0xFF145A32),
                                    Color(0xFF1E8449),
                                    Color(0xFF114D2A)
                                )
                            )
                        )
                        .padding(2.5.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF10110F))
                        .padding(8.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val pad = (-4).dp.toPx()
                        val screwPts = listOf(
                            Offset(pad, pad),
                            Offset(size.width - pad, pad),
                            Offset(pad, size.height - pad),
                            Offset(size.width - pad, size.height - pad)
                        )
                        screwPts.forEach { pt ->
                            drawCircle(
                                color = Color(0xFF2E302C),
                                radius = 2.6.dp.toPx(),
                                center = pt
                            )
                            drawCircle(
                                color = Color(0xFF0A0B0A),
                                radius = 1.5.dp.toPx(),
                                center = pt
                            )
                        }
                    }
                    viewfinderInnerPreview(false)
                }

                // Right matte-graphite control deck (same controls & style as portrait)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .width(156.dp)
                        .fillMaxHeight()
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    // Header: debossed "50mm" + pill settings button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp)
                    ) {
                        Box {
                            Text(
                                text = "50mm",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 19.sp,
                                letterSpacing = 0.6.sp,
                                color = Color(0xFF424440),
                                modifier = Modifier.padding(top = 1.dp, start = 1.dp)
                            )
                            Text(
                                text = "50mm",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 19.sp,
                                letterSpacing = 0.6.sp,
                                color = Color(0xFF10110F)
                            )
                        }
                        PillSettingsButton(onClick = { showControlsSheet = true })
                    }

                    // Gallery thumbnail + frame count
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                    ) {
                        RecessedGalleryButton(
                            latestImagePath = latestThumb?.imagePath,
                            onClick = openLatestOrRoll
                        )
                        Text(
                            text = "R${prefs.activeRollNumber}\n${currentRollFrames.size.toString().padStart(2, '0')}/36",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF7B7E76),
                            textAlign = TextAlign.End,
                            lineHeight = 13.sp
                        )
                    }

                    // Flash | Camera Flip | Toolbar Toggle
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RecessedCircularIconButton(
                            icon = {
                                FlashToggleGlyph(
                                    flashMode = flashMode,
                                    tint = if (flashMode != FlashModeOption.OFF) {
                                        Color(0xFFFFD166)
                                    } else {
                                        Color(0xFF7D8079)
                                    }
                                )
                            },
                            contentDescriptionText = "Đèn flash: ${flashMode.labelVi}",
                            testTagName = "landscape_flash_btn",
                            onClick = { viewModel.cycleFlashMode() },
                            outerSize = 40.dp
                        )
                        RecessedCircularIconButton(
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Cameraswitch,
                                    contentDescription = null,
                                    tint = Color(0xFFDDE0DA),
                                    modifier = Modifier.size(17.dp)
                                )
                            },
                            contentDescriptionText = "Đổi camera trước sau",
                            testTagName = "quick_flip_btn",
                            onClick = { useFrontCamera = !useFrontCamera },
                            outerSize = 40.dp
                        )
                        RecessedCircularIconButton(
                            icon = {
                                Icon(
                                    imageVector = if (isToolbarOpen) Icons.Rounded.Close else Icons.Rounded.CameraAlt,
                                    contentDescription = null,
                                    tint = if (isToolbarOpen) BrassGold else Color(0xFFDDE0DA),
                                    modifier = Modifier.size(17.dp)
                                )
                            },
                            contentDescriptionText = if (isToolbarOpen) "Ẩn thanh công cụ" else "Mở thanh công cụ",
                            testTagName = "toggle_toolbar_btn",
                            onClick = onToggleToolbar,
                            outerSize = 40.dp,
                            highlightBorder = if (isToolbarOpen) BrassGold else Color(0xFF4B4E47)
                        )
                    }

                    // Mountain ↔ Person tactile slider (wide ↔ 2x zoom)
                    FocusSceneSliderSwitch(
                        focalLength = if (zoomRatio >= 1.5f) FocalLengthPreset.MM_50 else FocalLengthPreset.MM_28,
                        onToggle = { target ->
                            val nextZoom = if (target == FocalLengthPreset.MM_28) {
                                if (minZoomRatio < 0.95f) minZoomRatio else 1.0f
                            } else {
                                2.0f.coerceAtMost(maxZoomRatio)
                            }
                            viewModel.setZoomRatio(nextZoom, playFeedback = true)
                            triggerZoomBar()
                        }
                    )

                    // Wide pill leather 3-dot shutter (or manual advance lever)
                    if (!prefs.autoAdvanceFilm && needsAdvance) {
                        FilmAdvanceLeverControl(
                            needsAdvance = needsAdvance,
                            onAdvance = { viewModel.advanceFilmLever() }
                        )
                    } else {
                        PillLeatherShutterButton(
                            isHalfPressed = isHalfPressed,
                            needsAdvance = needsAdvance,
                            onHalfPressChanged = { viewModel.setHalfPressed(it) },
                            onCapture = fireShutter
                        )
                    }
                }

                // Vertical ergonomic pebble-grain leather handgrip strip (matching portrait bottom grip)
                Canvas(
                    modifier = Modifier
                        .width(20.dp)
                        .fillMaxHeight()
                ) {
                    val w = size.width
                    val h = size.height
                    val gripPath = Path().apply {
                        moveTo(w, 0f)
                        lineTo(w * 0.45f, 0f)
                        quadraticTo(w * 0.12f, h * 0.04f, w * 0.12f, h * 0.16f)
                        lineTo(w * 0.12f, h * 0.84f)
                        quadraticTo(w * 0.12f, h * 0.96f, w * 0.45f, h)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(
                        path = gripPath,
                        color = Color(0xFF0A0A09),
                        style = Stroke(width = 5.dp.toPx())
                    )
                    val shader = ImageShader(leatherTexture, TileMode.Repeated, TileMode.Repeated)
                    drawPath(path = gripPath, brush = ShaderBrush(shader))
                    drawPath(
                        path = gripPath,
                        color = Color.White.copy(alpha = 0.09f),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
            }
        } else {
            // ═══════════════════════════════════════════════════════════════
            // PORTRAIT: MATTE GRAPHITE + EMERALD BEZEL BODY (Image 1)
            // Embossed "50mm", Pill Shutter with 3 Dots, Contoured Leather Grip
            // ═══════════════════════════════════════════════════════════════
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val shader = ImageShader(matteTexture, TileMode.Repeated, TileMode.Repeated)
                        drawRect(brush = ShaderBrush(shader))
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.04f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.25f)
                                )
                            )
                        )
                    }
            ) {
                // Top embossed brand header bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    // Debossed "50mm" wordmark matching Image 1
                    Box {
                        Text(
                            text = "50mm",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 27.sp,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFF424440),
                            modifier = Modifier.padding(top = 1.dp, start = 1.dp)
                        )
                        Text(
                            text = "50mm",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 27.sp,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFF10110F)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "R${prefs.activeRollNumber} · ${currentRollFrames.size.toString().padStart(2, '0')}/36",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF7B7E76)
                        )
                        PillSettingsButton(onClick = { showControlsSheet = true })
                    }
                }

                // Emerald-bezel recessed viewfinder with embossed side grip ticks
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .drawBehind {
                            // Subtle embossed grip notches on left top and right bottom edges (Image 1)
                            val tickColorDark = Color(0xFF10110F)
                            val tickColorLight = Color(0xFF4A4D46)
                            repeat(5) { idx ->
                                val ly = 26.dp.toPx() + idx * 8.dp.toPx()
                                drawLine(
                                    color = tickColorDark,
                                    start = Offset(3.dp.toPx(), ly),
                                    end = Offset(14.dp.toPx(), ly),
                                    strokeWidth = 2.dp.toPx()
                                )
                                drawLine(
                                    color = tickColorLight,
                                    start = Offset(3.dp.toPx(), ly + 1.5.dp.toPx()),
                                    end = Offset(14.dp.toPx(), ly + 1.5.dp.toPx()),
                                    strokeWidth = 1.dp.toPx()
                                )

                                val ry = size.height - 62.dp.toPx() + idx * 8.dp.toPx()
                                drawLine(
                                    color = tickColorDark,
                                    start = Offset(size.width - 14.dp.toPx(), ry),
                                    end = Offset(size.width - 3.dp.toPx(), ry),
                                    strokeWidth = 2.dp.toPx()
                                )
                                drawLine(
                                    color = tickColorLight,
                                    start = Offset(size.width - 14.dp.toPx(), ry + 1.5.dp.toPx()),
                                    end = Offset(size.width - 3.dp.toPx(), ry + 1.5.dp.toPx()),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                        }
                        .padding(horizontal = 20.dp, vertical = 2.dp)
                ) {
                    // Outer Emerald Green Metallic Anodized Bezel
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF28B463),
                                        Color(0xFF145A32),
                                        Color(0xFF1E8449),
                                        Color(0xFF114D2A)
                                    )
                                )
                            )
                            .padding(2.5.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF10110F))
                            .padding(10.dp)
                    ) {
                        // Subtle corner screws on inner dark bezel
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val pad = (-5).dp.toPx()
                            val screwPts = listOf(
                                Offset(pad, pad),
                                Offset(size.width - pad, pad),
                                Offset(pad, size.height - pad),
                                Offset(size.width - pad, size.height - pad)
                            )
                            screwPts.forEach { pt ->
                                drawCircle(
                                    color = Color(0xFF2E302C),
                                    radius = 2.8.dp.toPx(),
                                    center = pt
                                )
                                drawCircle(
                                    color = Color(0xFF0A0B0A),
                                    radius = 1.6.dp.toPx(),
                                    center = pt
                                )
                            }
                        }
                        viewfinderInnerPreview(false)
                    }
                }

                // Lower camera control deck (exact layout of Image 1)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, bottom = 6.dp, start = 24.dp, end = 24.dp)
                ) {
                    // Row 1: Recessed Gallery | Recessed Flash | Landscape-Portrait Slider
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RecessedGalleryButton(
                            latestImagePath = latestThumb?.imagePath,
                            onClick = openLatestOrRoll
                        )

                        RecessedCircularIconButton(
                            icon = {
                                FlashToggleGlyph(
                                    flashMode = flashMode,
                                    tint = if (flashMode != FlashModeOption.OFF) {
                                        Color(0xFFFFD166)
                                    } else {
                                        Color(0xFF7D8079)
                                    }
                                )
                            },
                            contentDescriptionText = "Đèn flash: ${flashMode.labelVi}",
                            testTagName = "portrait_flash_btn",
                            onClick = { viewModel.cycleFlashMode() },
                            outerSize = 46.dp
                        )

                        FocusSceneSliderSwitch(
                            focalLength = if (zoomRatio >= 1.5f) FocalLengthPreset.MM_50 else FocalLengthPreset.MM_28,
                            onToggle = { target ->
                                val nextZoom = if (target == FocalLengthPreset.MM_28) {
                                    if (minZoomRatio < 0.95f) minZoomRatio else 1.0f
                                } else {
                                    2.0f.coerceAtMost(maxZoomRatio)
                                }
                                viewModel.setZoomRatio(nextZoom, playFeedback = true)
                                triggerZoomBar()
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Row 2: Camera Flip | Wide Pill Leather Shutter (3 dots) | Toolbar Toggle Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier.width(84.dp)
                        ) {
                            RecessedCircularIconButton(
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Cameraswitch,
                                        contentDescription = null,
                                        tint = Color(0xFFDDE0DA),
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                contentDescriptionText = "Đổi camera trước sau",
                                testTagName = "quick_flip_btn",
                                onClick = { useFrontCamera = !useFrontCamera },
                                outerSize = 42.dp
                            )
                        }

                        PillLeatherShutterButton(
                            isHalfPressed = isHalfPressed,
                            needsAdvance = needsAdvance,
                            onHalfPressChanged = { viewModel.setHalfPressed(it) },
                            onCapture = fireShutter
                        )

                        Box(
                            contentAlignment = Alignment.CenterEnd,
                            modifier = Modifier.width(84.dp)
                        ) {
                            if (!prefs.autoAdvanceFilm && needsAdvance) {
                                FilmAdvanceLeverControl(
                                    needsAdvance = needsAdvance,
                                    onAdvance = { viewModel.advanceFilmLever() }
                                )
                            } else {
                                RecessedCircularIconButton(
                                    icon = {
                                        Icon(
                                            imageVector = if (isToolbarOpen) Icons.Rounded.Close else Icons.Rounded.CameraAlt,
                                            contentDescription = null,
                                            tint = if (isToolbarOpen) BrassGold else Color(0xFFDDE0DA),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    contentDescriptionText = if (isToolbarOpen) "Ẩn thanh công cụ" else "Mở thanh công cụ",
                                    testTagName = "toggle_toolbar_btn",
                                    onClick = onToggleToolbar,
                                    outerSize = 42.dp,
                                    highlightBorder = if (isToolbarOpen) BrassGold else Color(0xFF4B4E47)
                                )
                            }
                        }
                    }
                }

                // Bottom Ergonomic Contoured Pebble-Grain Leather Handgrip (Image 1)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    val w = size.width
                    val h = size.height

                    val gripPath = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, h * 0.72f)
                        quadraticTo(w * 0.03f, h * 0.42f, w * 0.14f, h * 0.40f)
                        lineTo(w * 0.62f, h * 0.40f)
                        cubicTo(w * 0.70f, h * 0.40f, w * 0.72f, h * 0.06f, w * 0.80f, h * 0.06f)
                        lineTo(w * 0.94f, h * 0.06f)
                        quadraticTo(w * 0.99f, h * 0.06f, w, h * 0.24f)
                        lineTo(w, h)
                        close()
                    }

                    // Soft dark outer crease shadow
                    drawPath(
                        path = gripPath,
                        color = Color(0xFF0A0A09),
                        style = Stroke(width = 6.dp.toPx())
                    )
                    // Pebble leather fill
                    val shader = ImageShader(leatherTexture, TileMode.Repeated, TileMode.Repeated)
                    drawPath(path = gripPath, brush = ShaderBrush(shader))
                    // Subtle top specular rim along ergonomic ridge
                    drawPath(
                        path = gripPath,
                        color = Color.White.copy(alpha = 0.09f),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
            }
        }
    }

    // Collapsible Optical Parameters, Aspect Ratios, Grid Visual Picker, Film & Presets Bottom Sheet
    if (showControlsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showControlsSheet = false },
            containerColor = Color(0xFF171511),
            contentColor = Color(0xFFF5EFE6)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Lưới bố cục & Thông số máy",
                        style = MaterialTheme.typography.titleLarge,
                        color = BrassGold
                    )
                    AnalogFrameCounterWindow(
                        frameCount = currentRollFrames.size,
                        rollNumber = prefs.activeRollNumber
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Tỉ lệ khung hình",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFE5DFD3),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    AspectRatioPreset.entries.forEach { ratio ->
                        val selected = prefs.aspectRatio == ratio
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) BrassGold else Color(0xFF231F1A),
                            border = BorderStroke(
                                1.dp,
                                if (selected) BrassGold else Color(0xFF3A352D)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("aspect_${ratio.name}")
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.selectAspectRatio(ratio) }
                        ) {
                            Text(
                                text = ratio.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color(0xFF1A1200) else Color(0xFFE5DFD3),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Thu phóng ống kính (${formatZoomRatioLabel(minZoomRatio)} – ${formatZoomRatioLabel(maxZoomRatio)})",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFE5DFD3)
                    )
                    Text(
                        text = formatZoomRatioLabel(zoomRatio),
                        style = MaterialTheme.typography.labelLarge,
                        color = BrassGold
                    )
                }
                Slider(
                    value = zoomRatio.coerceIn(minZoomRatio, maxZoomRatio),
                    onValueChange = {
                        viewModel.setZoomRatio(it, playFeedback = false)
                        triggerZoomBar()
                    },
                    valueRange = minZoomRatio..maxZoomRatio.coerceAtLeast(minZoomRatio + 0.1f),
                    colors = SliderDefaults.colors(
                        thumbColor = BrassGold,
                        activeTrackColor = BrassGold,
                        inactiveTrackColor = Color(0xFF3A352D)
                    ),
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .testTag("zoom_sheet_slider")
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Chọn bố cục (${CompositionGridType.entries.size} kiểu)",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFE5DFD3),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                CompositionGridPickerStrip(
                    selectedGrid = prefs.gridType,
                    onSelectGrid = { grid ->
                        viewModel.audioHaptics.playDialClick(prefs.shutterSoundEnabled)
                        viewModel.updatePreferences {
                            it.copy(gridType = grid, contextAwareGridEnabled = false)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    color = Color(0xFF2B261E),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))

                TactileLensAndFilmBarrel(
                    focalLength = prefs.focalLength,
                    aperture = prefs.aperture,
                    filmStock = prefs.filmStock,
                    evIndex = evIndex,
                    onSelectFocal = { viewModel.selectFocalLength(it) },
                    onSelectAperture = { viewModel.selectAperture(it) },
                    onSelectFilm = { viewModel.selectFilmStock(it) },
                    onAdjustEv = { delta -> viewModel.adjustEvIndex(delta, evMin, evMax) }
                )

                Spacer(modifier = Modifier.height(6.dp))
                MechanicalLightMeterNeedle(
                    evIndex = evIndex,
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))
                ModularCameraToolbar(
                    leftHanded = prefs.leftHandedToolbar,
                    showQuickGrid = prefs.showQuickGridTool,
                    showClutterCheck = prefs.showClutterCheckTool,
                    showInspiration = prefs.showInspirationTool,
                    isAiChecking = liveAiState is LiveAiUiState.Loading,
                    onCycleGrid = { viewModel.cycleGrid() },
                    onRunAiCheck = {
                        showControlsSheet = false
                        viewModel.requestLiveAiCoaching(previewViewRef?.bitmap)
                    },
                    onOpenInspiration = {
                        showControlsSheet = false
                        onNavigateToInspiration()
                    },
                    onOpenPresetsSheet = { },
                    onPickPhoto = {
                        showControlsSheet = false
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onSwitchCamera = { useFrontCamera = !useFrontCamera }
                )

                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(
                        text = "Chế độ khung ngắm",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFF5EFE6)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExperienceMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.experienceMode == mode,
                                onClick = { viewModel.updatePreferences { it.copy(experienceMode = mode) } },
                                label = { Text(mode.labelVi) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrassGold,
                                    selectedLabelColor = Color(0xFF1A1200)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Hồ sơ bối cảnh",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFF5EFE6)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ScenePreset.entries.forEach { preset ->
                            FilterChip(
                                selected = prefs.gridType == preset.gridType &&
                                    prefs.focalLength == preset.focalLength &&
                                    prefs.filmStock == preset.filmStock,
                                onClick = {
                                    viewModel.applyScenePreset(preset)
                                    showControlsSheet = false
                                },
                                label = { Text(preset.labelVi) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrassGold,
                                    selectedLabelColor = Color(0xFF1A1200)
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
