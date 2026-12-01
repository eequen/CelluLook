package com.wifind.app.util

/** Campus boundary check, used to block adding spots and rating from outside the campus. */
object CampusGeo {

    /** Ray casting. Points are (lat, lon). The outline may repeat its first point at the end. */
    fun contains(
        lat: Double,
        lon: Double,
        outline: List<Pair<Double, Double>> = Constants.CAMPUS_OUTLINE,
    ): Boolean {
        if (outline.size < 3) return false
        var inside = false
        var j = outline.size - 1
        for (i in outline.indices) {
            val (latI, lonI) = outline[i]
            val (latJ, lonJ) = outline[j]
            val crosses = (lonI > lon) != (lonJ > lon) &&
                lat < (latJ - latI) * (lon - lonI) / (lonJ - lonI) + latI
            if (crosses) inside = !inside
            j = i
        }
        return inside
    }
}
