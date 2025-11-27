package com.cyberguardian.app.data.repository

import com.cyberguardian.app.data.local.dao.BullyingEventDao
import com.cyberguardian.app.data.local.entity.BullyingEventEntity
import com.cyberguardian.app.domain.model.BullyingEvent
import com.cyberguardian.app.domain.model.SeverityLevel
import com.cyberguardian.app.domain.model.ToxicityScores
import com.cyberguardian.app.domain.repository.BullyingEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BullyingEventRepositoryImpl @Inject constructor(
    private val dao: BullyingEventDao
) : BullyingEventRepository {

    override suspend fun insertEvent(event: BullyingEvent): Long {
        return dao.insert(event.toEntity())
    }

    override fun getAllEvents(): Flow<List<BullyingEvent>> {
        return dao.getAllEvents().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getEventsBySeverity(severity: String): Flow<List<BullyingEvent>> {
        return dao.getEventsBySeverity(severity).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun deleteEvent(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun deleteAllEvents() {
        dao.deleteAll()
    }

    override fun getEventsInRange(startTime: Long, endTime: Long): Flow<List<BullyingEvent>> {
        return dao.getEventsInRange(startTime, endTime).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    private fun BullyingEvent.toEntity() = BullyingEventEntity(
        id = id,
        content = content,
        timestamp = timestamp,
        offenseScore = offenseScore,
        type = type,
        sentiment = sentiment,
        severityLevel = severityLevel.name,
        appPackage = appPackage,
        toxic = toxicityScores.toxic,
        severeToxic = toxicityScores.severeToxic,
        insult = toxicityScores.insult,
        harassment = toxicityScores.harassment,
        threat = toxicityScores.threat,
        hateSpeech = toxicityScores.hateSpeech,
        llmAnalysis = llmAnalysis
    )

    private fun BullyingEventEntity.toDomain() = BullyingEvent(
        id = id,
        content = content,
        timestamp = timestamp,
        offenseScore = offenseScore,
        type = type,
        sentiment = sentiment,
        severityLevel = SeverityLevel.valueOf(severityLevel),
        appPackage = appPackage,
        toxicityScores = ToxicityScores(
            toxic = toxic,
            severeToxic = severeToxic,
            insult = insult,
            harassment = harassment,
            threat = threat,
            hateSpeech = hateSpeech
        ),
        llmAnalysis = llmAnalysis
    )
}
