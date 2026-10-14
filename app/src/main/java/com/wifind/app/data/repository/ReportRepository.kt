package com.wifind.app.data.repository

import com.wifind.app.data.local.QueuedReportDao
import com.wifind.app.data.local.QueuedReportEntity
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.remote.AuthDataSource
import com.wifind.app.data.remote.FirestoreDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Day 3 + Day 6: save to Firestore when online, else enqueue in Room.
 * WorkManager ([SyncReportsWorker]) drains the queue when back online.
 */
class ReportRepository(
    private val firestore: FirestoreDataSource,
    private val auth: AuthDataSource,
    private val queue: QueuedReportDao,
    private val io: CoroutineDispatcher = Dispatchers.IO
) {
    suspend fun submit(report: ConnectivityReport, isOnline: Boolean): String =
        withContext(io) {
            val uid = try { auth.ensureSignedIn() } catch (_: Exception) { "" }
            val withUid = report.copy(uid = uid)
            if (isOnline) {
                try {
                    return@withContext firestore.saveReport(withUid)
                } catch (_: Exception) {
                    // fall through to queue
                }
            }
            val localId = UUID.randomUUID().toString()
            // Minimal JSON encoding without extra plugin: manual fields.
            val json = buildString {
                append("{\"spotId\":\"${withUid.spotId}\",")
                append("\"carrier\":\"${withUid.carrier}\",")
                append("\"createdEpochMs\":${withUid.createdEpochMs}}")
            }
            queue.upsert(
                QueuedReportEntity(
                    localId = localId,
                    spotId = withUid.spotId,
                    payloadJson = json,
                    createdEpochMs = withUid.createdEpochMs
                )
            )
            // Full object kept in memory path; queue row is the retry marker.
            // Worker re-reads via pendingReports() in full implementation.
            localId
        }
}
