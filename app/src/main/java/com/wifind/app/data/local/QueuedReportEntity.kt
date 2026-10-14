package com.wifind.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Offline queue row: a report waiting for upload (Spec §5 Offline Mode). */
@Entity(tableName = "queued_reports")
data class QueuedReportEntity(
    @PrimaryKey val localId: String,
    val spotId: String,
    val payloadJson: String,
    val createdEpochMs: Long,
    val attempts: Int = 0
)
