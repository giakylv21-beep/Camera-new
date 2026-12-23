package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.CompositionAiRepository
import com.example.data.ai.LiveAiCoachAdvice
import com.example.data.ai.ensureFirebaseAppInitialized
import com.example.data.firebase.CloudFilmCritique
import com.example.data.firebase.FirestoreSyncRepository
import com.example.data.local.AppDatabase
import com.example.data.local.CuratedContentRepository
import com.example.data.local.FilmFrameEntity
import com.example.data.local.UserCameraPreferences
import com.example.data.local.UserPreferencesRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.example.model.ApertureStop
import com.example.model.AspectRatioPreset
import com.example.model.CoachFeedbackStyle
import com.example.model.CompositionGridType
import com.example.model.ExperienceMode
import com.example.model.FilmRollReviewResult
import com.example.model.FilmStock
import com.example.model.FlashModeOption
import com.example.model.FocalLengthPreset
import com.example.model.GridColorPreset
import com.example.model.InspirationSample
import com.example.model.LiveCompositionTelemetry
import com.example.model.ScenePreset
import com.example.model.SmartCritiqueResult
import com.example.model.WhiteBalancePreset
import com.example.ui.theme.AppThemeMode
import com.example.util.HorizonSensorManager
import com.example.util.ImageProcessingUtils
import com.example.util.RetroAudioHaptics
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "FiftyMmViewModel"

sealed interface CritiqueUiState {
    data object Idle : CritiqueUiState
    data object Loading : CritiqueUiState
    data class Success(val result: SmartCritiqueResult) : CritiqueUiState
    data class Error(val message: String) : CritiqueUiState
}

sealed interface LiveAiUiState {
    data object Idle : LiveAiUiState
    data object Loading : LiveAiUiState
    data class Success(val advice: LiveAiCoachAdvice) : LiveAiUiState
    data class Error(val message: String) : LiveAiUiState
}

sealed interface RollReviewUiState {
    data object Idle : RollReviewUiState
    data object Loading : RollReviewUiState
    data class Success(val result: FilmRollReviewResult) : RollReviewUiState
    data class Error(val message: String) : RollReviewUiState
}

sealed interface CloudSyncUiState<out T> {
    data object SignedOut : CloudSyncUiState<Nothing>
    data object Loading : CloudSyncUiState<Nothing>
    data class Success<T>(val data: T) : CloudSyncUiState<T>
    data class Error(val message: String) : CloudSyncUiState<Nothing>
}

