package com.wifind.app.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * One student-contributed connectivity test with task ratings.
 * Firestore collection: `reports`. Ratings are 1..5, or 0 when the student
 * did not try that task.
 */
data class ConnectivityReport(
    @DocumentId var id: String = "",
    var spotId: String = "",
    var uid: String = "", // anonymous auth uid
    // Wi-Fi snapshot
    var wifiSsid: String? = null,
    var wifiBssid: String? = null,
    var wifiRssiDbm: Int? = null,
    // Cellular snapshot
    var carrier: Carrier = Carrier.UNKNOWN,
    var networkGen: NetworkGen = NetworkGen.UNKNOWN,
    var cellDbm: Int? = null,
    var transport: Transport = Transport.UNKNOWN,
    // Speed / latency (small file to keep data use low)
    var downloadMbps: Double? = null,
    var latencyMs: Long? = null,
    // Task ratings, 0 = not tried
    var ratingStreaming: Int = 0,
    var ratingOnlineClasses: Int = 0,
    var ratingUpload: Int = 0,
    var ratingDownload: Int = 0,
    var ratingBrowsing: Int = 0,
    var createdEpochMs: Long = System.currentTimeMillis(),
    /** Set when the owner edits the star ratings. 0 = never edited. */
    var updatedEpochMs: Long = 0L,
    @ServerTimestamp var serverTime: Date? = null,
) {
    fun rating(purpose: Purpose): Int = when (purpose) {
        Purpose.STREAMING -> ratingStreaming
        Purpose.ONLINE_CLASS -> ratingOnlineClasses
        Purpose.UPLOADING -> ratingUpload
        Purpose.DOWNLOADING -> ratingDownload
        Purpose.BROWSING -> ratingBrowsing
    }

    /** Signal of the network the test ran on: Wi-Fi RSSI or cellular dBm. */
    @get:Exclude
    val signalDbm: Int?
        get() = if (transport == Transport.WIFI) wifiRssiDbm else cellDbm

    companion object {
        fun withRatings(base: ConnectivityReport, ratings: Map<Purpose, Int>) = base.copy(
            ratingStreaming = ratings[Purpose.STREAMING] ?: 0,
            ratingOnlineClasses = ratings[Purpose.ONLINE_CLASS] ?: 0,
            ratingUpload = ratings[Purpose.UPLOADING] ?: 0,
            ratingDownload = ratings[Purpose.DOWNLOADING] ?: 0,
            ratingBrowsing = ratings[Purpose.BROWSING] ?: 0,
        )
    }
}