package com.wifind.app.util

import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RatingsTest {

    private fun spot(
        streaming: Double = 0.0,
        online: Double = 0.0,
        upload: Double = 0.0,
        download: Double = 0.0,
        browsing: Double = 0.0,
        lastTested: Long = 0L,
    ) = Spot(
        avgStreaming = streaming,
        avgOnlineClasses = online,
        avgUpload = upload,
        avgDownload = download,
        avgBrowsing = browsing,
        lastTestedEpochMs = lastTested,
    )

    @Test
    fun overall_averagesThePurposeAverages() {
        // Mockup Library row: 4.4 + 4.4 + 4.5 + 4.7 = 18.0 / 4 = 4.5
        // (streaming has no data and is skipped)
        val s = spot(online = 4.4, upload = 4.4, download = 4.5, browsing = 4.7)
        assertEquals(4.5, Ratings.overall(s)!!, 0.0001)
    }

    @Test
    fun overall_ignoresPurposesWithoutData() {
        val s = spot(online = 4.0, browsing = 0.0)
        assertEquals(4.0, Ratings.overall(s)!!, 0.0001)
    }

    @Test
    fun overall_isNullWhenNoReports() {
        assertNull(Ratings.overall(spot()))
    }

    @Test
    fun forPurpose_nullPurposeReturnsOverall() {
        val s = spot(online = 3.0, upload = 4.0, download = 5.0, browsing = 4.0)
        assertEquals(4.0, Ratings.forPurpose(s, null)!!, 0.0001)
    }

    @Test
    fun forPurpose_returnsThatPurposesAverage() {
        val s = spot(streaming = 4.2, online = 4.5, upload = 4.1, download = 4.2, browsing = 4.0)
        assertEquals(4.2, Ratings.forPurpose(s, Purpose.STREAMING_MEDIA)!!, 0.0001)
        assertEquals(4.5, Ratings.forPurpose(s, Purpose.ONLINE_CLASSES)!!, 0.0001)
        assertEquals(4.0, Ratings.forPurpose(s, Purpose.LIGHT_BROWSING)!!, 0.0001)
    }

    @Test
    fun forPurpose_missingDataIsNullNeverZero() {
        assertNull(Ratings.forPurpose(spot(), Purpose.UPLOADING))
    }

    @Test
    fun isGood_thresholdMatchesSpec() {
        assertTrue(Ratings.isGood(4.0))
        assertTrue(Ratings.isGood(4.5))
        assertFalse(Ratings.isGood(3.99))
    }

    @Test
    fun format_isDotPerSpecRegardlessOfLocale() {
        assertEquals("4.5/5", Ratings.format(4.49))
        assertEquals("3.8/5", Ratings.format(3.8))
    }

    @Test
    fun pinTier_threeTiersPerDesignPdf() {
        assertEquals(PinTier.GREEN, Ratings.pinTier(4.0))
        assertEquals(PinTier.GREEN, Ratings.pinTier(4.5))
        assertEquals(PinTier.ORANGE, Ratings.pinTier(3.99))
        assertEquals(PinTier.ORANGE, Ratings.pinTier(3.0))
        assertEquals(PinTier.RED, Ratings.pinTier(2.99))
        assertEquals(PinTier.RED, Ratings.pinTier(1.0))
    }

    @Test
    fun pinTier_unratedDrawsNoPin() {
        assertNull(Ratings.pinTier(null))
        assertNull(Ratings.pinTier(0.0))
    }

    @Test
    fun topRated_bestFirstNewestTiebreakExcludesUnratedAndHonorsLimit() {
        val best = spot(online = 4.5, lastTested = 100L)
        val newerButLower = spot(online = 4.0, lastTested = 900L)
        val unrated = spot(online = 0.0, lastTested = 1_000L)
        val olderTie = spot(online = 4.5, lastTested = 50L)

        val ranked = Ratings.topRated(listOf(unrated, olderTie, newerButLower, best), limit = 3)

        assertEquals(listOf(best, olderTie, newerButLower), ranked)
    }
}
