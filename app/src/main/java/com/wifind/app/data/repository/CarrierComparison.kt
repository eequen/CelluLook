package com.wifind.app.data.repository

import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.CarrierMetrics
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.Purpose
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * Carrier comparison per spot (UI_SPEC §5.3 Compare table, §9.6 purpose
 * chips): averages and best carrier per carrier. Pure functions so they can
 * be unit-tested without Firebase (AGENTS.md: best-carrier choice).
 */
object CarrierComparison {
    /** Carriers compared on the Compare screen (AGENTS.md: Globe, Smart, DITO). */
    val campusCarriers = listOf(Carrier.GLOBE, Carrier.SMART, Carrier.DITO)

    fun bestCarrier(reports: List<ConnectivityReport>): Carrier {
        if (reports.isEmpty()) return Carrier.UNKNOWN
        return reports
            .filter { it.downloadMbps != null }
            .groupBy { it.carrier }
            .maxByOrNull { (_, list) -> list.mapNotNull { it.downloadMbps }.average() }
            ?.key ?: reports.groupingBy { it.carrier }.eachCount().maxByOrNull { it.value }?.key
            ?: Carrier.UNKNOWN
    }

    /**
     * "Best-performing Carrier" on Compare (§5.3): highest average download
     * among campus carriers that ran a speed test; null when none has speed
     * data, so the card is hidden instead of claiming a winner without
     * data (§7: never a fake number).
     */
    fun bestSpeedCarrier(reports: List<ConnectivityReport>): Carrier? =
        reports
            .filter { it.carrier in campusCarriers && it.downloadMbps != null }
            .takeIf { it.isNotEmpty() }
            ?.let { bestCarrier(it) }

    fun avgDownloadByCarrier(reports: List<ConnectivityReport>): Map<Carrier, Double> =
        reports.filter { it.downloadMbps != null }
            .groupBy { it.carrier }
            .mapValues { (_, list) -> list.mapNotNull { it.downloadMbps }.average() }

    /**
     * Per-carrier averages for the Compare table (§5.3). Campus carriers
     * without data are absent from the map and their cells show "-".
     */
    fun metricsByCarrier(reports: List<ConnectivityReport>): Map<Carrier, CarrierMetrics> =
        reports
            .filter { it.carrier in campusCarriers }
            .groupBy { it.carrier }
            .mapNotNull { (carrier, list) ->
                val signals = list.mapNotNull { it.cellDbm }
                val downloads = list.mapNotNull { it.downloadMbps }
                val latencies = list.mapNotNull { it.latencyMs }
                val metrics = CarrierMetrics(
                    signalDbm = if (signals.isEmpty()) null else signals.average().roundToInt(),
                    downloadMbps = if (downloads.isEmpty()) null else downloads.average(),
                    latencyMs = if (latencies.isEmpty()) null else latencies.average().roundToLong(),
                )
                if (metrics == CarrierMetrics()) null else carrier to metrics
            }
            .toMap()

    /** Reports with a rating (>0) for [purpose]; all reports when null. */
    fun forPurpose(reports: List<ConnectivityReport>, purpose: Purpose?): List<ConnectivityReport> =
        when (purpose) {
            null -> reports
            Purpose.STREAMING_MEDIA -> reports.filter { it.ratingStreaming > 0 }
            Purpose.ONLINE_CLASSES -> reports.filter { it.ratingOnlineClasses > 0 }
            Purpose.UPLOADING -> reports.filter { it.ratingUpload > 0 }
            Purpose.DOWNLOADING -> reports.filter { it.ratingDownload > 0 }
            Purpose.LIGHT_BROWSING -> reports.filter { it.ratingBrowsing > 0 }
        }
}
