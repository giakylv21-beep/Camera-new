package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.model.CompositionGridType
import com.example.model.FilmRollReviewResult
import com.example.model.SmartCritiqueResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CompositionAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class LiveAiCoachAdvice(
    val microTip: String,
    val suggestedGrid: CompositionGridType,
    val lightingStatus: String
)

class CompositionAiRepository {

    private val critiqueSchema = Schema.obj(
        properties = mapOf(
            "overallScore" to Schema.integer(description = "Overall photography score from 0 to 100"),
            "compositionScore" to Schema.integer(description = "Composition & framing score from 0 to 100"),
            "lightingScore" to Schema.integer(description = "Exposure & lighting quality score from 0 to 100"),
            "backgroundScore" to Schema.integer(description = "Subject separation & clean background score from 0 to 100"),
            "verdictVi" to Schema.string(description = "1 concise overall verdict sentence in Vietnamese"),
            "compositionRuleDetected" to Schema.string(description = "Main composition rule detected in Vietnamese"),
            "lightingEvaluation" to Schema.string(description = "Short lighting & contrast assessment in Vietnamese"),
            "colorToneEvaluation" to Schema.string(description = "Short RAW color & white balance assessment in Vietnamese"),
            "strengths" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 concise strengths in Vietnamese"
            ),
            "improvements" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 concrete camera angle, framing, or clutter improvements in Vietnamese"
            ),
            "nextShotTip" to Schema.string(description = "One actionable 1-sentence pro tip in Vietnamese")
        )
    )

    private val liveCoachSchema = Schema.obj(
        properties = mapOf(
            "microTip" to Schema.string(description = "3 to 6 word actionable composition tip in Vietnamese"),
            "suggestedGrid" to Schema.enumeration(
                values = CompositionGridType.entries.map { it.name },
                description = "Best matching composition grid enum name"
            ),
            "lightingStatus" to Schema.string(description = "Brief 3 to 5 word lighting note in Vietnamese")
        )
    )

    private val rollReviewSchema = Schema.obj(
        properties = mapOf(
            "averageScore" to Schema.integer(description = "Estimated average roll score 0-100"),
            "rollTitle" to Schema.string(description = "Poetic short Vietnamese title for this film roll"),
            "summaryVi" to Schema.string(description = "2-3 sentence holistic critique of the film roll in Vietnamese"),
            "strongestSkillVi" to Schema.string(description = "Strongest composition skill observed"),
            "nextFocusVi" to Schema.string(description = "Recommended next practice goal")
        )
    )

    private val systemPrompt = content {
        text(
            "Bạn là giảng viên nhiếp ảnh chuyên nghiệp của ứng dụng 50mm. " +
                "Hãy nhận xét bố cục, ánh sáng, hậu cảnh và góc máy bằng tiếng Việt súc tích, thân thiện, " +
                "giúp người mới hiểu ngay lý do và cách bước/xoay máy để ảnh đẹp hơn."
        )
    }

    private fun buildJsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int = 4096
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = systemPrompt,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val primaryCritiqueModel by lazy {
        buildJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, critiqueSchema)
    }

    private val fallbackCritiqueModel by lazy {
        buildJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, critiqueSchema)
    }

    private val fastLiveCoachModel by lazy {
        buildJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, liveCoachSchema, maxTokens = 1024)
    }

    private val primaryRollReviewModel by lazy {
        buildJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, rollReviewSchema)
    }

    private val fallbackRollReviewModel by lazy {
        buildJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, rollReviewSchema)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun analyzeCapturedPhoto(
        bitmap: Bitmap,
        questTitle: String?,
        filmStockName: String,
        gridUsed: String
    ): SmartCritiqueResult {
        val promptText = buildString {
            append("Hãy phân tích và đánh giá toàn diện bức ảnh này (chế độ chụp: $filmStockName, lưới ngắm: $gridUsed). ")
            if (!questTitle.isNullOrBlank()) {
                append("Ghi chú bối cảnh: \"$questTitle\". ")
            }
            append(
                "Chấm điểm tổng (0-100) cùng 3 điểm thành phần: Bố cục (compositionScore), Ánh sáng (lightingScore), " +
                    "Hậu cảnh/Tách chủ thể (backgroundScore). Viết 1 câu nhận xét tổng quan (verdictVi), quy tắc bố cục nhận diện, " +
                    "đánh giá ánh sáng/tương phản, màu sắc tự nhiên/cân bằng trắng (colorToneEvaluation), 2-3 điểm mạnh, " +
                    "2-3 gợi ý cụ thể (bước máy, đổi góc, dọn hậu cảnh), và 1 mẹo ngắn cho khung tiếp theo."
            )
        }

        val input = content {
            image(bitmap)
            text(promptText)
        }

        val jsonString = runWithFallback(primaryCritiqueModel, fallbackCritiqueModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(input).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI không trả về dữ liệu phân tích.")
        }

        val json = JSONObject(jsonString)
        val strengthsArr = json.optJSONArray("strengths")
        val improvementsArr = json.optJSONArray("improvements")
        val strengths = buildList {
            if (strengthsArr != null) {
                for (i in 0 until strengthsArr.length()) {
                    add(strengthsArr.getString(i))
                }
            }
        }
        val improvements = buildList {
            if (improvementsArr != null) {
                for (i in 0 until improvementsArr.length()) {
                    add(improvementsArr.getString(i))
                }
            }
        }

        return SmartCritiqueResult(
            overallScore = json.optInt("overallScore", 78).coerceIn(0, 100),
            compositionRuleDetected = json.optString("compositionRuleDetected", gridUsed),
            lightingEvaluation = json.optString("lightingEvaluation", "Ánh sáng ổn định"),
            strengths = strengths,
            improvements = improvements,
            nextShotTip = json.optString("nextShotTip", "Thử hạ nhẹ góc máy để tăng chiều sâu."),
            compositionScore = if (json.has("compositionScore")) json.optInt("compositionScore").coerceIn(0, 100) else null,
            lightingScore = if (json.has("lightingScore")) json.optInt("lightingScore").coerceIn(0, 100) else null,
            backgroundScore = if (json.has("backgroundScore")) json.optInt("backgroundScore").coerceIn(0, 100) else null,
            colorToneEvaluation = json.optString("colorToneEvaluation").takeIf { it.isNotBlank() },
            verdictVi = json.optString("verdictVi").takeIf { it.isNotBlank() }
        )
    }

    suspend fun analyzeLiveViewfinderFrame(
        bitmap: Bitmap,
        activeGrid: CompositionGridType
    ): LiveAiCoachAdvice {
        val input = content {
            image(bitmap)
            text(
                "Đây là khung ngắm trực tiếp (lưới hiện tại: ${activeGrid.labelVi}). " +
                    "Hãy đề xuất lưới bố cục phù hợp nhất với cấu trúc cảnh này và đưa ra 1 gợi ý siêu ngắn 3-6 từ " +
                    "(ví dụ: 'Hạ thấp góc lấy đường dẫn', 'Đặt mắt vào điểm mạnh 1/3') cùng nhận xét ánh sáng 3-5 từ."
            )
        }

        val jsonString = withTimeout(PRIMARY_TIMEOUT_MS) {
            val buffer = StringBuilder()
            fastLiveCoachModel.generateContentStream(input).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI không phản hồi khung ngắm.")
        }

        val json = JSONObject(jsonString)
        val gridName = json.optString("suggestedGrid", activeGrid.name)
        val parsedGrid = runCatching { CompositionGridType.valueOf(gridName) }.getOrDefault(activeGrid)

        return LiveAiCoachAdvice(
            microTip = json.optString("microTip", "Đặt chủ thể vào điểm mạnh 1/3"),
            suggestedGrid = parsedGrid,
            lightingStatus = json.optString("lightingStatus", "Ánh sáng cân bằng")
        )
    }

    suspend fun reviewFilmRoll(
        rollNumber: Int,
        frameCount: Int,
        scoredSummaryLines: List<String>
    ): FilmRollReviewResult {
        val prompt = buildString {
            append("Người dùng vừa tráng xong cuộn phim số #$rollNumber gồm $frameCount khung hình trên ứng dụng 50mm.\n")
            if (scoredSummaryLines.isNotEmpty()) {
                append("Thông tin các ảnh trong cuộn:\n")
                scoredSummaryLines.take(24).forEach { append("- $it\n") }
            }
            append("Hãy tổng kết phong độ chụp bố cục của cả cuộn phim bằng tiếng Việt.")
        }

        val jsonString = runWithFallback(primaryRollReviewModel, fallbackRollReviewModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Không thể tạo tổng kết cuộn phim.")
        }

        val json = JSONObject(jsonString)
        return FilmRollReviewResult(
            averageScore = json.optInt("averageScore", 80).coerceIn(0, 100),
            rollTitle = json.optString("rollTitle", "Cuộn phim #$rollNumber"),
            summaryVi = json.optString("summaryVi", "Cuộn phim thể hiện sự tiến bộ rõ rệt về bố cục."),
            strongestSkillVi = json.optString("strongestSkillVi", "Giữ đường chân trời cân bằng"),
            nextFocusVi = json.optString("nextFocusVi", "Thử nghiệm thêm đường dẫn và khung trong khung")
        )
    }
}
