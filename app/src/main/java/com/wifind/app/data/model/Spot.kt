package com.wifind.app.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

/**
 * A campus spot. Students add spots from the Rate Connection Quality screen
 * ("Enter Location Name"); the same name (ignoring case) reuses the spot.
 *
 * Firestore collection: `spots`. Fields are `var` with defaults so Firestore
 * can build the object from a document.
 */
data class Spot(
    @DocumentId var id: String = "",
    var name: String = "",
    /** Lower-cased, trimmed name, used to match a typed name to an existing spot. */
    var nameKey: String = "",
    /** Where the spot was added. Null when the phone could not get a location. */
    var lat: Double? = null,
    var lon: Double? = null,
    /** Wi-Fi access points seen at this spot, to help match it later. */
    var knownBssids: List<String> = emptyList(),
    var createdBy: String = "",
    var createdEpochMs: Long = 0L,
    /** Area this spot belongs to (new in CelluLook). */
    var areaId: String? = null,
    var area: String? = null,
    /** Free-text detail for the spot (e.g., "3rd floor near elevator"). */
    var detail: String? = null,
) {
    @get:Exclude
    val hasLocation: Boolean get() = lat != null && lon != null

    companion object {
        fun keyOf(name: String): String = name.trim().lowercase().replace(Regex("\\s+"), " ")
    }
}