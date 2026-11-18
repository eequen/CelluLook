package com.wifind.app

import com.wifind.app.data.local.SeedSpots
import com.wifind.app.data.model.GeoPos
import com.wifind.app.data.model.Spot
import com.wifind.app.util.SpotLocator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * GPS-based spot matching (AGENTS.md, approved 2026-11-18): campus polygon
 * bounds, haversine distance, and the nearest-spot suggestion the report
 * flow preselects. Uses the real Alangilan coordinates from SeedSpots.
 */
class SpotLocatorTest {

    // Campus center from assets/campus/alangilan.json (OSM way 489736729).
    private val campusCenter = GeoPos(13.7842948, 121.07428)
    private val campusRing = listOf(
        GeoPos(13.7846551, 121.073346),
        GeoPos(13.7841428, 121.0734244),
        GeoPos(13.7840413, 121.0734291),
        GeoPos(13.7840438, 121.0738233),
        GeoPos(13.7834644, 121.0738694),
        GeoPos(13.7830877, 121.0745961),
        GeoPos(13.7837669, 121.0752154),
        GeoPos(13.7844937, 121.0751376),
        GeoPos(13.7844467, 121.074311),
        GeoPos(13.7853386, 121.0742454),
        GeoPos(13.7852788, 121.073346),
        GeoPos(13.7846551, 121.073346),
    )

    @Test
    fun insidePolygon_centerInAndFarPointOut() {
        assertTrue(SpotLocator.insidePolygon(campusRing, campusCenter))
        assertFalse(SpotLocator.insidePolygon(campusRing, GeoPos(13.80, 121.10)))
        // Just west of the western edge (121.073346).
        assertFalse(SpotLocator.insidePolygon(campusRing, GeoPos(13.7846, 121.0730)))
    }

    @Test
    fun insidePolygon_openRingBehavesLikeClosed() {
        assertTrue(SpotLocator.insidePolygon(campusRing.dropLast(1), campusCenter))
    }

    @Test
    fun insidePolygon_tinyRingIsNotAPolygon() {
        val twoPoints = listOf(GeoPos(13.78, 121.07), GeoPos(13.79, 121.08))
        assertFalse(SpotLocator.insidePolygon(twoPoints, campusCenter))
    }

    @Test
    fun distanceMeters_matchesKnownSeparation() {
        // 0.001° of latitude ≈ 111.2 m anywhere on Earth.
        val d = SpotLocator.distanceMeters(GeoPos(13.780, 121.070), GeoPos(13.781, 121.070))
        assertEquals(111.2, d, 1.0)
        // RGR → Albert Einstein buildings on the real campus ≈ 91 m.
        val campus = SpotLocator.distanceMeters(
            GeoPos(13.7835105, 121.0743318),
            GeoPos(13.7841062, 121.0749079),
        )
        assertEquals(90.8, campus, 3.0)
    }

    @Test
    fun nearestSpot_returnsTheSpotUnderTheDevice() {
        val atCics = GeoPos(13.7837176, 121.0740795)
        val match = SpotLocator.nearestSpot(SeedSpots.spots, atCics)
        assertEquals(SeedSpots.CICS_LAB_2, match?.id)
    }

    @Test
    fun nearestSpot_picksTheCloserOfTwoNearbySpots() {
        // Standing at the AEB footprint: AEB (0 m) beats Library (~13 m).
        val atAeb = GeoPos(13.7841062, 121.0749079)
        val match = SpotLocator.nearestSpot(SeedSpots.spots, atAeb)
        assertEquals(SeedSpots.ALBERT_EINSTEIN, match?.id)
    }

    @Test
    fun nearestSpot_nullWhenOffCampusOrTooFar() {
        // ~1 km east of the campus: outside the 150 m suggestion radius.
        val offCampus = GeoPos(13.7843, 121.0843)
        assertNull(SpotLocator.nearestSpot(SeedSpots.spots, offCampus))
    }

    @Test
    fun nearestSpot_skipsSpotsWithoutCoordinates() {
        val noCoords = listOf(Spot(id = "x", name = "No coordinates yet"))
        assertNull(SpotLocator.nearestSpot(noCoords, campusCenter))
    }

    @Test
    fun nearestSpot_exactTieKeepsFirstInListOrder() {
        val tie = GeoPos(13.7840, 121.0740)
        val a = Spot(id = "a", name = "A", lat = tie.lat, lon = tie.lon)
        val b = Spot(id = "b", name = "B", lat = tie.lat, lon = tie.lon)
        assertEquals("a", SpotLocator.nearestSpot(listOf(a, b), tie)?.id)
        assertEquals("b", SpotLocator.nearestSpot(listOf(b, a), tie)?.id)
    }

    @Test
    fun nearestSpot_honoursCustomRadius() {
        val atLibrary = GeoPos(13.7842262, 121.0749079)
        // 10 m radius: the Library is at 0 m, so it still matches…
        assertEquals(
            SeedSpots.LIBRARY,
            SpotLocator.nearestSpot(SeedSpots.spots, atLibrary, radiusM = 10.0)?.id,
        )
        // …but a position 100 m away fails a 50 m radius.
        val away = GeoPos(13.7851, 121.0749)
        assertNull(SpotLocator.nearestSpot(SeedSpots.spots, away, radiusM = 50.0))
    }
}
