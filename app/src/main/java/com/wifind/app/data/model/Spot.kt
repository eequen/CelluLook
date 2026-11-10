package com.wifind.app.data.model

import com.google.firebase.firestore.DocumentId

/**
 * Predefined campus spot. GPS is unreliable indoors, so spots are a fixed
 * list identified by id + Wi-Fi AP identifiers (Spec §4 Limitations).
 */
data class Spot(
    @DocumentId val id: String = "",
    val name: String = "",
    val building: String = "",
    val floor: String = "",
    val notes: String = "",
    /** Known AP BSSIDs for this spot, used to suggest/confirm location. */
    val knownBssids: List<String> = emptyList(),
    // Aggregates (maintained from reports)
    val reportCount: Int = 0,
    val avgVideo: Double = 0.0,
    val avgUpload: Double = 0.0,
    val avgDownload: Double = 0.0,
    val avgReading: Double = 0.0,
    val bestCarrier: Carrier = Carrier.UNKNOWN,
    val lastTestedEpochMs: Long = 0L
) {
    fun avgFor(purpose: Purpose): Double = when (purpose) {
        Purpose.VIDEO_CLASS -> avgVideo
        Purpose.UPLOADING -> avgUpload
        Purpose.DOWNLOADING -> avgDownload
        Purpose.READING -> avgReading
    }

    /**
     * Card detail line, e.g. "AEB Floor 2". Blank when the team has not
     * supplied it yet (UI_SPEC §8: RGR and Albert Einstein are TBD).
     * Not a Firestore field.
     */
    fun detailLine(): String =
        listOf(building, floor).filter { it.isNotBlank() }.joinToString(" ")
}
