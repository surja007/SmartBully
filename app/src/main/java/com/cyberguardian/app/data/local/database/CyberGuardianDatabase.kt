package com.cyberguardian.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.cyberguardian.app.data.local.dao.BullyingEventDao
import com.cyberguardian.app.data.local.entity.BullyingEventEntity

@Database(
    entities = [BullyingEventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CyberGuardianDatabase : RoomDatabase() {
    abstract fun bullyingEventDao(): BullyingEventDao
}
