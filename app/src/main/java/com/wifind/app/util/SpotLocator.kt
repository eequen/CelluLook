package com.wifind.app.util

import com.wifind.app.data.model.GeoPos
import com.wifind.app.data.model.Spot
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.math.sin

/**
 * GPS-based spot matching (AGENTS.md, approved 2026-11-18): the campus
 * polygon bounds the map, and the nearest spot within [DEFAULT_MATCH_RADIUS_M]
 * suggests which predefined spot the device is at.
 *
 * Pure functions so they are unit-tested without a device. GPS is unreliable
 * indoors, so the suggestion is never forced — the report flow always lets
 * the user change it by hand (Spec §7 fallback).
 */
object SpotLocator {

    /** Spots farther apart than this are not suggested (campus is ~250 m wide). */
    const val DEFAULT_MATCH_RADIUS_M = 150.0

    /**
     * Ray casting point-in-polygon on the lat/lon plane. Accurate enough at
     * campus scale (~250 m); [ring] may be open or closed.
     */
    fun insidePolygon(ring: List<GeoPos>, point: GeoPos): Boolean {
        if (ring.size < 3) return false
        var inside = false
        var j = ring.lastIndex
        for (i in ring.indices) {
            val a = ring[i]
            val b = ring[j]
            val straddles = (a.lat > point.lat) != (b.lat > point.lat)
            if (straddles &&
                point.lon < (b.lon - a.lon) * (point.lat - a.lat) / (b.lat - a.lat) + a.lon
            ) {
                inside = !inside
            }
            j = i
        }
        return inside
    }

    /** Great-circle distance in meters (haversine). */
    fun distanceMeters(a: GeoPos, b: GeoPos): Double {
        val earthRadiusM = 6_371_000.0
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLon = Math.toRadians(b.lon - a.lon)
        val h = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sin(dLon / 2).pow(2)
        return 2 * earthRadiusM * asin(min(1.0, sqrt(h)))
    }

    /**
     * The spot closest to [position] within [radiusM], or null when the
     * device is off-campus, too far from every spot, or no spot has
     * coordinates yet. Spots without coordinates are skipped; an exact tie
     * keeps the first spot in list order (deterministic).
     */
    fun nearestSpot(
        spots: List<Spot>,
        position: GeoPos,
        radiusM: Double = DEFAULT_MATCH_RADIUS_M,
    ): Spot? {
        var best: Spot? = null
        var bestDistance = Double.MAX_VALUE
        for (spot in spots) {
            val lat = spot.lat ?: continue
            val lon = spot.lon ?: continue
            val distance = distanceMeters(position, GeoPos(lat, lon))
            if (distance <= radiusM && distance < bestDistance) {
                bestDistance = distance
                best = spot
            }
        }
        return best
    }
}
