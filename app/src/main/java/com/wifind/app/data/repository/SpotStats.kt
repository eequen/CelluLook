package com.wifind.app.data.repository

import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot

/** A spot together with everything the screens show about it, computed from its reports. */
data class SpotSummary(
    val spot: Spot,
    val reports: List<ConnectivityReport>,
    /** Average star rating per task, only for tasks someone has rated. */
    val avgByPurpose: Map<Purpose, Double>,
) {
    val reportCount: Int get() = reports.size

    /** Rating shown on a spot = average of its task averages (UI_SPEC §8). */
    val overall: Double? = avgByPurpose.values.takeIf { it.isNotEmpty() }?.average()

    /** The task with the highest average, shown as "Best for …". */
    val bestPurpose: Purpose? = avgByPurpose.maxByOrNull { it.value }?.key

    /** Newest report, used for the metrics on the map card and "Tested … ago". */
    val latest: ConnectivityReport? = reports.maxByOrNull { it.createdEpochMs }

    val lastTestedEpochMs: Long get() = latest?.createdEpochMs ?: 0L

    /** Rating for a task filter; null filter = overall rating. */
    fun ratingFor(purpose: Purpose?): Double? = if (purpose == null) overall else avgByPurpose[purpose]
}

/** Averages for one carrier at one spot (one column of the Compare table). */
data class CarrierStats(
    val carrier: Carrier,
    val reportCount: Int,
    val avgDownloadMbps: Double?,
    val avgLatencyMs: Double?,
    val avgSignalDbm: Double?,
    /** Average star rating for the selected task (or all tasks when none is selected). */
    val avgRating: Double?,
)

/** Pure functions, so they can be unit-tested without Firebase. */
object SpotStats {

    fun summarize(spot: Spot, reports: List<ConnectivityReport>): SpotSummary {
        val avg = Purpose.entries.mapNotNull { p ->
            val stars = reports.map { it.rating(p) }.filter { it in 1..5 }
            if (stars.isEmpty()) null else p to stars.average()
        }.toMap()
        return SpotSummary(spot, reports, avg)
    }

    fun summarizeAll(spots: List<Spot>, reports: List<ConnectivityReport>): List<SpotSummary> {
        val bySpot = reports.groupBy { it.spotId }
        return spots.map { summarize(it, bySpot[it.id].orEmpty()) }
    }

    /**
     * Recommended spots: rated spots, highest rating first; ties go to the
     * spot with the newest test.
     */
    fun recommended(summaries: List<SpotSummary>): List<SpotSummary> =
        summaries.filter { it.overall != null }
            .sortedWith(
                compareByDescending<SpotSummary> { it.overall }
                    .thenByDescending { it.lastTestedEpochMs }
            )

    /**
     * One [CarrierStats] per mobile carrier (Globe, Smart, DITO). Only tests
     * that ran on mobile data count. With a [purpose], only tests where the
     * student rated that task count.
     */
    fun carrierStats(reports: List<ConnectivityReport>, purpose: Purpose?): List<CarrierStats> {
        val relevant = reports.filter { r -> purpose == null || r.rating(purpose) in 1..5 }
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

    /**
     * Best carrier: with a task selected, the highest average rating for it;
     * otherwise the fastest average download. Null when no carrier has data.
     */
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