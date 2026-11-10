package com.wifind.app.data.repository

import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.remote.FirestoreDataSource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** Streams cached and remote reports for a spot from Firestore. */
class FirestoreReportFeedRepository(
    private val firestore: FirestoreDataSource,
) : ReportFeedRepository {
    override fun observeReports(spotId: String): Flow<List<ConnectivityReport>> = callbackFlow {
        val registration = firestore.reportsForSpotQuery(spotId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot == null) {
                close(IllegalStateException("Firestore returned an empty report snapshot."))
                return@addSnapshotListener
            }

            val reports = try {
                snapshot.documents.mapNotNull { it.toObject(ConnectivityReport::class.java) }
            } catch (exception: Exception) {
                close(exception)
                return@addSnapshotListener
            }
            trySend(reports).exceptionOrNull()?.let(::close)
        }
        awaitClose { registration.remove() }
    }
}
