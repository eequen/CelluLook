package com.wifind.app.data.repository

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.wifind.app.data.local.QueuedReportDao
import com.wifind.app.data.local.QueuedReportEntity
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.remote.AuthDataSource
import com.wifind.app.data.remote.FirestoreDataSource
import com.wifind.app.data.worker.SyncReportsWorker
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Day 3 + Day 6: save to Firestore when online, else enqueue in Room.
 * WorkManager ([SyncReportsWorker]) drains the queue when back online.
 */
interface ReportSubmitter {
    suspend fun submit(report: ConnectivityReport, isOnline: Boolean): ReportRepository.SubmissionResult
}

class ReportRepository(
    context: Context,
    private val firestore: FirestoreDataSource,
    private val auth: AuthDataSource,
    private val queue: QueuedReportDao,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ReportSubmitter {
    private val appContext = context.applicationContext

    override suspend fun submit(report: ConnectivityReport, isOnline: Boolean): SubmissionResult =
        withContext(io) {
            if (isOnline) {
                val uid = auth.ensureSignedIn()
                check(uid.isNotBlank()) { "Anonymous authentication returned an empty user ID." }
                val withUid = report.copy(uid = uid)
                firestore.saveReport(withUid)
                return@withContext SubmissionResult.Saved
            }

            val localId = UUID.randomUUID().toString()
            val queuedReport = report.copy(id = localId)
            queue.upsert(
                QueuedReportEntity(
                    localId = localId,
                    spotId = queuedReport.spotId,
                    payloadJson = ReportJsonCodec.encode(queuedReport),
                    createdEpochMs = queuedReport.createdEpochMs
                )
            )
            enqueueSync()
            SubmissionResult.Queued
        }

    private fun enqueueSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<SyncReportsWorker>()
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(appContext).enqueueUniqueWork(
            SyncReportsWorker.WORK_NAME,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request,
        )
    }

    enum class SubmissionResult {
        Saved,
        Queued,
    }
}
