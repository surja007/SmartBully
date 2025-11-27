package com.cyberguardian.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bullying_events")
data class BullyingEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val timestamp: Long,
    val offenseScore: Float,
    val type: String,
    val sentiment: Float,
    val severityLevel: String,
    val appPackage: String,
    val toxic: Float,
    val severeToxic: Float,
    val insult: Float,
    val harassment: Float,
    val threat: Float,
    val hateSpeech: Float,
    val llmAnalysis: String? = null
)
