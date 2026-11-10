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
        video: Double = 0.0,
        upload: Double = 0.0,
        download: Double = 0.0,
        reading: Double = 0.0,
        lastTested: Long = 0L,
    ) = Spot(
        avgVideo = video,
        avgUpload = upload,
        avgDownload = download,
        avgReading = reading,
        lastTestedEpochMs = lastTested,
    )

    @Test
    fun overall_averagesThePurposeAverages() {
        // Mockup Library row: 4.4 + 4.4 + 4.5 + 4.7 = 18.0 / 4 = 4.5
        val s = spot(video = 4.4, upload = 4.4, download = 4.5, reading = 4.7)
        assertEquals(4.5, Ratings.overall(s)!!, 0.0001)
    }

    @Test
    fun overall_ignoresPurposesWithoutData() {
        val s = spot(video = 4.0, reading = 0.0)
        assertEquals(4.0, Ratings.overall(s)!!, 0.0001)
    }

    @Test
    fun overall_isNullWhenNoReports() {
        assertNull(Ratings.overall(spot()))
    }

    @Test
    fun forPurpose_nullPurposeReturnsOverall() {
        val s = spot(video = 3.0, upload = 4.0, download = 5.0, reading = 4.0)
        assertEquals(4.0, Ratings.forPurpose(s, null)!!, 0.0001)
    }

    @Test
    fun forPurpose_returnsThatPurposesAverage() {
        val s = spot(video = 4.5, upload = 4.1, download = 4.2, reading = 4.0)
        assertEquals(4.5, Ratings.forPurpose(s, Purpose.VIDEO_CLASS)!!, 0.0001)
        assertEquals(4.0, Ratings.forPurpose(s, Purpose.READING)!!, 0.0001)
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
    fun topRated_bestFirstNewestTiebreakExcludesUnratedAndHonorsLimit() {
        val best = spot(video = 4.5, lastTested = 100L)
        val newerButLower = spot(video = 4.0, lastTested = 900L)
        val unrated = spot(video = 0.0, lastTested = 1_000L)
        val olderTie = spot(video = 4.5, lastTested = 50L)

        val ranked = Ratings.topRated(listOf(unrated, olderTie, newerButLower, best), limit = 3)

        assertEquals(listOf(best, olderTie, newerButLower), ranked)
    }
}
