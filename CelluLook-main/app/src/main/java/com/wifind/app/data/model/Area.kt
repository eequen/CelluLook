package com.wifind.app.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

/**
 * A campus area (e.g., "College of Engineering", "Library Building").
 * Used to group spots together.
 */
data class Area(
    @DocumentId var id: String = "",
    var name: String = "",
    /** Lower-cased, trimmed name for search/matching. */
    var nameKey: String = "",
    /** Approximate center of the area for auto-selection on Rate screen. */
    var lat: Double? = null,
    var lon: Double? = null,
    var createdBy: String = "",
    var createdEpochMs: Long = 0L,
) {
    @get:Exclude
    val hasLocation: Boolean get() = lat != null && lon != null

    companion object {
        fun keyOf(name: String): String = name.trim().lowercase().replace(Regex("\\s+"), " ")
    }
}