class FiftyMmViewModel @JvmOverloads constructor(
    application: Application,
    private val cloudSyncRepo: FirestoreSyncRepository? = null
) : AndroidViewModel(application) {

    companion object {
        fun factory(application: Application, db: FirebaseFirestore?): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    FiftyMmViewModel(
                        application = application,
                        cloudSyncRepo = db?.let { FirestoreSyncRepository(it) }
                    )
                }
            }
    }

    private val prefsRepo = UserPreferencesRepository(application)
    private val dao = AppDatabase.getInstance(application).filmRollDao()
    private val aiRepo = CompositionAiRepository()
    private val sensorManager = HorizonSensorManager(application)
    val audioHaptics = RetroAudioHaptics(application)

    val preferences: StateFlow<UserCameraPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserCameraPreferences()
    )

    val allFrames: StateFlow<List<FilmFrameEntity>> = dao.observeAllFrames().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val cloudCritiquesState: StateFlow<CloudSyncUiState<List<CloudFilmCritique>>> =
        if (cloudSyncRepo == null) {
            MutableStateFlow<CloudSyncUiState<List<CloudFilmCritique>>>(CloudSyncUiState.SignedOut)
                .asStateFlow()
        } else {
            cloudSyncRepo.observeFilmCritiques()
                .map<List<CloudFilmCritique>, CloudSyncUiState<List<CloudFilmCritique>>> {
                    CloudSyncUiState.Success(it)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    emit(
                        CloudSyncUiState.Error(
                            rootError.localizedMessage ?: "Không thể đồng bộ dữ liệu đám mây."
                        )
                    )
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = CloudSyncUiState.Loading
                )
        }

    private val _isCloudSyncing = MutableStateFlow(false)
    val isCloudSyncing: StateFlow<Boolean> = _isCloudSyncing.asStateFlow()

    private val _cloudSyncMessage = MutableStateFlow<String?>(null)
    val cloudSyncMessage: StateFlow<String?> = _cloudSyncMessage.asStateFlow()

    private val _telemetry = MutableStateFlow(LiveCompositionTelemetry())
    val telemetry: StateFlow<LiveCompositionTelemetry> = _telemetry.asStateFlow()

    private val _evIndex = MutableStateFlow(0)
    val evIndex: StateFlow<Int> = _evIndex.asStateFlow()

    private val _zoomRatio = MutableStateFlow(1.0f)
    val zoomRatio: StateFlow<Float> = _zoomRatio.asStateFlow()

    private val _minZoomRatio = MutableStateFlow(1.0f)
    val minZoomRatio: StateFlow<Float> = _minZoomRatio.asStateFlow()

    private val _maxZoomRatio = MutableStateFlow(5.0f)
    val maxZoomRatio: StateFlow<Float> = _maxZoomRatio.asStateFlow()

    private val _flashMode = MutableStateFlow(FlashModeOption.OFF)
    val flashMode: StateFlow<FlashModeOption> = _flashMode.asStateFlow()

    private val _whiteBalance = MutableStateFlow(WhiteBalancePreset.AUTO)
    val whiteBalance: StateFlow<WhiteBalancePreset> = _whiteBalance.asStateFlow()

    private val _isHalfPressed = MutableStateFlow(false)
    val isHalfPressed: StateFlow<Boolean> = _isHalfPressed.asStateFlow()

    private val _needsManualAdvance = MutableStateFlow(false)
    val needsManualAdvance: StateFlow<Boolean> = _needsManualAdvance.asStateFlow()

    private val _lastCapturedFrameId = MutableStateFlow<Long?>(null)
    val lastCapturedFrameId: StateFlow<Long?> = _lastCapturedFrameId.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _critiqueState = MutableStateFlow<CritiqueUiState>(CritiqueUiState.Idle)
    val critiqueState: StateFlow<CritiqueUiState> = _critiqueState.asStateFlow()

    private val _liveAiState = MutableStateFlow<LiveAiUiState>(LiveAiUiState.Idle)
    val liveAiState: StateFlow<LiveAiUiState> = _liveAiState.asStateFlow()

    private val _rollReviewState = MutableStateFlow<RollReviewUiState>(RollReviewUiState.Idle)
    val rollReviewState: StateFlow<RollReviewUiState> = _rollReviewState.asStateFlow()

    private var latestRollDeg = 0f
    private var latestPitchDeg = 0f
    private var wasLockedLastTick = false

    val inspirationSamples: List<InspirationSample> = CuratedContentRepository.inspirationSamples

    init {
        audioHaptics.initTts()
        viewModelScope.launch {
            sensorManager.observeAngles().collect { (roll, pitch) ->
                latestRollDeg = roll
                latestPitchDeg = pitch
                _telemetry.value = _telemetry.value.copy(
                    rollDegrees = roll,
                    pitchDegrees = pitch,
                    isLevelLocked = kotlin.math.abs(roll) <= 2.2f
                )
            }
        }
    }

    fun getRollDegrees(): Float = latestRollDeg
    fun getPitchDegrees(): Float = latestPitchDeg

    fun onAnalyzerTelemetry(next: LiveCompositionTelemetry) {
        _telemetry.value = next
        if (next.isCompositionLocked && !wasLockedLastTick) {
            audioHaptics.vibrateSnap()
        }
        wasLockedLastTick = next.isCompositionLocked

        if (preferences.value.coachFeedbackStyle == CoachFeedbackStyle.VOICE_TTS &&
            next.microTip.isNotBlank()
        ) {
            audioHaptics.speakCoachingTip(next.microTip)
        }
    }

    fun setHalfPressed(pressed: Boolean) {
        if (_isHalfPressed.value != pressed) {
            _isHalfPressed.value = pressed
            if (pressed) {
                audioHaptics.vibrateSnap()
            }
        }
    }

    fun adjustEvIndex(delta: Int, minIdx: Int = -4, maxIdx: Int = 4) {
        val next = (_evIndex.value + delta).coerceIn(minIdx, maxIdx)
        if (next != _evIndex.value) {
            _evIndex.value = next
            audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
            audioHaptics.vibrateSnap()
        }
    }

    fun setEvIndex(index: Int) {
        val clamped = index.coerceIn(-4, 4)
        if (clamped != _evIndex.value) {
            _evIndex.value = clamped
            audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
            audioHaptics.vibrateSnap()
        }
    }

    fun updatePreferences(transform: (UserCameraPreferences) -> UserCameraPreferences) {
        viewModelScope.launch {
            prefsRepo.update(transform)
        }
    }

    fun cycleGrid() {
        val entries = CompositionGridType.entries
        val current = preferences.value.gridType
        val next = entries[(entries.indexOf(current) + 1) % entries.size]
        audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
        updatePreferences { it.copy(gridType = next, contextAwareGridEnabled = false) }
    }

    fun selectFocalLength(focal: FocalLengthPreset) {
        audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
        audioHaptics.vibrateSnap()
        updatePreferences { it.copy(focalLength = focal) }
    }

    fun selectAspectRatio(ratio: AspectRatioPreset) {
        audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
        audioHaptics.vibrateSnap()
        updatePreferences { it.copy(aspectRatio = ratio) }
    }

    fun cycleAspectRatio() {
        val entries = AspectRatioPreset.entries
        val current = preferences.value.aspectRatio
        val next = entries[(entries.indexOf(current) + 1) % entries.size]
        selectAspectRatio(next)
    }

    fun cycleFlashMode() {
        val entries = FlashModeOption.entries
        val next = entries[(entries.indexOf(_flashMode.value) + 1) % entries.size]
        _flashMode.value = next
        audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
        audioHaptics.vibrateSnap()
        _statusBanner.value = "Flash: ${next.labelVi}"
    }

    fun cycleWhiteBalance() {
        val entries = WhiteBalancePreset.entries
        val next = entries[(entries.indexOf(_whiteBalance.value) + 1) % entries.size]
        _whiteBalance.value = next
        audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
        audioHaptics.vibrateSnap()
        _statusBanner.value = "Cân bằng trắng: ${next.labelVi}"
    }

    fun cycleEvStep(minIdx: Int = -4, maxIdx: Int = 4) {
        val stops = listOf(-4, -2, 0, 2, 4)
        val curIdx = stops.indexOfFirst { it >= _evIndex.value }.takeIf { it >= 0 } ?: 2
        val target = stops[(curIdx + 1) % stops.size].coerceIn(minIdx, maxIdx)
        _evIndex.value = target
        audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
        audioHaptics.vibrateSnap()
        val evStops = target * 0.5f
        val label = when {
            target == 0 -> "0"
            evStops % 1f == 0f -> if (evStops > 0) "+${evStops.toInt()}" else "${evStops.toInt()}"
            else -> String.format(java.util.Locale.US, "%+.1f", evStops)
        }
        _statusBanner.value = "Bù sáng EV: $label"
    }

    fun updateZoomBounds(minZoom: Float, maxZoom: Float) {
        val safeMin = minZoom.coerceAtLeast(0.4f).coerceAtMost(1.0f)
        val safeMax = maxZoom.coerceAtLeast(1.0f).coerceAtMost(5.0f)
        _minZoomRatio.value = safeMin
        _maxZoomRatio.value = safeMax
        _zoomRatio.value = _zoomRatio.value.coerceIn(safeMin, safeMax)
    }

    fun setZoomRatio(ratio: Float, playFeedback: Boolean = false) {
        val clamped = ratio.coerceIn(_minZoomRatio.value, _maxZoomRatio.value)
        if (kotlin.math.abs(clamped - _zoomRatio.value) >= 0.01f) {
            _zoomRatio.value = clamped
            if (playFeedback) {
                audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
                audioHaptics.vibrateSnap()
            }
        }
    }

    fun selectAperture(aperture: ApertureStop) {
        audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
        updatePreferences { it.copy(aperture = aperture) }
    }

    fun selectFilmStock(stock: FilmStock) {
        audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
        updatePreferences { it.copy(filmStock = stock) }
    }

    fun applyScenePreset(preset: ScenePreset) {
        audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
        updatePreferences {
            it.copy(
                gridType = preset.gridType,
                focalLength = preset.focalLength,
                filmStock = preset.filmStock,
                contextAwareGridEnabled = false
            )
        }
        _statusBanner.value = "Đã bật hồ sơ ${preset.labelVi}: ${preset.hintVi}"
    }

    fun applyInspirationSample(sample: InspirationSample) {
        setZoomRatio(sample.recommendedZoom, playFeedback = true)
        updatePreferences {
            it.copy(
                gridType = sample.gridType,
                aspectRatio = sample.targetAspectRatio,
                focalLength = sample.preset.focalLength,
                filmStock = FilmStock.NATURAL,
                contextAwareGridEnabled = false
            )
        }
        val zoomText = if (sample.recommendedZoom < 1f) {
            String.format(java.util.Locale.US, "%.1fx", sample.recommendedZoom)
        } else {
            "${sample.recommendedZoom.toInt()}x"
        }
        _statusBanner.value = "Áp dụng: ${sample.ruleLabelVi} · $zoomText · ${sample.targetAspectRatio.label}"
    }

    fun advanceFilmLever() {
        if (_needsManualAdvance.value) {
            _needsManualAdvance.value = false
            audioHaptics.playDialClick(preferences.value.shutterSoundEnabled)
            audioHaptics.vibrateSnap()
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun saveCapturedPhoto(
        jpegBytes: ByteArray,
        isFrontCamera: Boolean,
        onSaved: (Long) -> Unit
    ) {
        val prefs = preferences.value
        audioHaptics.playMechanicalShutter(prefs.shutterSoundEnabled)
        audioHaptics.vibrateShutterMirrorSlap()

        viewModelScope.launch {
            try {
                val frameId = withContext(Dispatchers.IO) {
                    val processed = ImageProcessingUtils.decodeAndTransformCapturedBytes(
                        jpegBytes = jpegBytes,
                        focalLength = prefs.focalLength,
                        aspectRatio = prefs.aspectRatio,
                        filmStock = prefs.filmStock,
                        whiteBalance = _whiteBalance.value,
                        applyDateStamp = prefs.dateStampEnabled,
                        isFrontCamera = isFrontCamera
                    )
                    val path = ImageProcessingUtils.saveBitmapToAppStorage(
                        getApplication(),
                        processed,
                        prefix = "roll${prefs.activeRollNumber}"
                    )
                    processed.recycle()

                    val currentCount = dao.countFramesInRoll(prefs.activeRollNumber)
                    var rollNum = prefs.activeRollNumber
                    var nextIndex = currentCount + 1
                    if (nextIndex > 36) {
                        rollNum += 1
                        nextIndex = 1
                        prefsRepo.update { it.copy(activeRollNumber = rollNum) }
                    }

                    val zoomLabel = if (kotlin.math.abs(_zoomRatio.value - kotlin.math.round(_zoomRatio.value)) < 0.05f) {
                        "${kotlin.math.round(_zoomRatio.value).toInt()}x"
                    } else {
                        String.format(java.util.Locale.US, "%.1fx", _zoomRatio.value)
                    }
                    val entity = FilmFrameEntity(
                        rollNumber = rollNum,
                        frameIndex = nextIndex,
                        imagePath = path,
                        createdAtMillis = System.currentTimeMillis(),
                        focalLengthLabel = zoomLabel,
                        apertureLabel = prefs.aperture.label,
                        filmStockName = "RAW",
                        gridUsedName = prefs.gridType.labelVi,
                        questId = null,
                        questTitle = null,
                        dateStamped = prefs.dateStampEnabled
                    )
                    dao.insertFrame(entity)
                }

                _lastCapturedFrameId.value = frameId
                if (!prefs.autoAdvanceFilm) {
                    _needsManualAdvance.value = true
                }
                _statusBanner.value = "Đã lưu khung hình vào cuộn phim #${prefs.activeRollNumber}"
                viewModelScope.launch(Dispatchers.IO) {
                    cloudSyncRepo?.syncFilmFrame(
                        FilmFrameEntity(
                            id = frameId,
                            rollNumber = prefs.activeRollNumber,
                            frameIndex = (dao.countFramesInRoll(prefs.activeRollNumber)).coerceIn(1, 36),
                            imagePath = "",
                            createdAtMillis = System.currentTimeMillis(),
                            focalLengthLabel = if (kotlin.math.abs(_zoomRatio.value - kotlin.math.round(_zoomRatio.value)) < 0.05f) {
                                "${kotlin.math.round(_zoomRatio.value).toInt()}x"
                            } else {
                                String.format(java.util.Locale.US, "%.1fx", _zoomRatio.value)
                            },
                            apertureLabel = prefs.aperture.label,
                            filmStockName = "RAW",
                            gridUsedName = prefs.gridType.labelVi,
                            dateStamped = prefs.dateStampEnabled
                        )
                    )
                }
                onSaved(frameId)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save captured photo", e)
                _statusBanner.value = "Không thể lưu ảnh: ${e.localizedMessage ?: "Lỗi bộ nhớ"}"
            }
        }
    }

    fun importPhotoFromPicker(uri: Uri, onImported: (Long) -> Unit) {
        val prefs = preferences.value
        viewModelScope.launch {
            try {
                val frameId = withContext(Dispatchers.IO) {
                    val bitmap = ImageProcessingUtils.loadBitmapFromUri(getApplication(), uri)
                        ?: error("Không thể đọc ảnh đã chọn.")
                    val path = ImageProcessingUtils.saveBitmapToAppStorage(
                        getApplication(),
                        bitmap,
                        prefix = "import"
                    )
                    bitmap.recycle()
                    val currentCount = dao.countFramesInRoll(prefs.activeRollNumber)
                    dao.insertFrame(
                        FilmFrameEntity(
                            rollNumber = prefs.activeRollNumber,
                            frameIndex = (currentCount + 1).coerceAtMost(36),
                            imagePath = path,
                            createdAtMillis = System.currentTimeMillis(),
                            focalLengthLabel = "Import",
                            apertureLabel = "--",
                            filmStockName = "Thư viện",
                            gridUsedName = prefs.gridType.labelVi,
                            questId = null,
                            questTitle = null,
                            dateStamped = false
                        )
                    )
                }
                _lastCapturedFrameId.value = frameId
                onImported(frameId)
            } catch (e: Exception) {
                Log.e(TAG, "Import failed", e)
                _statusBanner.value = "Không thể nhập ảnh: ${e.localizedMessage ?: "Lỗi định dạng"}"
            }
        }
    }

    fun requestLiveAiCoaching(previewBitmap: Bitmap?) {
        if (previewBitmap == null) {
            _liveAiState.value = LiveAiUiState.Error("Khung ngắm chưa sẵn sàng để phân tích AI.")
            return
        }
        viewModelScope.launch {
            _liveAiState.value = LiveAiUiState.Loading
            try {
                if (!ensureFirebaseAppInitialized(getApplication())) {
                    _liveAiState.value = LiveAiUiState.Error(
                        "Bản APK này thiếu cấu hình Firebase (google-services.json). " +
                            "Hãy thêm app/google-services.json hoặc GitHub Secret GOOGLE_SERVICES_JSON_BASE64 rồi build lại."
                    )
                    return@launch
                }
                val downscaled = withContext(Dispatchers.Default) {
                    ImageProcessingUtils.downscaleBitmap(previewBitmap, 640)
                }
                val advice = aiRepo.analyzeLiveViewfinderFrame(
                    bitmap = downscaled,
                    activeGrid = preferences.value.gridType
                )
                if (downscaled !== previewBitmap) downscaled.recycle()

                _liveAiState.value = LiveAiUiState.Success(advice)
                if (preferences.value.contextAwareGridEnabled) {
                    updatePreferences { it.copy(gridType = advice.suggestedGrid) }
                }
                _telemetry.value = _telemetry.value.copy(
                    microTip = advice.microTip,
                    suggestedGrid = advice.suggestedGrid
                )
                if (preferences.value.coachFeedbackStyle == CoachFeedbackStyle.VOICE_TTS) {
                    audioHaptics.speakCoachingTip(advice.microTip)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Live AI coaching timed out", e)
                _liveAiState.value = LiveAiUiState.Error("AI phản hồi quá chậm. Vui lòng thử lại.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Live AI coaching failed", e)
                _liveAiState.value = LiveAiUiState.Error(
                    mapAiErrorMessage(e, "Không thể kết nối Gemini AI.")
                )
            }
        }
    }

    fun resetLiveAiState() {
        _liveAiState.value = LiveAiUiState.Idle
    }

    fun analyzeFrameWithAi(frame: FilmFrameEntity) {
        viewModelScope.launch {
            _critiqueState.value = CritiqueUiState.Loading
            try {
                if (!ensureFirebaseAppInitialized(getApplication())) {
                    _critiqueState.value = CritiqueUiState.Error(
                        "Bản APK này thiếu cấu hình Firebase (google-services.json). " +
                            "Hãy thêm app/google-services.json hoặc GitHub Secret GOOGLE_SERVICES_JSON_BASE64 rồi build lại."
                    )
                    return@launch
                }
                val bitmap = withContext(Dispatchers.IO) {
                    ImageProcessingUtils.loadBitmapForAi(frame.imagePath, maxLongSide = 1024)
                } ?: error("Không tìm thấy tệp ảnh để phân tích.")

                val result = aiRepo.analyzeCapturedPhoto(
                    bitmap = bitmap,
                    questTitle = frame.questTitle,
                    filmStockName = frame.filmStockName,
                    gridUsed = frame.gridUsedName
                )
                bitmap.recycle()

                withContext(Dispatchers.IO) {
                    dao.updateCritique(
                        frameId = frame.id,
                        score = result.overallScore,
                        ruleDetected = result.compositionRuleDetected,
                        lightingNote = result.lightingEvaluation,
                        strengthsPipe = result.strengths.joinToString("||"),
                        improvementsPipe = result.improvements.joinToString("||"),
                        nextShotTip = result.nextShotTip
                    )
                    cloudSyncRepo?.syncFilmFrame(
                        frame.copy(
                            aiScore = result.overallScore,
                            aiRuleDetected = result.compositionRuleDetected,
                            aiLightingNote = result.lightingEvaluation,
                            aiStrengthsPipe = result.strengths.joinToString("||"),
                            aiImprovementsPipe = result.improvements.joinToString("||"),
                            aiNextShotTip = result.nextShotTip
                        )
                    )
                }
                _critiqueState.value = CritiqueUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Smart critique timed out", e)
                _critiqueState.value = CritiqueUiState.Error("Quá thời gian phân tích ảnh. Vui lòng thử lại.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Smart critique failed", e)
                _critiqueState.value = CritiqueUiState.Error(
                    mapAiErrorMessage(e, "Lỗi phân tích bố cục từ Gemini AI.")
                )
            }
        }
    }

    fun resetCritiqueState() {
        _critiqueState.value = CritiqueUiState.Idle
    }

    fun reviewRollWithAi(rollNumber: Int, frames: List<FilmFrameEntity>) {
        if (frames.isEmpty()) return
        viewModelScope.launch {
            _rollReviewState.value = RollReviewUiState.Loading
            try {
                if (!ensureFirebaseAppInitialized(getApplication())) {
                    _rollReviewState.value = RollReviewUiState.Error(
                        "Bản APK này thiếu cấu hình Firebase (google-services.json). " +
                            "Hãy thêm app/google-services.json hoặc GitHub Secret GOOGLE_SERVICES_JSON_BASE64 rồi build lại."
                    )
                    return@launch
                }
                val summaryLines = frames.map { f ->
                    val scoreText = f.aiScore?.let { "$it/100" } ?: "Chưa chấm"
                    "Khung #${f.frameIndex}: ${f.focalLengthLabel}, ${f.filmStockName}, Lưới ${f.gridUsedName}, Điểm $scoreText"
                }
                val review = aiRepo.reviewFilmRoll(rollNumber, frames.size, summaryLines)
                _rollReviewState.value = RollReviewUiState.Success(review)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Roll review timed out", e)
                _rollReviewState.value = RollReviewUiState.Error("Hết thời gian tráng nhận xét cuộn phim.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Roll review failed", e)
                _rollReviewState.value = RollReviewUiState.Error(
                    mapAiErrorMessage(e, "Không thể nhận xét cuộn phim.")
                )
            }
        }
    }

    private fun mapAiErrorMessage(e: Exception, fallback: String): String {
        val raw = e.message.orEmpty()
        return if ("FirebaseApp is not initialized" in raw) {
            "Bản APK này chưa có cấu hình Firebase (google-services.json). " +
                "Hãy thêm app/google-services.json hoặc GitHub Secret GOOGLE_SERVICES_JSON_BASE64 rồi build lại APK."
        } else {
            e.localizedMessage ?: fallback
        }
    }

    fun startNewFilmRoll() {
        val nextRoll = preferences.value.activeRollNumber + 1
        updatePreferences { it.copy(activeRollNumber = nextRoll) }
        viewModelScope.launch {
            cloudSyncRepo?.upsertUserProfile(preferences.value.copy(activeRollNumber = nextRoll))
        }
        _rollReviewState.value = RollReviewUiState.Idle
        _needsManualAdvance.value = false
        _statusBanner.value = "Đã lắp cuộn phim mới (36 kiểu)"
    }

    fun syncCloudNow() {
        val repo = cloudSyncRepo ?: run {
            _cloudSyncMessage.value = "Bản APK này chưa có cấu hình Firebase (google-services.json)."
            return
        }
        if (_isCloudSyncing.value) return
        viewModelScope.launch {
            _isCloudSyncing.value = true
            _cloudSyncMessage.value = null
            val res = repo.syncAllData(preferences.value, allFrames.value)
            _isCloudSyncing.value = false
            _cloudSyncMessage.value = res.fold(
                onSuccess = { count -> "Đã đồng bộ cài đặt và $count bản ghi lên Firebase." },
                onFailure = { err -> "Đồng bộ thất bại: ${err.localizedMessage ?: "Lỗi mạng hoặc quyền truy cập"}" }
            )
        }
    }

    fun deleteFrame(frameId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteFrame(frameId)
            cloudSyncRepo?.deleteFilmCritique(frameId)
        }
    }

    fun exportFrameToGallery(frame: FilmFrameEntity) {
        viewModelScope.launch {
            val success = withContext(Dispatchers.IO) {
                ImageProcessingUtils.exportToGalleryMediaStore(getApplication(), frame.imagePath)
            }
            _statusBanner.value = if (success) {
                "Đã lưu ảnh vào Thư viện (Pictures/50mm)"
            } else {
                "Không thể xuất ảnh vào Thư viện"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioHaptics.release()
    }
}
