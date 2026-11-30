package com.wifind.app.data.repository

import com.wifind.app.data.model.Area
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Rules for picking an area and building a spot name on the Rate screen. */
object AreaMatcher {

    const val AUTO_SELECT_METERS = 30.0
    const val MAX_ACCURACY_METERS = 50f

    /** Same limits as firestore.rules. */
    const val MAX_AREA_NAME = 50
    const val MAX_SPOT_NAME = 60

    private const val SEPARATOR = " – "

    fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * 6_371_000.0 * asin(sqrt(a))
    }

    /**
     * Nearest area within 30 m. Returns null when the GPS accuracy is worse than
     * 50 m, because the student should then choose the area themselves.
     */
    fun autoSelect(areas: List<Area>, lat: Double, lon: Double, accuracyMeters: Float?): Area? {
        if (accuracyMeters != null && accuracyMeters > MAX_ACCURACY_METERS) return null
        return areas
            .filter { it.hasLocation }
            .map { it to distanceMeters(lat, lon, it.lat!!, it.lon!!) }
            .filter { it.second <= AUTO_SELECT_METERS }
            .minByOrNull { it.second }
            ?.first
    }

    /** Nearest first. Areas without coordinates, or an unknown position, go by name. */
    fun sortByDistance(areas: List<Area>, lat: Double?, lon: Double?): List<Area> {
        if (lat == null || lon == null) return areas.sortedBy { it.nameKey }
        return areas.sortedWith(
            compareBy<Area> {
                if (it.hasLocation) distanceMeters(lat, lon, it.lat!!, it.lon!!) else Double.MAX_VALUE
            }.thenBy { it.nameKey }
        )
    }

    /** Longest detail that still fits in the spot name. */
    fun maxDetailLength(areaName: String): Int =
        (MAX_SPOT_NAME - areaName.length - SEPARATOR.length).coerceAtLeast(0)

    /** "Area – Detail", or just "Area" when there is no detail. */
    fun spotName(areaName: String, detail: String): String {
        val area = areaName.trim()
        val extra = detail.trim()
        val full = if (extra.isEmpty()) area else area + SEPARATOR + extra
        return full.take(MAX_SPOT_NAME).trim()
    }
}
