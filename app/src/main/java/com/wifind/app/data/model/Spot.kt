package com.wifind.app.data.model

import com.google.firebase.firestore.DocumentId

/**
 * Predefined campus spot. GPS-based spot matching (AGENTS.md, approved
 * 2026-11-18) suggests the nearest spot by its [lat]/[lon]; the Wi-Fi AP
 * identifiers stay on the record as supplementary data, and the report flow
 * always allows picking the spot by hand (GPS is unreliable indoors).
 */
data class Spot(
    @DocumentId val id: String = "",
    val name: String = "",
    val building: String = "",
    val floor: String = "",
    val notes: String = "",
    /** Known AP BSSIDs for this spot, used to suggest/confirm location. */
    val knownBssids: List<String> = emptyList(),
    /**
     * Campus map position in degrees; null until the team's KML supplies it.
     * Spots without coordinates are skipped by GPS matching and left un-pinned.
     */
    val lat: Double? = null,
    val lon: Double? = null,
    // Aggregates (maintained from reports), one per task (AGENTS_REDESIGN §4.8)
    val reportCount: Int = 0,
    val avgStreaming: Double = 0.0,
    val avgOnlineClasses: Double = 0.0,
    val avgUpload: Double = 0.0,
    val avgDownload: Double = 0.0,
    val avgBrowsing: Double = 0.0,
    val bestCarrier: Carrier = Carrier.UNKNOWN,
    val lastTestedEpochMs: Long = 0L
) {
    fun avgFor(purpose: Purpose): Double = when (purpose) {
        Purpose.STREAMING_MEDIA -> avgStreaming
        Purpose.ONLINE_CLASSES -> avgOnlineClasses
        Purpose.UPLOADING -> avgUpload
        Purpose.DOWNLOADING -> avgDownload
        Purpose.LIGHT_BROWSING -> avgBrowsing
    }

    /**
     * Card detail line, e.g. "AEB Floor 2". Blank when the team has not
     * supplied it yet (UI_SPEC §8: RGR and Albert Einstein are TBD).
     * Not a Firestore field.
     */
    fun detailLine(): String =
        listOf(building, floor).filter { it.isNotBlank() }.joinToString(" ")
}
