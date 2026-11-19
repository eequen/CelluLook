package com.wifind.app.util

import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import java.util.Locale

/** Colour tier of a spot's map pin (AGENTS_REDESIGN §3: three-level pins). */
enum class PinTier { RED, ORANGE, GREEN }

/**
 * Rating rules (UI_SPEC §8):
 * a spot's rating is the average of its purpose ratings, or the chosen
 * purpose when a chip is selected, formatted `x.x/5`; 4.0 and above is
 * green, below 4.0 is orange. A purpose average of 0 means "no data" and is
 * never shown as a number (§7: never a fake number).
 */
object Ratings {

    /** Overall average = mean of the task averages that have data. Null when the spot has no reports. */
    fun overall(spot: Spot): Double? {
        val known = listOf(
            spot.avgStreaming, spot.avgOnlineClasses, spot.avgUpload,
            spot.avgDownload, spot.avgBrowsing,
        ).filter { it > 0.0 }
        return if (known.isEmpty()) null else known.average()
    }

    /** Rating shown for the current chip: [purpose]'s average, or [overall] when null. */
    fun forPurpose(spot: Spot, purpose: Purpose?): Double? =
        if (purpose == null) overall(spot) else spot.avgFor(purpose).takeIf { it > 0.0 }

    /** Rating of 4.0 and above uses `ratingGood`, below 4.0 `ratingFair` (§8). */
    fun isGood(value: Double): Boolean = value >= 4.0

    /**
     * Map-pin tier (AGENTS_REDESIGN §3): green from 4.0, orange 3.0-3.9,
     * red below 3.0; null for an unrated spot, which draws no pin at all
     * (§13 assumption: a spot nobody rated must not claim a colour).
     */
    fun pinTier(average: Double?): PinTier? = when {
        average == null || average <= 0.0 -> null
        average >= 4.0 -> PinTier.GREEN
        average >= 3.0 -> PinTier.ORANGE
        else -> PinTier.RED
    }

    /** Formats as `x.x/5` with a dot regardless of device locale. */
    fun format(value: Double): String = String.format(Locale.US, "%.1f/5", value)

    /** Highest-rated, newest-first picks for "Recommended Spots" (§5.1); unrated spots are excluded. */
    fun topRated(spots: List<Spot>, limit: Int): List<Spot> = spots
        .filter { overall(it) != null }
        .sortedWith(
            compareByDescending<Spot> { overall(it)!! }
                .thenByDescending { it.lastTestedEpochMs }
        )
        .take(limit)
}
