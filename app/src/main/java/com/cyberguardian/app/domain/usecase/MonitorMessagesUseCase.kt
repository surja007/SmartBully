package com.cyberguardian.app.domain.usecase

import com.cyberguardian.app.accessibility.MessageData
import com.cyberguardian.app.domain.model.BullyingEvent
import com.cyberguardian.app.domain.repository.BullyingEventRepository
import com.cyberguardian.app.domain.repository.PreferencesRepository
import com.cyberguardian.app.ml.CloudEnhancer
import com.cyberguardian.app.ml.MLAnalyzer
import com.cyberguardian.app.notification.AlertManager
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class MonitorMessagesUseCase @Inject constructor(
    private val mlAnalyzer: MLAnalyzer,
    private val cloudEnhancer: CloudEnhancer,
    private val repository: BullyingEventRepository,
    private val preferencesRepository: PreferencesRepository,
    private val alertManager: AlertManager
) {
    suspend operator fun invoke(messageData: MessageData) {
        val sensitivityLevel = preferencesRepository.sensitivityLevel.first()
        val cloudEnabled = preferencesRepository.isCloudEnhancementEnabled.first()
        
        val analysisResult = mlAnalyzer.analyze(messageData.text, sensitivityLevel)
        
        if (analysisResult.offenseScore < 0.3f) return
        
        var llmAnalysis: String? = null
        if (cloudEnabled && analysisResult.needsCloudEnhancement) {
            cloudEnhancer.enhanceAnalysis(messageData.text)?.let { cloudResult ->
                llmAnalysis = "${cloudResult.label} (${cloudResult.confidence}): ${cloudResult.explanation}"
            }
        }
        
        val event = BullyingEvent(
            content = messageData.text,
            timestamp = messageData.timestamp,
            offenseScore = analysisResult.offenseScore,
            type = analysisResult.type,
            sentiment = analysisResult.sentiment,
            severityLevel = analysisResult.severityLevel,
            appPackage = messageData.packageName,
            toxicityScores = analysisResult.toxicityScores,
            llmAnalysis = llmAnalysis
        )
        
        repository.insertEvent(event)
        alertManager.showAlert(event)
    }
}
