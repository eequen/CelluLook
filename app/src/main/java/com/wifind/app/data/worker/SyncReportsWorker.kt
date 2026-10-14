package com.wifind.app.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * Day 6: drains Room queue and uploads to Firestore when connection returns.
 * Constraints: setRequiredNetworkType(CONNECTED) at enqueue time.
 */
class SyncReportsWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        // TODO: resolve QueuedReportDao + FirestoreDataSource via DI (Hilt/manual),
        //  upload each queued report, delete on success, retry on failure.
        return Result.success()
    }

    companion object {
        const val WORK_NAME = "sync-reports"
    }
}
