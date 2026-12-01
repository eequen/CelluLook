package com.wifind.app.data.repository

import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.data.model.Transport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpotStatsTest {

    private fun makeSpot(id: String, name: String): Spot = Spot(
        id = id,
        name = name,
        nameKey = name.lowercase().replace(Regex("\\s+"), ""),
        lat = null,
        lon = null,
        knownBssids = emptyList(),
        createdBy = "test",
        createdEpochMs = 1_000_000_000L,
        areaId = null,
        area = null,
        detail = null,
    )

    private fun makeReport(
        spotId: String,
        carrier: Carrier,
        transport: Transport,
        ratings: Map<Purpose, Int>,
        downloadMbps: Double = 20.0,
        latencyMs: Int = 50,
        cellDbm: Int = -80,
        createdEpochMs: Long = 1_000_000_000L,
    ): ConnectivityReport = ConnectivityReport.withRatings(
        ConnectivityReport(
            id = "",
            spotId = spotId,
            uid = "user1",
            transport = transport,
            carrier = carrier,
            networkGen = com.wifind.app.data.model.NetworkGen.G4,
            wifiSsid = "CampusWiFi",
            wifiBssid = "AA:BB:CC:DD:EE:FF",
            wifiRssiDbm = -60,
            cellDbm = cellDbm,
            downloadMbps = downloadMbps,
            latencyMs = latencyMs.toLong(),
            createdEpochMs = createdEpochMs,
            serverTime = null,
        ),
        ratings
    )

    @Test
    fun summarize_averagesRatingsPerPurpose() {
        val spot = makeSpot("s1", "Library")
        val reports = listOf(
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 5, Purpose.DOWNLOADING to 4)),
            makeReport("s1", Carrier.SMART, Transport.CELLULAR, mapOf(Purpose.STREAMING to 3, Purpose.DOWNLOADING to 3)),
        )
        val summary = SpotStats.summarize(spot, reports)

        assertEquals(4.0, summary.avgByPurpose[Purpose.STREAMING]!!, 0.001)
        assertEquals(3.5, summary.avgByPurpose[Purpose.DOWNLOADING]!!, 0.001)
        assertEquals(3.75, summary.overall!!, 0.001)
    }

    @Test
    fun summarize_ignoresWifiReports() {
        val spot = makeSpot("s1", "Library")
        val reports = listOf(
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 2), createdEpochMs = 1_000L),
            makeReport("s1", Carrier.WIFI, Transport.WIFI, mapOf(Purpose.STREAMING to 5), createdEpochMs = 2_000L),
        )
        val summary = SpotStats.summarize(spot, reports)

        assertEquals(2.0, summary.overall!!, 0.001)
        assertEquals(1, summary.reportCount)
        assertEquals(1_000L, summary.lastTestedEpochMs)
    }

    @Test
    fun summarize_wifiOnlySpot_hasNoRating() {
        val reports = listOf(
            makeReport("s1", Carrier.WIFI, Transport.WIFI, mapOf(Purpose.STREAMING to 5)),
        )
        val summary = SpotStats.summarize(makeSpot("s1", "Library"), reports)

        assertNull(summary.overall)
        assertEquals(0, summary.reportCount)
    }

    @Test
    fun recommendedByCarrier_usesOnlyThatCarriersRating() {
        val library = SpotStats.summarize(
            makeSpot("s1", "Library"),
            listOf(
                makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 1)),
                makeReport("s1", Carrier.SMART, Transport.CELLULAR, mapOf(Purpose.STREAMING to 5)),
            ),
        )
        val canteen = SpotStats.summarize(
            makeSpot("s2", "Canteen"),
            listOf(makeReport("s2", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 4))),
        )

        val globe = SpotStats.recommendedByCarrier(listOf(library, canteen), Carrier.GLOBE)

        assertEquals(listOf("Canteen", "Library"), globe.map { it.spot.name })
        assertEquals(1.0, globe.last().overall!!, 0.001)
    }

    @Test
    fun carrierStats_ratingMatchesSpotRatingForThatCarrier() {
        val reports = listOf(
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 5, Purpose.BROWSING to 1)),
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 5)),
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 5)),
        )
        val summary = SpotStats.summarize(makeSpot("s1", "Library"), reports)
        val globe = SpotStats.carrierStats(reports, null).first { it.carrier == Carrier.GLOBE }

        assertEquals(3.0, summary.overall!!, 0.001)
        assertEquals(summary.overall!!, globe.avgRating!!, 0.001)
    }

    @Test
    fun carrierStats_excludesWifiReports() {
        val reports = listOf(
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 5), 30.0, 40),
            makeReport("s1", Carrier.GLOBE, Transport.WIFI, mapOf(Purpose.STREAMING to 4), 50.0, 20), // Wi-Fi
        )
        val stats = SpotStats.carrierStats(reports, Purpose.STREAMING)

        // Only 1 Globe mobile report should count
        val globe = stats.first { it.carrier == Carrier.GLOBE }
        assertEquals(1, globe.reportCount)
        assertEquals(30.0, globe.avgDownloadMbps!!, 0.001)
        assertEquals(5.0, globe.avgRating!!, 0.001)
    }

    @Test
    fun bestCarrier_prefersRatingForSpecificPurpose() {
        val reports = listOf(
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 5), 10.0), // high rating, low speed
            makeReport("s1", Carrier.SMART, Transport.CELLULAR, mapOf(Purpose.STREAMING to 3), 50.0), // low rating, high speed
        )
        val stats = SpotStats.carrierStats(reports, Purpose.STREAMING)
        val best = SpotStats.bestCarrier(stats, Purpose.STREAMING)

        // For specific purpose, rating should be preferred over speed
        assertEquals(Carrier.GLOBE, best)
    }

    @Test
    fun bestCarrier_prefersRatingForOverall() {
        val reports = listOf(
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 5), 10.0), // high rating, low speed
            makeReport("s1", Carrier.SMART, Transport.CELLULAR, mapOf(Purpose.STREAMING to 3), 50.0), // low rating, high speed
        )
        val stats = SpotStats.carrierStats(reports, null)

        // Overall also follows the rating, so it matches the Avg rating row
        assertEquals(Carrier.GLOBE, SpotStats.bestCarrier(stats, null))
    }

    @Test
    fun bestCarrier_speedBreaksRatingTie() {
        val reports = listOf(
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 4), 10.0),
            makeReport("s1", Carrier.SMART, Transport.CELLULAR, mapOf(Purpose.STREAMING to 4), 50.0),
        )
        val stats = SpotStats.carrierStats(reports, null)

        assertEquals(Carrier.SMART, SpotStats.bestCarrier(stats, null))
    }

    @Test
    fun bestCarrier_latencyBreaksTieForBrowsing() {
        val reports = listOf(
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.BROWSING to 5), 10.0, 50),
            makeReport("s1", Carrier.SMART, Transport.CELLULAR, mapOf(Purpose.BROWSING to 5), 50.0, 110),
        )
        val stats = SpotStats.carrierStats(reports, Purpose.BROWSING)

        assertEquals(Carrier.GLOBE, SpotStats.bestCarrier(stats, Purpose.BROWSING))
    }

    @Test
    fun bestCarrier_speedBreaksTieForDownloading() {
        val reports = listOf(
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.DOWNLOADING to 5), 10.0, 50),
            makeReport("s1", Carrier.SMART, Transport.CELLULAR, mapOf(Purpose.DOWNLOADING to 5), 50.0, 110),
        )
        val stats = SpotStats.carrierStats(reports, Purpose.DOWNLOADING)

        assertEquals(Carrier.SMART, SpotStats.bestCarrier(stats, Purpose.DOWNLOADING))
    }

    @Test
    fun carrierFilter_onHomeScreen_showsOnlySpotsWithThatCarrier() {
        val spot1 = makeSpot("s1", "Library")
        val spot2 = makeSpot("s2", "Canteen")
        val spot3 = makeSpot("s3", "Lab")

        val reports = listOf(
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 5)),
            makeReport("s2", Carrier.SMART, Transport.CELLULAR, mapOf(Purpose.STREAMING to 4)),
            makeReport("s3", Carrier.DITO, Transport.CELLULAR, mapOf(Purpose.STREAMING to 3)),
        )

        val summaries = listOf(
            SpotStats.summarize(spot1, reports.filter { it.spotId == "s1" }),
            SpotStats.summarize(spot2, reports.filter { it.spotId == "s2" }),
            SpotStats.summarize(spot3, reports.filter { it.spotId == "s3" }),
        )

        val globeFiltered = SpotStats.recommendedByCarrier(summaries, Carrier.GLOBE)
        assertEquals(1, globeFiltered.size)
        assertEquals("Library", globeFiltered.first().spot.name)

        val allCarriers = SpotStats.recommendedByCarrier(summaries, null)
        assertEquals(3, allCarriers.size)
    }

    @Test
    fun recommendedByCarrier_handlesNoReportsForCarrier() {
        val spot = makeSpot("s1", "Library")
        val reports = listOf(
            makeReport("s1", Carrier.GLOBE, Transport.CELLULAR, mapOf(Purpose.STREAMING to 5)),
        )
        val summaries = listOf(SpotStats.summarize(spot, reports))

        val ditoFiltered = SpotStats.recommendedByCarrier(summaries, Carrier.DITO)
        assertTrue(ditoFiltered.isEmpty())
    }
}