package com.cyberguardian.app.data.remote.api

import com.cyberguardian.app.data.remote.dto.CloudAnalysisRequest
import com.cyberguardian.app.data.remote.dto.CloudAnalysisResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface CloudLLMApi {
    @POST("analyze")
    suspend fun analyzeText(@Body request: CloudAnalysisRequest): CloudAnalysisResponse
}
