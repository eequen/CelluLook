package com.wifind.app.data.model

/**
 * A WGS-84 position in degrees — the campus map marker, the GPS fix used for
 * spot matching, and the spot coordinates all share this type.
 */
data class GeoPos(val lat: Double, val lon: Double)
