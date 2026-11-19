package com.wifind.app.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * One student-contributed connectivity test (Spec §5 Connectivity Test Report).
 * Ratings are 1..5 per purpose.
 */
data class ConnectivityReport(
    @DocumentId val id: String = "",
    val spotId: String = "",
    val uid: String = "", // anonymous auth uid
    // Wi-Fi snapshot
    val wifiSsid: String? = null,
    val wifiBssid: String? = null,
    val wifiRssiDbm: Int? = null,
    // Cellular snapshot
    val carrier: Carrier = Carrier.UNKNOWN,
    val networkGen: NetworkGen = NetworkGen.UNKNOWN,
    val cellDbm: Int? = null,
    val transport: Transport = Transport.UNKNOWN,
    // Speed / latency (small file to keep data use low)
    val downloadMbps: Double? = null,
    val latencyMs: Long? = null,
    // Task-based ratings, one per task (AGENTS_REDESIGN §4.8); 0 = not rated
    val ratingStreaming: Int = 0,
    val ratingOnlineClasses: Int = 0,
    val ratingUpload: Int = 0,
    val ratingDownload: Int = 0,
    val ratingBrowsing: Int = 0,
    val comment: String = "",
    val createdEpochMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val serverTime: Date? = null
)
