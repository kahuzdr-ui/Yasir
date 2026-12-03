package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prompt_history")
data class PromptHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val fullPrompt: String,
    val googleFlowPrompt: String,
    val analysisSummary: String,
    val videoDurationSeconds: Int,
    val videoResolution: String,
    val videoSizeMb: Float,
    val hasFaceReference: Boolean,
    val faceReferenceNote: String,
    val isSamplePreview: Boolean,
    val createdAtMillis: Long = System.currentTimeMillis()
)
