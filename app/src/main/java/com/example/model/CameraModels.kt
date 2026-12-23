package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class ExperienceMode(val labelVi: String, val subtitleVi: String) {
    BEGINNER("Cơ bản", "Lưới 1/3 tối giản & gợi ý đời thường"),
    PRO("Chuyên sâu", "Histogram, cân bằng điện tử & tỷ lệ vàng"),
    QUEST_FOCUS("Luyện tập", "Toàn màn hình tập trung vào nhiệm vụ")
}

enum class CompositionGridType(val labelVi: String, val shortCode: String) {
    RULE_OF_THIRDS("Quy tắc 1/3", "1/3"),
    GOLDEN_RATIO("Tỷ lệ vàng", "PHI"),
    GOLDEN_TRIANGLES("Tam giác vàng", "TRI"),
    LEADING_LINES("Đường dẫn", "LINE"),
    DIAGONAL_DYNAMIC("Đường chéo động", "DIAG"),
    SYMMETRY("Đối xứng", "SYM"),
    FRAME_IN_FRAME("Khung lồng", "FRM"),
    CENTER_PORTRAIT("Chân dung tâm", "PORT")
}

enum class AspectRatioPreset(val label: String) {
    RATIO_FULL("Full"),
    RATIO_3_4("3:4"),
    RATIO_16_9("16:9"),
    RATIO_1_1("1:1")
}

enum class FlashModeOption(val labelVi: String) {
    OFF("Tắt đèn"),
    AUTO("Tự động"),
    ON("Bật đèn")
}

enum class WhiteBalancePreset(
    val shortCode: String,
    val labelVi: String,
    val tintColor: Color,
    val rGain: Float,
    val gGain: Float,
    val bGain: Float
) {
    AUTO("WB", "Tự động", Color.Transparent, 1.0f, 1.0f, 1.0f),
    WARM("☀", "Nắng ấm", Color(0xFFFFB25A).copy(alpha = 0.09f), 1.08f, 1.01f, 0.90f),
    COOL("☁", "Mây lạnh", Color(0xFF66B2FF).copy(alpha = 0.09f), 0.91f, 0.99f, 1.10f),
    TUNGSTEN("T", "Đèn vàng", Color(0xFF8AA4FF).copy(alpha = 0.08f), 0.94f, 0.98f, 1.08f)
}

enum class GridColorPreset(val labelVi: String, val color: Color) {
    IVORY("Trắng ngà", Color(0xFFF5EFE6)),
    BRASS("Vàng đồng", Color(0xFFE5A93C)),
    MINT("Xanh quang học", Color(0xFF2ECC71)),
    CRIMSON("Đỏ Rangefinder", Color(0xFFD93829))
}

enum class CoachFeedbackStyle(val labelVi: String) {
    SHORT_LABELS("Nhãn chữ ngắn"),
    VISUAL_ICONS("Biểu tượng AR"),
    HAPTIC_ONLY("Chỉ rung phản hồi"),
    VOICE_TTS("Đọc giọng nói")
}

enum class FocalLengthPreset(val labelVi: String, val zoomRatioFactor: Float) {
    MM_28("28mm", 1.0f),
    MM_35("35mm", 1.22f),
    MM_50("50mm", 1.55f)
}

enum class ApertureStop(val label: String) {
    F1_4("f/1.4"),
    F2_0("f/2.0"),
    F2_8("f/2.8"),
    F5_6("f/5.6"),
    F8_0("f/8.0")
}

