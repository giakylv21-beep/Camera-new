package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ApertureStop
import com.example.model.AspectRatioPreset
import com.example.model.CoachFeedbackStyle
import com.example.model.CompositionGridType
import com.example.model.ExperienceMode
import com.example.model.FilmStock
import com.example.model.FocalLengthPreset
import com.example.model.GridColorPreset
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fiftymm_prefs")

data class UserCameraPreferences(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val experienceMode: ExperienceMode = ExperienceMode.BEGINNER,
    val gridType: CompositionGridType = CompositionGridType.RULE_OF_THIRDS,
    val gridColor: GridColorPreset = GridColorPreset.BRASS,
    val gridStrokeWidthDp: Float = 1.4f,
    val gridOpacity: Float = 0.78f,
    val aspectRatio: AspectRatioPreset = AspectRatioPreset.RATIO_FULL,
    val coachFeedbackStyle: CoachFeedbackStyle = CoachFeedbackStyle.SHORT_LABELS,
    val contextAwareGridEnabled: Boolean = true,
    val focalLength: FocalLengthPreset = FocalLengthPreset.MM_50,
    val aperture: ApertureStop = ApertureStop.F2_0,
    val filmStock: FilmStock = FilmStock.NATURAL,
    val dateStampEnabled: Boolean = true,
    val shutterSoundEnabled: Boolean = true,
    val autoAdvanceFilm: Boolean = true,
    val leftHandedToolbar: Boolean = false,
    val showQuickGridTool: Boolean = true,
    val showClutterCheckTool: Boolean = true,
    val showInspirationTool: Boolean = true,
    val activeRollNumber: Int = 1,
    val shareDownloadUrl: String = DEFAULT_SHARE_WEB_URL
)

