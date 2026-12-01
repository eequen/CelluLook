package com.wifind.app.data.repository

import com.wifind.app.data.model.Area
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AreaMatcherTest {

    private fun area(name: String, lat: Double?, lon: Double?) =
        Area(id = name, name = name, nameKey = Area.keyOf(name), lat = lat, lon = lon)

    // 0.0001 degrees of latitude is about 11 m
    private val near = area("Library", 13.7841, 121.0740)
    private val far = area("Gym", 13.7850, 121.0740)

    @Test
    fun autoSelect_picksNearestWithin30m() {
        assertEquals(near, AreaMatcher.autoSelect(listOf(far, near), 13.7840, 121.0740, 10f))
    }

    @Test
    fun autoSelect_ignoresFarAreas() {
        assertNull(AreaMatcher.autoSelect(listOf(far), 13.7840, 121.0740, 10f))
    }

    @Test
    fun autoSelect_skipsWhenGpsIsInaccurate() {
        assertNull(AreaMatcher.autoSelect(listOf(near), 13.7840, 121.0740, 80f))
    }

    @Test
    fun proximity_hasThreeLevels() {
        assertEquals(AreaMatcher.Proximity.AT, AreaMatcher.proximityOf(30.0))
        assertEquals(AreaMatcher.Proximity.NEAR, AreaMatcher.proximityOf(45.0))
        assertEquals(AreaMatcher.Proximity.NEAR, AreaMatcher.proximityOf(60.0))
        assertEquals(AreaMatcher.Proximity.FAR, AreaMatcher.proximityOf(61.0))
    }

    @Test
    fun nearest_returnsClosestWithDistance() {
        val n = AreaMatcher.nearest(listOf(far, near), 13.7840, 121.0740)!!
        assertEquals(near, n.area)
        assertEquals(AreaMatcher.Proximity.AT, n.proximity)
    }

    @Test
    fun isInRange_allowsWithin60mAndBlocksFarAreas() {
        assertEquals(true, AreaMatcher.isInRange(near, 13.7840, 121.0740))
        assertEquals(false, AreaMatcher.isInRange(far, 13.7840, 121.0740))
        assertEquals(true, AreaMatcher.isInRange(area("Annex", null, null), 13.7840, 121.0740))
    }

    @Test
    fun nearest_isNullWhenNoAreaHasCoordinates() {
        assertNull(AreaMatcher.nearest(listOf(area("Annex", null, null)), 13.7840, 121.0740))
    }

    @Test
    fun formatDistance_usesMetersThenKm() {
        assertEquals("20 m", AreaMatcher.formatDistance(20.4))
        assertEquals("1.2 km", AreaMatcher.formatDistance(1200.0))
    }

    @Test
    fun sortByDistance_putsNearestFirstAndUnknownLast() {
        val noPin = area("Annex", null, null)
        val sorted = AreaMatcher.sortByDistance(listOf(noPin, far, near), 13.7840, 121.0740)
        assertEquals(listOf(near, far, noPin), sorted)
    }

    @Test
    fun spotName_joinsAreaAndDetail() {
        assertEquals("SL", AreaMatcher.spotName("SL", "  "))
        assertEquals("SL – tapat ng gym", AreaMatcher.spotName("SL", " tapat ng gym "))
    }

    @Test
    fun spotName_fitsTheRulesLimit() {
        val area = "A".repeat(AreaMatcher.MAX_AREA_NAME)
        val detail = "d".repeat(AreaMatcher.maxDetailLength(area))
        assertEquals(AreaMatcher.MAX_SPOT_NAME, AreaMatcher.spotName(area, detail).length)
    }
}
