package com.wifind.app.data.repository

import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.ConnectivityReport
import org.junit.Assert.assertEquals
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
}
