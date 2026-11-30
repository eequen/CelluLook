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

    fun summarize(spot: Spot, reports: List<ConnectivityReport>): SpotSummary {
        val avg = Purpose.entries.mapNotNull { p ->
            val stars = reports.map { it.rating(p) }.filter { it in 1..5 }
            if (stars.isEmpty()) null else p to stars.average()
        }.toMap()
        return SpotSummary(spot, reports, avg)
    }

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

    /** Recommended spots filtered by carrier (null = all carriers). */
    fun recommendedByCarrier(
        summaries: List<SpotSummary>,
        carrier: Carrier?,
        reports: List<ConnectivityReport>,
    ): List<SpotSummary> {
        val filteredSummaries = summaries.filter { it.overall != null }
        if (carrier == null) return filteredSummaries.sortedWith(
            compareByDescending<SpotSummary> { it.overall }
                .thenByDescending { it.lastTestedEpochMs }
        )
        // Filter spots that have at least one report from this carrier (mobile only)
        val mobileReports = reports.filter { it.transport != Transport.WIFI }
        val spotIdsWithCarrier = mobileReports.filter { it.carrier == carrier }.map { it.spotId }.toSet()
        return filteredSummaries.filter { it.spot.id in spotIdsWithCarrier }.sortedWith(
            compareByDescending<SpotSummary> { it.overall }
                .thenByDescending { it.lastTestedEpochMs }
        )
    }

    fun carrierStats(reports: List<ConnectivityReport>, purpose: Purpose?): List<CarrierStats> {
        // Exclude Wi-Fi tests from carrier comparison (CelluLook: mobile data only)
        val mobileReports = reports.filter { it.transport != Transport.WIFI }
        val relevant = mobileReports.filter { r -> purpose == null || r.rating(purpose) in 1..5 }
        return Carrier.MOBILE.map { carrier ->
            val list = relevant.filter { it.carrier == carrier }
            val ratings = list.flatMap { r ->
                if (purpose != null) listOf(r.rating(purpose))
                else Purpose.entries.map { r.rating(it) }
            }.filter { it in 1..5 }
            CarrierStats(
                carrier = carrier,
                reportCount = list.size,
                avgDownloadMbps = list.mapNotNull { it.downloadMbps }.averageOrNull(),
                avgLatencyMs = list.mapNotNull { it.latencyMs?.toDouble() }.averageOrNull(),
                avgSignalDbm = list.mapNotNull { it.cellDbm?.toDouble() }.averageOrNull(),
                avgRating = ratings.map { it.toDouble() }.averageOrNull(),
            )
        }
    }

    fun bestCarrier(stats: List<CarrierStats>, purpose: Purpose?): Carrier? {
        val withData = stats.filter { it.reportCount > 0 }
        if (withData.isEmpty()) return null
        val byRating = withData.filter { it.avgRating != null }.maxByOrNull { it.avgRating!! }
        val bySpeed = withData.filter { it.avgDownloadMbps != null }.maxByOrNull { it.avgDownloadMbps!! }
        return if (purpose != null) (byRating ?: bySpeed)?.carrier
        else (bySpeed ?: byRating)?.carrier
    }

    private fun List<Double>.averageOrNull(): Double? = if (isEmpty()) null else average()
}