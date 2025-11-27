package com.cyberguardian.app.data.local.dao

import androidx.room.*
import com.cyberguardian.app.data.local.entity.BullyingEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BullyingEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: BullyingEventEntity): Long

    @Query("SELECT * FROM bullying_events ORDER BY timestamp DESC")
    fun getAllEvents(): Flow<List<BullyingEventEntity>>

    @Query("SELECT * FROM bullying_events WHERE severityLevel = :severity ORDER BY timestamp DESC")
    fun getEventsBySeverity(severity: String): Flow<List<BullyingEventEntity>>

    @Query("SELECT * FROM bullying_events WHERE timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp DESC")
    fun getEventsInRange(startTime: Long, endTime: Long): Flow<List<BullyingEventEntity>>

    @Query("DELETE FROM bullying_events WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM bullying_events")
    suspend fun deleteAll()
}