enum class FilmStock(
    val labelVi: String,
    val badge: String,
    val colorMatrix: FloatArray
) {
    PORTRA_400(
        labelVi = "Kodak Portra",
        badge = "PORTRA",
        colorMatrix = floatArrayOf(
            1.08f, 0.04f, -0.02f, 0f, 8f,
            0.02f, 1.03f, 0.01f, 0f, 5f,
            -0.02f, 0.02f, 0.94f, 0f, 6f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    SUPERIA_400(
        labelVi = "Fuji Superia",
        badge = "SUPERIA",
        colorMatrix = floatArrayOf(
            0.96f, 0.02f, 0.04f, 0f, 4f,
            0.02f, 1.08f, 0.03f, 0f, 6f,
            0.01f, 0.04f, 1.04f, 0f, 8f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    ILFORD_HP5(
        labelVi = "Ilford Đen Trắng",
        badge = "HP5 B&W",
        colorMatrix = floatArrayOf(
            0.34f, 0.58f, 0.14f, 0f, -6f,
            0.34f, 0.58f, 0.14f, 0f, -6f,
            0.34f, 0.58f, 0.14f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    GOLD_200(
        labelVi = "Kodak Gold",
        badge = "GOLD",
        colorMatrix = floatArrayOf(
            1.14f, 0.06f, -0.04f, 0f, 10f,
            0.04f, 1.05f, -0.02f, 0f, 6f,
            -0.05f, 0.01f, 0.88f, 0f, 2f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    CINESTILL_800T(
        labelVi = "CineStill 800T",
        badge = "800T",
        colorMatrix = floatArrayOf(
            0.95f, 0.0f, 0.06f, 0f, 2f,
            0.01f, 1.01f, 0.05f, 0f, 4f,
            0.06f, 0.08f, 1.15f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    NATURAL(
        labelVi = "Màu tự nhiên",
        badge = "RAW",
        colorMatrix = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )
}

enum class ScenePreset(
    val labelVi: String,
    val gridType: CompositionGridType,
    val focalLength: FocalLengthPreset,
    val filmStock: FilmStock,
    val hintVi: String
) {
    PORTRAIT(
        labelVi = "Chân dung",
        gridType = CompositionGridType.RULE_OF_THIRDS,
        focalLength = FocalLengthPreset.MM_50,
        filmStock = FilmStock.PORTRA_400,
        hintVi = "Đặt mắt vào điểm mạnh 1/3 phía trên"
    ),
    STREET(
        labelVi = "Đường phố",
        gridType = CompositionGridType.LEADING_LINES,
        focalLength = FocalLengthPreset.MM_35,
        filmStock = FilmStock.SUPERIA_400,
        hintVi = "Hạ thấp góc máy để lấy đường dẫn"
    ),
    FOOD(
        labelVi = "Món ăn",
        gridType = CompositionGridType.GOLDEN_RATIO,
        focalLength = FocalLengthPreset.MM_50,
        filmStock = FilmStock.GOLD_200,
        hintVi = "Canh ánh sáng xiên bên hông đĩa thức ăn"
    ),
    LANDSCAPE(
        labelVi = "Phong cảnh",
        gridType = CompositionGridType.SYMMETRY,
        focalLength = FocalLengthPreset.MM_28,
        filmStock = FilmStock.NATURAL,
        hintVi = "Giữ đường chân trời thẳng theo vạch cân bằng"
    )
}

enum class HighlightStatus(val labelVi: String) {
    BALANCED("Ánh sáng hài hòa"),
    OVEREXPOSED("Cảnh báo cháy sáng"),
    BACKLIT("Ngược sáng — nên đo sáng lại"),
    GOLDEN_CONTRAST("Ánh sáng xiên có chiều sâu")
}

enum class ClutterEdge(val labelVi: String) {
    NONE("Mép khung sạch"),
    LEFT("Vật thể thừa ở mép trái"),
    RIGHT("Vật thể thừa ở mép phải"),
    TOP("Nhiễu hậu cảnh phía trên")
}

enum class CoachArrow(val labelVi: String) {
    NONE("Khớp bố cục"),
    MOVE_LEFT("Xoay máy sang trái"),
    MOVE_RIGHT("Xoay máy sang phải"),
    TILT_UP("Nâng nhẹ góc máy"),
    TILT_DOWN("Hạ thấp góc máy"),
    LEVEL_CW("Xoay nhẹ theo chiều kim đồng hồ"),
    LEVEL_CCW("Xoay nhẹ ngược chiều kim đồng hồ")
}

data class LiveCompositionTelemetry(
    val histogram: List<Float> = List(24) { 0.2f },
    val rollDegrees: Float = 0f,
    val pitchDegrees: Float = 0f,
    val isLevelLocked: Boolean = true,
    val highlightStatus: HighlightStatus = HighlightStatus.BALANCED,
    val clutterEdge: ClutterEdge = ClutterEdge.NONE,
    val suggestedGrid: CompositionGridType = CompositionGridType.RULE_OF_THIRDS,
    val subjectNormX: Float = 0.5f,
    val subjectNormY: Float = 0.5f,
    val isCompositionLocked: Boolean = false,
    val microTip: String = "Đưa chủ thể vào điểm mạnh 1/3",
    val arrow: CoachArrow = CoachArrow.NONE,
    val sceneTag: String = "Cảnh thực tế"
)

data class PhotoQuest(
    val id: String,
    val titleVi: String,
    val locationContextVi: String,
    val tip30SecVi: String,
    val targetGrid: CompositionGridType,
    val recommendedPreset: ScenePreset,
    val difficultyVi: String,
    val xpPoints: Int,
    val targetAspectRatio: AspectRatioPreset? = null
)

enum class InspirationCategory(val labelVi: String) {
    ALL("Tất cả"),
    PORTRAIT("Chân dung"),
    STREET("Đường phố"),
    ARCHITECTURE("Kiến trúc"),
    LANDSCAPE("Phong cảnh"),
    STILL_LIFE("Tĩnh vật")
}

enum class CompositionSketchStyle {
    SYMMETRY_REFLECTION,
    GOLDEN_TRIANGLE_STAIRS,
    DIAGONAL_SHADOWS,
    CENTER_PORTRAIT_WINDOW,
    MINIMAL_HORIZON,
    ULTRAWIDE_ARCHITECTURE,
    FLATLAY_COFFEE,
    NIGHT_STREET_LINES,
    LAYERED_MOUNTAINS,
    SILHOUETTE_ARCH
}

data class InspirationSample(
    val id: String,
    val titleVi: String,
    val photographerVi: String,
    val ruleLabelVi: String,
    val gridType: CompositionGridType,
    val preset: ScenePreset,
    @DrawableRes val drawableRes: Int? = null,
    val lensInfo: String,
    val breakdownPointsVi: List<String>,
    val focalPointX: Float,
    val focalPointY: Float,
    val category: InspirationCategory = InspirationCategory.STREET,
    val recommendedZoom: Float = 1.0f,
    val targetAspectRatio: AspectRatioPreset = AspectRatioPreset.RATIO_3_4,
    val sketchStyle: CompositionSketchStyle? = null
)

data class SmartCritiqueResult(
    val overallScore: Int,
    val compositionRuleDetected: String,
    val lightingEvaluation: String,
    val strengths: List<String>,
    val improvements: List<String>,
    val nextShotTip: String,
    val compositionScore: Int? = null,
    val lightingScore: Int? = null,
    val backgroundScore: Int? = null,
    val colorToneEvaluation: String? = null,
    val verdictVi: String? = null
)

data class FilmRollReviewResult(
    val averageScore: Int,
    val rollTitle: String,
    val summaryVi: String,
    val strongestSkillVi: String,
    val nextFocusVi: String
)
