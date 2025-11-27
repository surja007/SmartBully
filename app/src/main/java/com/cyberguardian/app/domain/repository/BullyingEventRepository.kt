package com.cyberguardian.app.domain.repository

import com.cyberguardian.app.domain.model.BullyingEvent
import kotlinx.coroutines.flow.Flow

interface BullyingEventRepository {
    suspend fun insertEvent(event: BullyingEvent): Long
    fun getAllEvents(): Flow<List<BullyingEvent>>
    fun getEventsBySeverity(severity: String): Flow<List<BullyingEvent>>
    suspend fun deleteEvent(id: Long)
    suspend fun deleteAllEvents()
    fun getEventsInRange(startTime: Long, endTime: Long): Flow<List<BullyingEvent>>
}
