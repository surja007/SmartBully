package com.cyberguardian.app.domain.model

data class BullyingEvent(
    val id: Long = 0,
    val content: String,
    val timestamp: Long,
    val offenseScore: Float,
    val type: String,
    val sentiment: Float,
    val severityLevel: SeverityLevel,
    val appPackage: String,
    val toxicityScores: ToxicityScores,
    val llmAnalysis: String? = null
)

data class ToxicityScores(
    val toxic: Float,
    val severeToxic: Float,
    val insult: Float,
    val harassment: Float,
    val threat: Float,
    val hateSpeech: Float
)

enum class SeverityLevel {
    LOW, MEDIUM, HIGH
}
