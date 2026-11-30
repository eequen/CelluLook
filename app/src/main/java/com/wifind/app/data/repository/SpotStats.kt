package com.wifind.app.data.repository

import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.data.model.Transport
import com.wifind.app.util.Constants

data class SpotSummary(
    val spot: Spot,
    val reports: List<ConnectivityReport>,
    val avgByPurpose: Map<Purpose, Double>,
) {
    val reportCount: Int get() = reports.size

    val overall: Double? = avgByPurpose.values.takeIf { it.isNotEmpty() }?.average()

    val bestPurpose: Purpose? = avgByPurpose.maxByOrNull { it.value }?.key

    val latest: ConnectivityReport? = reports.maxByOrNull { it.createdEpochMs }

    val lastTestedEpochMs: Long get() = latest?.createdEpochMs ?: 0L

    fun ratingFor(purpose: Purpose?): Double? = if (purpose == null) overall else avgByPurpose[purpose]
}

data class CarrierStats(
    val carrier: Carrier,
    val reportCount: Int,
    val avgDownloadMbps: Double?,
    val avgLatencyMs: Double?,
    val avgSignalDbm: Double?,
    val avgRating: Double?,
)

object SpotStats {

    /** Wi-Fi tests are stored, but only mobile data tests count toward ratings. */
    fun mobileOnly(reports: List<ConnectivityReport>): List<ConnectivityReport> =
        reports.filter { it.transport != Transport.WIFI && it.carrier != Carrier.WIFI }

    fun summarize(spot: Spot, reports: List<ConnectivityReport>): SpotSummary {
        val mobile = mobileOnly(reports)
        return SpotSummary(spot, mobile, averageByPurpose(mobile))
    }

    private fun averageByPurpose(reports: List<ConnectivityReport>): Map<Purpose, Double> =
        Purpose.entries.mapNotNull { p ->
            val stars = reports.map { it.rating(p) }.filter { it in 1..5 }
            if (stars.isEmpty()) null else p to stars.average()
        }.toMap()

    fun summarizeAll(
        spots: List<Spot>,
        reports: List<ConnectivityReport>,
        nowMs: Long = System.currentTimeMillis(),
        windowDays: Long = Constants.RATING_WINDOW_DAYS,
    ): List<SpotSummary> {
        val since = nowMs - windowDays * 24 * 60 * 60 * 1000
        val bySpot = reports.filter { it.createdEpochMs >= since }.groupBy { it.spotId }
        return spots.map { summarize(it, bySpot[it.id].orEmpty()) }
    }

    fun recommended(summaries: List<SpotSummary>): List<SpotSummary> =
        summaries.filter { it.overall != null }
            .sortedWith(
                compareByDescending<SpotSummary> { it.overall }
                    .thenByDescending { it.lastTestedEpochMs }
            )

    /**
     * Recalculates every spot using only one carrier's mobile data tests, so the
     * rating, "best for" and last-tested time all belong to that carrier.
     * A null carrier means all carriers. Spots without tests are kept.
     */
    fun forCarrier(summaries: List<SpotSummary>, carrier: Carrier?): List<SpotSummary> =
        if (carrier == null) summaries
        else summaries.map { s -> summarize(s.spot, s.reports.filter { it.carrier == carrier }) }

    /** Recommended spots for one carrier (null = all carriers), ranked by that carrier's rating. */
    fun recommendedByCarrier(summaries: List<SpotSummary>, carrier: Carrier?): List<SpotSummary> =
        recommended(forCarrier(summaries, carrier))

    fun carrierStats(reports: List<ConnectivityReport>, purpose: Purpose?): List<CarrierStats> {
        // Exclude Wi-Fi tests from carrier comparison (CelluLook: mobile data only)
        val relevant = mobileOnly(reports).filter { r -> purpose == null || r.rating(purpose) in 1..5 }
        return Carrier.MOBILE.map { carrier ->
            val list = relevant.filter { it.carrier == carrier }
            // Same formula as the spot rating, so Compare matches Home and Spots
            val byPurpose = averageByPurpose(list)
            val avgRating =
                if (purpose != null) byPurpose[purpose]
                else byPurpose.values.toList().averageOrNull()
            CarrierStats(
                carrier = carrier,
                reportCount = list.size,
                avgDownloadMbps = list.mapNotNull { it.downloadMbps }.averageOrNull(),
                avgLatencyMs = list.mapNotNull { it.latencyMs?.toDouble() }.averageOrNull(),
                avgSignalDbm = list.mapNotNull { it.cellDbm?.toDouble() }.averageOrNull(),
                avgRating = avgRating,
            )
        }
    }

    /**
     * Best carrier = highest average rating (same formula as the spot rating).
     * Speed only breaks ties, or decides when no carrier has any rating.
     * `purpose` is already applied inside the stats, so it is not needed here.
     */
    fun bestCarrier(stats: List<CarrierStats>, @Suppress("UNUSED_PARAMETER") purpose: Purpose? = null): Carrier? {
        val withData = stats.filter { it.reportCount > 0 }
        if (withData.isEmpty()) return null
        return withData.maxWithOrNull(
            compareBy<CarrierStats>({ it.avgRating ?: -1.0 }, { it.avgDownloadMbps ?: -1.0 })
        )?.carrier
    }

    private fun List<Double>.averageOrNull(): Double? = if (isEmpty()) null else average()
}