package com.wifind.app.util

import com.wifind.app.R
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.device.CellularSnapshot
import com.wifind.app.device.ManualNetworkInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionFormatTest {

    @Test
    fun detailLine_joinsNonBlankPartsWithABullet() {
        assertEquals(
            "CampusNet • -62 dBm",
            ConnectionFormat.detailLine(listOf("CampusNet", null, "-62 dBm")),
        )
        assertEquals("Globe • 4G", ConnectionFormat.detailLine(listOf("Globe", "", "4G")))
        assertEquals("", ConnectionFormat.detailLine(listOf(null, "  ")))
    }

    @Test
    fun mbps_formatsOneDecimalOrNull() {
        assertEquals("24.8", ConnectionFormat.mbps(24.84))
        assertEquals("5.0", ConnectionFormat.mbps(5.0))
        assertNull(ConnectionFormat.mbps(null))
    }

    @Test
    fun manualText_trimsAndTreatsBlankAsMissing() {
        assertEquals("Globe", ConnectionFormat.manualText("  Globe "))
        assertNull(ConnectionFormat.manualText("   "))
        assertNull(ConnectionFormat.manualText(null))
    }

    @Test
    fun carrierLine_deviceWinsThenRawOperatorThenManual() {
        val manual = ManualNetworkInput(carrier = "TypedCarrier", networkType = "LTE")
        val unknownWithOperator = CellularSnapshot(Carrier.UNKNOWN, NetworkGen.G4, null, "WeirdTel")
        val unknownAlone = CellularSnapshot(Carrier.UNKNOWN, NetworkGen.UNKNOWN, null, null)

        // Device-reported enum beats everything (§7: manual fills the gap only).
        assertEquals("Globe", ConnectionFormat.carrierLine("Globe", unknownAlone, manual))
        // Raw operator name beats the manual entry.
        assertEquals("WeirdTel", ConnectionFormat.carrierLine(null, unknownWithOperator, manual))
        // Manual entry is the last resort.
        assertEquals("TypedCarrier", ConnectionFormat.carrierLine(null, unknownAlone, manual))
        assertNull(ConnectionFormat.carrierLine(null, null, ManualNetworkInput()))
    }

    @Test
    fun networkTypeLine_deviceWinsThenManual() {
        val manual = ManualNetworkInput(carrier = "Globe", networkType = "5G")
        assertEquals("4G", ConnectionFormat.networkTypeLine("4G", manual))
        assertEquals("5G", ConnectionFormat.networkTypeLine(null, manual))
        assertNull(ConnectionFormat.networkTypeLine(null, ManualNetworkInput()))
    }

    @Test
    fun needsManualCellularInput_offeredOnlyWhenDeviceCannotReport() {
        assertFalse(
            ConnectionFormat.needsManualCellularInput(
                CellularSnapshot(Carrier.GLOBE, NetworkGen.G4, -98, "Globe"),
            ),
        )
        // Carrier unknown with no operator name to fall back on.
        assertTrue(
            ConnectionFormat.needsManualCellularInput(
                CellularSnapshot(Carrier.UNKNOWN, NetworkGen.G4, null, null),
            ),
        )
        // Raw operator name covers the carrier; generation is known.
        assertFalse(
            ConnectionFormat.needsManualCellularInput(
                CellularSnapshot(Carrier.UNKNOWN, NetworkGen.G4, null, "WeirdTel"),
            ),
        )
        // Generation unknown needs the manual entry even with a known carrier.
        assertTrue(
            ConnectionFormat.needsManualCellularInput(
                CellularSnapshot(Carrier.GLOBE, NetworkGen.UNKNOWN, null, "Globe"),
            ),
        )
    }

    @Test
    fun displayResources_mapKnownValuesOnly() {
        assertEquals(R.string.carrier_globe, ConnectionFormat.carrierRes(Carrier.GLOBE))
        assertEquals(R.string.carrier_dito, ConnectionFormat.carrierRes(Carrier.DITO))
        assertNull(ConnectionFormat.carrierRes(Carrier.UNKNOWN))

        assertEquals(R.string.net_gen_4g, ConnectionFormat.genRes(NetworkGen.G4))
        assertEquals(R.string.net_gen_5g, ConnectionFormat.genRes(NetworkGen.G5))
        assertNull(ConnectionFormat.genRes(NetworkGen.UNKNOWN))
    }
}
