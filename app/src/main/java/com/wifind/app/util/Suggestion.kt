package com.wifind.app.util

import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import kotlin.math.roundToInt

/** Which suggestion line a spot gets; mapped to strings.xml by the UI (§8). */
enum class SuggestionKind { STREAMING, MEETINGS, UPLOADS, BROWSING, STUDYING, BASIC, NONE }

/**
 * Suggestion line under a spot name (UI_SPEC §8): picked from the spot's
 * best purpose, with a "Basic tasks recommended" fallback for low ratings.
 * Wording lives in strings.xml so the team can edit it; the 3.5 threshold
 * follows the mockup where 3.2 reads "Basic tasks recommended" and 3.5 does
 * not — flagged for the team to confirm.
 */
object Suggestion {

    /** Overall average below this shows only "Basic tasks recommended". */
    const val BASIC_THRESHOLD = 3.5

    fun kindFor(spot: Spot): SuggestionKind {
        val overall = Ratings.overall(spot) ?: return SuggestionKind.NONE
        // Compare the rating as displayed (one decimal): the mockup pins RGR's
        // 3.5 just above the basic band, and plain summation of decimal
        // averages can land a hair below the threshold in IEEE floating point.
        val shown = (overall * 10).roundToInt() / 10.0
        if (shown < BASIC_THRESHOLD) return SuggestionKind.BASIC
        val best = Purpose.entries
            .filter { spot.avgFor(it) > 0.0 }
            .maxByOrNull { spot.avgFor(it) }
            ?: return SuggestionKind.NONE
        return when (best) {
            Purpose.STREAMING_MEDIA -> SuggestionKind.STREAMING
            Purpose.ONLINE_CLASSES -> SuggestionKind.MEETINGS
            Purpose.UPLOADING -> SuggestionKind.UPLOADS
            Purpose.DOWNLOADING -> SuggestionKind.BROWSING
            Purpose.LIGHT_BROWSING -> SuggestionKind.STUDYING
        }
    }
}
