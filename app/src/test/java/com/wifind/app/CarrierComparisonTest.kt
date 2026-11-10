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
        val ratedForVideo = ConnectivityReport(ratingVideo = 4, ratingUpload = 0)
        val ratedForUpload = ConnectivityReport(ratingVideo = 0, ratingUpload = 3)
        val both = listOf(ratedForVideo, ratedForUpload)

        assertEquals(both, CarrierComparison.forPurpose(both, null))
        assertEquals(listOf(ratedForVideo), CarrierComparison.forPurpose(both, Purpose.VIDEO_CLASS))
        assertEquals(listOf(ratedForUpload), CarrierComparison.forPurpose(both, Purpose.UPLOADING))
        assertTrue(CarrierComparison.forPurpose(both, Purpose.READING).isEmpty())
    }

    @Test
    fun bestSpeedCarrier_afterPurposeFilter_picksTheRatedSubset() {
        // Globe is faster overall but did not rate Video, so under the Video
        // chip Smart wins — this is what §9.6 asks the chips to do.
        val globe = ConnectivityReport(
            carrier = Carrier.GLOBE,
            downloadMbps = 30.0,
            ratingVideo = 0,
            ratingUpload = 5,
        )
        val smart = ConnectivityReport(
            carrier = Carrier.SMART,
            downloadMbps = 10.0,
            ratingVideo = 5,
            ratingUpload = 5,
        )
        val videoReports = CarrierComparison.forPurpose(listOf(globe, smart), Purpose.VIDEO_CLASS)
        assertEquals(Carrier.SMART, CarrierComparison.bestSpeedCarrier(videoReports))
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
