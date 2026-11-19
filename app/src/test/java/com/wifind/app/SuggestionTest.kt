package com.wifind.app.util

import com.wifind.app.data.model.Spot
import org.junit.Assert.assertEquals
import org.junit.Test

class SuggestionTest {

    private fun spot(
        streaming: Double = 0.0,
        online: Double = 0.0,
        upload: Double = 0.0,
        download: Double = 0.0,
        browsing: Double = 0.0,
    ) = Spot(
        avgStreaming = streaming,
        avgOnlineClasses = online,
        avgUpload = upload,
        avgDownload = download,
        avgBrowsing = browsing,
    )

    @Test
    fun kindFor_bestPurposePicksTheWording() {
        assertEquals(SuggestionKind.STUDYING, Suggestion.kindFor(spot(online = 4.4, upload = 4.4, download = 4.5, browsing = 4.7)))
        assertEquals(SuggestionKind.MEETINGS, Suggestion.kindFor(spot(online = 4.5, upload = 4.1, download = 4.2, browsing = 4.0)))
        assertEquals(SuggestionKind.UPLOADS, Suggestion.kindFor(spot(online = 3.6, upload = 4.4, download = 3.8, browsing = 4.0)))
        assertEquals(SuggestionKind.BROWSING, Suggestion.kindFor(spot(online = 3.6, upload = 3.7, download = 4.1, browsing = 3.8)))
        assertEquals(SuggestionKind.STREAMING, Suggestion.kindFor(spot(streaming = 4.8, online = 4.0, upload = 4.1, download = 4.2, browsing = 4.3)))
    }

    @Test
    fun kindFor_lowRatingGetsBasicTasks() {
        // Mockup: Albert Einstein Building at 3.2 reads "Basic tasks recommended".
        assertEquals(
            SuggestionKind.BASIC,
            Suggestion.kindFor(spot(online = 3.1, upload = 3.0, download = 3.4, browsing = 3.3)),
        )
    }

    @Test
    fun kindFor_exactlyThresholdIsNotBasic() {
        // Mockup: RGR Building at 3.5 still shows a purpose phrase.
        assertEquals(
            SuggestionKind.BROWSING,
            Suggestion.kindFor(spot(online = 3.4, upload = 3.3, download = 3.7, browsing = 3.6)),
        )
    }

    @Test
    fun kindFor_noReportsIsNone() {
        assertEquals(SuggestionKind.NONE, Suggestion.kindFor(spot()))
    }
}
