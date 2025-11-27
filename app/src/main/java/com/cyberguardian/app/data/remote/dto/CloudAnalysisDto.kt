package com.cyberguardian.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CloudAnalysisRequest(
    @SerializedName("text")
    val text: String,
    @SerializedName("context")
    val context: String = "chat_message"
)

data class CloudAnalysisResponse(
    @SerializedName("label")
    val label: String,
    @SerializedName("confidence")
    val confidence: Float,
    @SerializedName("explanation")
    val explanation: String
)
