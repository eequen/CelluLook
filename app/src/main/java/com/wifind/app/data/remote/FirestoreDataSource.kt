package com.wifind.app.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.Spot
import kotlinx.coroutines.tasks.await

/** Firestore collections: "spots" + "reports". Offline persistence enabled in WiFindApp. */
class FirestoreDataSource(private val db: FirebaseFirestore) {

    fun spotsQuery(): Query = db.collection("spots").orderBy("name")

    fun reportsForSpotQuery(spotId: String): Query =
        db.collection("reports")
            .whereEqualTo("spotId", spotId)
            .orderBy("createdEpochMs", Query.Direction.DESCENDING)
            .limit(50)

    suspend fun saveReport(report: ConnectivityReport): String {
        val ref = if (report.id.isBlank()) db.collection("reports").document()
        else db.collection("reports").document(report.id)
        ref.set(report.copy(id = ref.id)).await()
        return ref.id
    }

    suspend fun upsertSpot(spot: Spot) {
        db.collection("spots").document(spot.id).set(spot).await()
    }
}
