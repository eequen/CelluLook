package com.wifind.app.data.repository

import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.ConnectivityReport

/**
 * Day 5: carrier comparison per spot — best avg download per carrier.
 * Pure function so it can be unit-tested without Firebase.
 */
object CarrierComparison {
    fun bestCarrier(reports: List<ConnectivityReport>): Carrier {
        if (reports.isEmpty()) return Carrier.UNKNOWN
        return reports
            .filter { it.downloadMbps != null }
            .groupBy { it.carrier }
            .maxByOrNull { (_, list) -> list.mapNotNull { it.downloadMbps }.average() }
            ?.key ?: reports.groupingBy { it.carrier }.eachCount().maxByOrNull { it.value }?.key
            ?: Carrier.UNKNOWN
    }

    fun avgDownloadByCarrier(reports: List<ConnectivityReport>): Map<Carrier, Double> =
        reports.filter { it.downloadMbps != null }
            .groupBy { it.carrier }
            .mapValues { (_, list) -> list.mapNotNull { it.downloadMbps }.average() }
}
