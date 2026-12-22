package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "film_frames")
data class FilmFrameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rollNumber: Int,
    val frameIndex: Int,
    val imagePath: String,
    val createdAtMillis: Long,
    val focalLengthLabel: String,
    val apertureLabel: String,
    val filmStockName: String,
    val gridUsedName: String,
    val questId: String? = null,
    val questTitle: String? = null,
    val dateStamped: Boolean = true,
    val aiScore: Int? = null,
    val aiRuleDetected: String? = null,
    val aiLightingNote: String? = null,
    val aiStrengthsPipe: String? = null,
    val aiImprovementsPipe: String? = null,
    val aiNextShotTip: String? = null
)

@Entity(tableName = "quest_progress")
data class QuestProgressEntity(
    @PrimaryKey val questId: String,
    val completedAtMillis: Long,
    val bestScore: Int
)