const val DEFAULT_SHARE_WEB_URL =
    "https://ais-pre-wmjlzy4sngklldd7cculgw-95957524378.asia-southeast1.run.app"

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val EXPERIENCE_MODE = stringPreferencesKey("experience_mode")
        val GRID_TYPE = stringPreferencesKey("grid_type")
        val GRID_COLOR = stringPreferencesKey("grid_color")
        val GRID_STROKE = floatPreferencesKey("grid_stroke")
        val GRID_OPACITY = floatPreferencesKey("grid_opacity")
        val ASPECT_RATIO = stringPreferencesKey("aspect_ratio")
        val COACH_STYLE = stringPreferencesKey("coach_style")
        val CONTEXT_GRID = booleanPreferencesKey("context_grid")
        val FOCAL_LENGTH = stringPreferencesKey("focal_length")
        val APERTURE = stringPreferencesKey("aperture")
        val FILM_STOCK = stringPreferencesKey("film_stock")
        val DATE_STAMP = booleanPreferencesKey("date_stamp")
        val SHUTTER_SOUND = booleanPreferencesKey("shutter_sound")
        val AUTO_ADVANCE = booleanPreferencesKey("auto_advance")
        val LEFT_HANDED = booleanPreferencesKey("left_handed")
        val TOOL_GRID = booleanPreferencesKey("tool_grid")
        val TOOL_CLUTTER = booleanPreferencesKey("tool_clutter")
        val TOOL_INSPIRATION = booleanPreferencesKey("tool_inspiration")
        val ACTIVE_ROLL = intPreferencesKey("active_roll")
        val SHARE_URL = stringPreferencesKey("share_url")
    }

    val preferencesFlow: Flow<UserCameraPreferences> = context.dataStore.data.map { prefs ->
        UserCameraPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                ?: AppThemeMode.DARK,
            experienceMode = prefs[Keys.EXPERIENCE_MODE]?.let {
                runCatching { ExperienceMode.valueOf(it) }.getOrNull()
            } ?: ExperienceMode.BEGINNER,
            gridType = prefs[Keys.GRID_TYPE]?.let {
                runCatching { CompositionGridType.valueOf(it) }.getOrNull()
            } ?: CompositionGridType.RULE_OF_THIRDS,
            gridColor = prefs[Keys.GRID_COLOR]?.let {
                runCatching { GridColorPreset.valueOf(it) }.getOrNull()
            } ?: GridColorPreset.BRASS,
            gridStrokeWidthDp = prefs[Keys.GRID_STROKE] ?: 1.4f,
            gridOpacity = prefs[Keys.GRID_OPACITY] ?: 0.78f,
            aspectRatio = prefs[Keys.ASPECT_RATIO]?.let {
                runCatching { AspectRatioPreset.valueOf(it) }.getOrNull()
            } ?: AspectRatioPreset.RATIO_FULL,
            coachFeedbackStyle = prefs[Keys.COACH_STYLE]?.let {
                runCatching { CoachFeedbackStyle.valueOf(it) }.getOrNull()
            } ?: CoachFeedbackStyle.SHORT_LABELS,
            contextAwareGridEnabled = prefs[Keys.CONTEXT_GRID] ?: true,
            focalLength = prefs[Keys.FOCAL_LENGTH]?.let {
                runCatching { FocalLengthPreset.valueOf(it) }.getOrNull()
            } ?: FocalLengthPreset.MM_50,
            aperture = prefs[Keys.APERTURE]?.let {
                runCatching { ApertureStop.valueOf(it) }.getOrNull()
            } ?: ApertureStop.F2_0,
            filmStock = FilmStock.NATURAL,
            dateStampEnabled = prefs[Keys.DATE_STAMP] ?: true,
            shutterSoundEnabled = prefs[Keys.SHUTTER_SOUND] ?: true,
            autoAdvanceFilm = prefs[Keys.AUTO_ADVANCE] ?: true,
            leftHandedToolbar = prefs[Keys.LEFT_HANDED] ?: false,
            showQuickGridTool = prefs[Keys.TOOL_GRID] ?: true,
            showClutterCheckTool = prefs[Keys.TOOL_CLUTTER] ?: true,
            showInspirationTool = prefs[Keys.TOOL_INSPIRATION] ?: true,
            activeRollNumber = prefs[Keys.ACTIVE_ROLL] ?: 1,
            shareDownloadUrl = prefs[Keys.SHARE_URL]?.takeIf { it.isNotBlank() } ?: DEFAULT_SHARE_WEB_URL
        )
    }

    suspend fun update(transform: (UserCameraPreferences) -> UserCameraPreferences) {
        context.dataStore.edit { prefs ->
            val current = UserCameraPreferences(
                themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                    ?: AppThemeMode.DARK,
                experienceMode = prefs[Keys.EXPERIENCE_MODE]?.let {
                    runCatching { ExperienceMode.valueOf(it) }.getOrNull()
                } ?: ExperienceMode.BEGINNER,
                gridType = prefs[Keys.GRID_TYPE]?.let {
                    runCatching { CompositionGridType.valueOf(it) }.getOrNull()
                } ?: CompositionGridType.RULE_OF_THIRDS,
                gridColor = prefs[Keys.GRID_COLOR]?.let {
                    runCatching { GridColorPreset.valueOf(it) }.getOrNull()
                } ?: GridColorPreset.BRASS,
                gridStrokeWidthDp = prefs[Keys.GRID_STROKE] ?: 1.4f,
                gridOpacity = prefs[Keys.GRID_OPACITY] ?: 0.78f,
                aspectRatio = prefs[Keys.ASPECT_RATIO]?.let {
                    runCatching { AspectRatioPreset.valueOf(it) }.getOrNull()
                } ?: AspectRatioPreset.RATIO_FULL,
                coachFeedbackStyle = prefs[Keys.COACH_STYLE]?.let {
                    runCatching { CoachFeedbackStyle.valueOf(it) }.getOrNull()
                } ?: CoachFeedbackStyle.SHORT_LABELS,
                contextAwareGridEnabled = prefs[Keys.CONTEXT_GRID] ?: true,
                focalLength = prefs[Keys.FOCAL_LENGTH]?.let {
                    runCatching { FocalLengthPreset.valueOf(it) }.getOrNull()
                } ?: FocalLengthPreset.MM_50,
                aperture = prefs[Keys.APERTURE]?.let {
                    runCatching { ApertureStop.valueOf(it) }.getOrNull()
                } ?: ApertureStop.F2_0,
                filmStock = FilmStock.NATURAL,
                dateStampEnabled = prefs[Keys.DATE_STAMP] ?: true,
                shutterSoundEnabled = prefs[Keys.SHUTTER_SOUND] ?: true,
                autoAdvanceFilm = prefs[Keys.AUTO_ADVANCE] ?: true,
                leftHandedToolbar = prefs[Keys.LEFT_HANDED] ?: false,
                showQuickGridTool = prefs[Keys.TOOL_GRID] ?: true,
                showClutterCheckTool = prefs[Keys.TOOL_CLUTTER] ?: true,
                showInspirationTool = prefs[Keys.TOOL_INSPIRATION] ?: true,
                activeRollNumber = prefs[Keys.ACTIVE_ROLL] ?: 1,
                shareDownloadUrl = prefs[Keys.SHARE_URL] ?: DEFAULT_SHARE_WEB_URL
            )
            val next = transform(current)
            prefs[Keys.THEME_MODE] = next.themeMode.name
            prefs[Keys.EXPERIENCE_MODE] = next.experienceMode.name
            prefs[Keys.GRID_TYPE] = next.gridType.name
            prefs[Keys.GRID_COLOR] = next.gridColor.name
            prefs[Keys.GRID_STROKE] = next.gridStrokeWidthDp
            prefs[Keys.GRID_OPACITY] = next.gridOpacity
            prefs[Keys.ASPECT_RATIO] = next.aspectRatio.name
            prefs[Keys.COACH_STYLE] = next.coachFeedbackStyle.name
            prefs[Keys.CONTEXT_GRID] = next.contextAwareGridEnabled
            prefs[Keys.FOCAL_LENGTH] = next.focalLength.name
            prefs[Keys.APERTURE] = next.aperture.name
            prefs[Keys.FILM_STOCK] = next.filmStock.name
            prefs[Keys.DATE_STAMP] = next.dateStampEnabled
            prefs[Keys.SHUTTER_SOUND] = next.shutterSoundEnabled
            prefs[Keys.AUTO_ADVANCE] = next.autoAdvanceFilm
            prefs[Keys.LEFT_HANDED] = next.leftHandedToolbar
            prefs[Keys.TOOL_GRID] = next.showQuickGridTool
            prefs[Keys.TOOL_CLUTTER] = next.showClutterCheckTool
            prefs[Keys.TOOL_INSPIRATION] = next.showInspirationTool
            prefs[Keys.ACTIVE_ROLL] = next.activeRollNumber
            prefs[Keys.SHARE_URL] = next.shareDownloadUrl
        }
    }
}
