package com.wifind.app.data.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.room.Room
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.wifind.app.data.local.WiFindDatabase
import com.wifind.app.data.remote.AuthDataSource
import com.wifind.app.data.remote.FirestoreDataSource
import com.wifind.app.data.repository.ReportJsonCodec
import kotlinx.coroutines.CancellationException

/**
 * Day 6: drains Room queue and uploads to Firestore when connection returns.
 * Constraints: setRequiredNetworkType(CONNECTED) at enqueue time.
 */
class SyncReportsWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val database = Room.databaseBuilder(
            applicationContext,
            WiFindDatabase::class.java,
            DATABASE_NAME,
        ).build()
        return try {
            val auth = AuthDataSource(Firebase.auth)
            val uid = auth.ensureSignedIn()
            check(uid.isNotBlank()) { "Anonymous authentication returned an empty user ID." }
            val firestore = FirestoreDataSource(Firebase.firestore)
            val queue = database.queuedReportDao()
            for (queued in queue.all()) {
                try {
                    val report = ReportJsonCodec.decode(queued.payloadJson).copy(uid = uid)
                    firestore.saveReport(report)
                    queue.delete(queued.localId)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    Log.e(TAG, "Failed to sync queued report ${queued.localId}", exception)
                    return Result.retry()
                }
            }
            Result.success()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e(TAG, "Failed to sync queued connectivity reports", exception)
            Result.retry()
        } finally {
            database.close()
        }
    }

    companion object {
        const val WORK_NAME = "sync-reports"
        private const val DATABASE_NAME = "wifind.db"
        private const val TAG = "SyncReportsWorker"
    }
}
