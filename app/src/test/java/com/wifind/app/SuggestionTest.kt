package com.wifind.app.util

import com.wifind.app.data.model.Spot
import org.junit.Assert.assertEquals
import org.junit.Test

class SuggestionTest {

    private fun spot(video: Double = 0.0, upload: Double = 0.0, download: Double = 0.0, reading: Double = 0.0) =
        Spot(avgVideo = video, avgUpload = upload, avgDownload = download, avgReading = reading)

    @Test
    fun kindFor_bestPurposePicksTheWording() {
        assertEquals(SuggestionKind.STUDYING, Suggestion.kindFor(spot(video = 4.4, upload = 4.4, download = 4.5, reading = 4.7)))
        assertEquals(SuggestionKind.MEETINGS, Suggestion.kindFor(spot(video = 4.5, upload = 4.1, download = 4.2, reading = 4.0)))
        assertEquals(SuggestionKind.UPLOADS, Suggestion.kindFor(spot(video = 3.6, upload = 4.4, download = 3.8, reading = 4.0)))
        assertEquals(SuggestionKind.BROWSING, Suggestion.kindFor(spot(video = 3.6, upload = 3.7, download = 4.1, reading = 3.8)))
    }

    @Test
    fun kindFor_lowRatingGetsBasicTasks() {
        // Mockup: Albert Einstein Building at 3.2 reads "Basic tasks recommended".
        assertEquals(
            SuggestionKind.BASIC,
            Suggestion.kindFor(spot(video = 3.1, upload = 3.0, download = 3.4, reading = 3.3)),
        )
    }

    @Test
    fun kindFor_exactlyThresholdIsNotBasic() {
        // Mockup: RGR Building at 3.5 still shows a purpose phrase.
        assertEquals(
            SuggestionKind.BROWSING,
            Suggestion.kindFor(spot(video = 3.4, upload = 3.3, download = 3.7, reading = 3.6)),
        )
    }

    @Test
    fun kindFor_noReportsIsNone() {
        assertEquals(SuggestionKind.NONE, Suggestion.kindFor(spot()))
    }
}
