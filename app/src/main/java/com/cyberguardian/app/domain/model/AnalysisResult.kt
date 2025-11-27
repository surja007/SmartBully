package com.cyberguardian.app.domain.model

data class AnalysisResult(
    val offenseScore: Float,
    val sentiment: Float,
    val toxicityScores: ToxicityScores,
    val severityLevel: SeverityLevel,
    val type: String,
    val needsCloudEnhancement: Boolean
)
