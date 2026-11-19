package com.wifind.app.data.repository

import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.Purpose
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CarrierComparisonTest {
    @Test
    fun bestCarrier_picksHighestAvgDownload() {
        val reports = listOf(
            ConnectivityReport(carrier = Carrier.GLOBE, downloadMbps = 5.0),
            ConnectivityReport(carrier = Carrier.SMART, downloadMbps = 20.0),
            ConnectivityReport(carrier = Carrier.SMART, downloadMbps = 22.0)
        )
        assertEquals(Carrier.SMART, CarrierComparison.bestCarrier(reports))
    }

    @Test
    fun bestSpeedCarrier_requiresSpeedDataAndCampusCarrier() {
        // No speed test anywhere: no winner is claimed (§7: no fake numbers).
        assertNull(
            CarrierComparison.bestSpeedCarrier(
                listOf(ConnectivityReport(carrier = Carrier.SMART, cellDbm = -70))
            )
        )
        // Wi-Fi is not one of the compared campus carriers (AGENTS.md).
        assertNull(
            CarrierComparison.bestSpeedCarrier(
                listOf(ConnectivityReport(carrier = Carrier.WIFI, downloadMbps = 99.0))
            )
        )
        val mixed = listOf(
            ConnectivityReport(carrier = Carrier.GLOBE, downloadMbps = 5.0),
            ConnectivityReport(carrier = Carrier.SMART, downloadMbps = 20.0),
            ConnectivityReport(carrier = Carrier.DITO, downloadMbps = 12.0)
        )
        assertEquals(Carrier.SMART, CarrierComparison.bestSpeedCarrier(mixed))
    }

    @Test
    fun forPurpose_keepsOnlyReportsWithARatingForThatPurpose() {
        val ratedForStreaming = ConnectivityReport(ratingStreaming = 4, ratingUpload = 0)
        val ratedForUpload = ConnectivityReport(ratingStreaming = 0, ratingUpload = 3)
        val both = listOf(ratedForStreaming, ratedForUpload)

        assertEquals(both, CarrierComparison.forPurpose(both, null))
        assertEquals(listOf(ratedForStreaming), CarrierComparison.forPurpose(both, Purpose.STREAMING_MEDIA))
        assertEquals(listOf(ratedForUpload), CarrierComparison.forPurpose(both, Purpose.UPLOADING))
        assertTrue(CarrierComparison.forPurpose(both, Purpose.LIGHT_BROWSING).isEmpty())
    }

    @Test
    fun bestSpeedCarrier_afterPurposeFilter_picksTheRatedSubset() {
        // Globe is faster overall but did not rate Streaming, so under the
        // Streaming chip Smart wins — this is what §9.6 asks the chips to do.
        val globe = ConnectivityReport(
            carrier = Carrier.GLOBE,
            downloadMbps = 30.0,
            ratingStreaming = 0,
            ratingUpload = 5,
        )
        val smart = ConnectivityReport(
            carrier = Carrier.SMART,
            downloadMbps = 10.0,
            ratingStreaming = 5,
            ratingUpload = 5,
        )
        val streamingReports = CarrierComparison.forPurpose(listOf(globe, smart), Purpose.STREAMING_MEDIA)
        assertEquals(Carrier.SMART, CarrierComparison.bestSpeedCarrier(streamingReports))
    }

    @Test
    fun metricsByCarrier_averagesSignalDownloadAndLatency() {
        val reports = listOf(
            ConnectivityReport(carrier = Carrier.GLOBE, cellDbm = -60, downloadMbps = 26.0, latencyMs = 24),
            ConnectivityReport(carrier = Carrier.GLOBE, cellDbm = -64, downloadMbps = 23.6, latencyMs = 32),
            ConnectivityReport(carrier = Carrier.SMART, cellDbm = -68, downloadMbps = 19.4, latencyMs = 34),
        )
        val metrics = CarrierComparison.metricsByCarrier(reports)

        assertEquals(setOf(Carrier.GLOBE, Carrier.SMART), metrics.keys)
        val globe = metrics.getValue(Carrier.GLOBE)
        assertEquals(-62, globe.signalDbm)
        assertEquals(24.8, globe.downloadMbps!!, 0.001)
        assertEquals(28L, globe.latencyMs)
        assertEquals(-68, metrics.getValue(Carrier.SMART).signalDbm)
    }

    @Test
    fun metricsByCarrier_missingFieldsStayNullAndEmptyCarriersAreOmitted() {
        // Signal only: download and latency stay null so the cells show "-".
        val partial = CarrierComparison.metricsByCarrier(
            listOf(ConnectivityReport(carrier = Carrier.DITO, cellDbm = -75))
        )
        val dito = partial.getValue(Carrier.DITO)
        assertEquals(-75, dito.signalDbm)
        assertNull(dito.downloadMbps)
        assertNull(dito.latencyMs)

        // A report with no data at all, and Wi-Fi reports, add no column.
        val empty = CarrierComparison.metricsByCarrier(
            listOf(
                ConnectivityReport(carrier = Carrier.GLOBE),
                ConnectivityReport(carrier = Carrier.WIFI, cellDbm = -50, downloadMbps = 30.0),
            )
        )
        assertTrue(empty.isEmpty())
    }
}
