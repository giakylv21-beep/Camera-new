package com.example.data.firebase

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.local.FilmFrameEntity
import com.example.data.local.UserCameraPreferences
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String? = null,
    val email: String? = null,
    val activeRollNumber: Long = 1L,
    val themeMode: String = "DARK",
    val aspectRatio: String = "RATIO_FULL",
    val gridType: String = "RULE_OF_THIRDS",
    val dateStampEnabled: Boolean = true,
    val shutterSoundEnabled: Boolean = true,
    val autoAdvanceFilm: Boolean = true,
    val leftHandedToolbar: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudFilmCritique(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localFrameId: Long = 0L,
    val rollNumber: Long = 1L,
    val frameIndex: Long = 1L,
    val focalLengthLabel: String = "1x",
    val apertureLabel: String = "f/2.0",
    val filmStockName: String = "RAW",
    val gridUsedName: String = "Quy tắc 1/3",
    val dateStamped: Boolean = true,
    val aiScore: Long? = null,
    val aiRuleDetected: String? = null,
    val aiLightingNote: String? = null,
    val aiStrengths: List<String>? = null,
    val aiImprovements: List<String>? = null,
    val aiNextShotTip: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class FirestoreSyncRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Vui lòng đăng nhập Google trước khi đồng bộ Firestore.")
        }
        return uid
    }

    fun observeFilmCritiques(): Flow<List<CloudFilmCritique>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/film_critiques"
        emitAll(
            db.collection("users")
                .document(uid)
                .collection("film_critiques")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudFilmCritique::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertUserProfile(prefs: UserCameraPreferences): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val safeRoll = prefs.activeRollNumber.coerceIn(1, 10000).toLong()
            val safeName = user?.displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(120)
            val safeEmail = user?.email?.trim()?.takeIf { it.isNotEmpty() }?.take(254)

            val mutableFields = mutableMapOf<String, Any?>(
                "displayName" to safeName,
                "email" to safeEmail,
                "activeRollNumber" to safeRoll,
                "themeMode" to prefs.themeMode.name,
                "aspectRatio" to prefs.aspectRatio.name,
                "gridType" to prefs.gridType.name,
                "dateStampEnabled" to prefs.dateStampEnabled,
                "shutterSoundEnabled" to prefs.shutterSoundEnabled,
                "autoAdvanceFilm" to prefs.autoAdvanceFilm,
                "leftHandedToolbar" to prefs.leftHandedToolbar,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }.mapValues { it.value as Any }

            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(mutableFields).await()
            } else {
                val createPayload = mutableFields.toMutableMap().apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncFilmFrame(frame: FilmFrameEntity): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/film_critiques/frame_${frame.id}"
        return try {
            val uid = requireUserId()
            require(frame.id >= 1L) { "Frame ID phải >= 1 để đồng bộ Firestore." }
            val docRef = db.collection("users")
                .document(uid)
                .collection("film_critiques")
                .document("frame_${frame.id}")
            docPath = docRef.path

            val strengths = frame.aiStrengthsPipe
                ?.split("||")
                ?.map { it.trim().take(400) }
                ?.filter { it.isNotEmpty() }
                ?.take(10)
                ?.takeIf { it.isNotEmpty() }

            val improvements = frame.aiImprovementsPipe
                ?.split("||")
                ?.map { it.trim().take(400) }
                ?.filter { it.isNotEmpty() }
                ?.take(10)
                ?.takeIf { it.isNotEmpty() }

            val mutableFields = mutableMapOf<String, Any?>(
                "rollNumber" to frame.rollNumber.coerceIn(1, 10000).toLong(),
                "frameIndex" to frame.frameIndex.coerceIn(1, 36).toLong(),
                "focalLengthLabel" to frame.focalLengthLabel.trim().ifEmpty { "1x" }.take(40),
                "apertureLabel" to frame.apertureLabel.trim().ifEmpty { "f/2.0" }.take(40),
                "filmStockName" to frame.filmStockName.trim().ifEmpty { "RAW" }.take(80),
                "gridUsedName" to frame.gridUsedName.trim().ifEmpty { "Quy tắc 1/3" }.take(80),
                "dateStamped" to frame.dateStamped,
                "aiScore" to frame.aiScore?.coerceIn(0, 100)?.toLong(),
                "aiRuleDetected" to frame.aiRuleDetected?.trim()?.takeIf { it.isNotEmpty() }?.take(160),
                "aiLightingNote" to frame.aiLightingNote?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
                "aiStrengths" to strengths,
                "aiImprovements" to improvements,
                "aiNextShotTip" to frame.aiNextShotTip?.trim()?.takeIf { it.isNotEmpty() }?.take(600),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }.mapValues { it.value as Any }

            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(mutableFields).await()
            } else {
                val createPayload = mutableFields.toMutableMap().apply {
                    put("userId", uid)
                    put("localFrameId", frame.id)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFilmCritique(localFrameId: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/film_critiques/frame_$localFrameId"
        return try {
            val uid = requireUserId()
            require(localFrameId >= 1L) { "Frame ID phải >= 1 để xóa trên Firestore." }
            val docRef = db.collection("users")
                .document(uid)
                .collection("film_critiques")
                .document("frame_$localFrameId")
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncAllData(
        prefs: UserCameraPreferences,
        frames: List<FilmFrameEntity>
    ): Result<Int> {
        val profileResult = upsertUserProfile(prefs)
        if (profileResult.isFailure) {
            return Result.failure(profileResult.exceptionOrNull() ?: IllegalStateException("Sync profile failed"))
        }
        var syncedCount = 0
        for (frame in frames) {
            val res = syncFilmFrame(frame)
            if (res.isFailure) {
                return Result.failure(res.exceptionOrNull() ?: IllegalStateException("Sync frame failed"))
            }
            syncedCount++
        }
        return Result.success(syncedCount)
    }
}
