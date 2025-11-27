package com.cyberguardian.app.ml

import com.cyberguardian.app.data.remote.api.CloudLLMApi
import com.cyberguardian.app.data.remote.dto.CloudAnalysisRequest
import com.cyberguardian.app.domain.model.CloudAnalysisResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudEnhancer @Inject constructor(
    private val api: CloudLLMApi
) {
    suspend fun enhanceAnalysis(text: String): CloudAnalysisResult? = withContext(Dispatchers.IO) {
        try {
            val anonymizedText = anonymizeText(text)
            val request = CloudAnalysisRequest(
                text = anonymizedText,
                context = "chat_message"
            )
            
            val response = api.analyzeText(request)
            
            CloudAnalysisResult(
                label = response.label,
                confidence = response.confidence,
                explanation = response.explanation
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun anonymizeText(text: String): String {
        var anonymized = text
        
        // Remove phone numbers
        anonymized = anonymized.replace(Regex("\\b\\d{3}[-.]?\\d{3}[-.]?\\d{4}\\b"), "[PHONE]")
        
        // Remove emails
        anonymized = anonymized.replace(Regex("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}\\b"), "[EMAIL]")
        
        // Remove URLs
        anonymized = anonymized.replace(Regex("https?://[^\\s]+"), "[URL]")
        
        return anonymized
    }
}
