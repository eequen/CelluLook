package com.wifind.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [QueuedReportEntity::class], version = 1, exportSchema = false)
abstract class WiFindDatabase : RoomDatabase() {
    abstract fun queuedReportDao(): QueuedReportDao
}
