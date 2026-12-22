package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FilmRollDao {
    @Query("SELECT * FROM film_frames ORDER BY createdAtMillis DESC")
    fun observeAllFrames(): Flow<List<FilmFrameEntity>>

    @Query("SELECT * FROM film_frames WHERE rollNumber = :rollNumber ORDER BY frameIndex ASC")
    fun observeFramesInRoll(rollNumber: Int): Flow<List<FilmFrameEntity>>

    @Query("SELECT * FROM film_frames WHERE id = :id LIMIT 1")
    fun observeFrameById(id: Long): Flow<FilmFrameEntity?>

    @Query("SELECT COUNT(*) FROM film_frames WHERE rollNumber = :rollNumber")
    suspend fun countFramesInRoll(rollNumber: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFrame(frame: FilmFrameEntity): Long

    @Query(
        """
        UPDATE film_frames 
        SET aiScore = :score,
            aiRuleDetected = :ruleDetected,
            aiLightingNote = :lightingNote,
            aiStrengthsPipe = :strengthsPipe,
            aiImprovementsPipe = :improvementsPipe,
            aiNextShotTip = :nextShotTip
        WHERE id = :frameId
        """
    )
    suspend fun updateCritique(
        frameId: Long,
        score: Int,
        ruleDetected: String,
        lightingNote: String,
        strengthsPipe: String,
        improvementsPipe: String,
        nextShotTip: String
    )

    @Query("DELETE FROM film_frames WHERE id = :frameId")
    suspend fun deleteFrame(frameId: Long)

    @Query("SELECT * FROM quest_progress")
    fun observeQuestProgress(): Flow<List<QuestProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markQuestCompleted(progress: QuestProgressEntity)
}
