package com.wifind.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface QueuedReportDao {
    @Query("SELECT * FROM queued_reports ORDER BY createdEpochMs ASC")
    suspend fun all(): List<QueuedReportEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: QueuedReportEntity)

    @Query("DELETE FROM queued_reports WHERE localId = :localId")
    suspend fun delete(localId: String)
}
