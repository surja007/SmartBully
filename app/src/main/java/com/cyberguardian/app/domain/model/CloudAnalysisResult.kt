package com.cyberguardian.app.domain.model

data class CloudAnalysisResult(
    val label: String,
    val confidence: Float,
    val explanation: String
)
