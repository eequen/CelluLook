package com.wifind.app

import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Transport
import com.wifind.app.device.CellularSnapshot
import com.wifind.app.util.CarrierMatch
import org.junit.Assert.assertEquals
import org.junit.Test

/** §7 carrier fallback chain: device name, raw operator spellings, manual entry. */
class CarrierMatchTest {

    @Test
    fun deviceOperatorSpellings_mapToCampusCarriers() {
        assertEquals(Carrier.GLOBE, CarrierMatch.fromOperatorName("Globe Telecom"))
        assertEquals(Carrier.GLOBE, CarrierMatch.fromOperatorName("GLOBE"))
        assertEquals(Carrier.GLOBE, CarrierMatch.fromOperatorName("TM"))
        assertEquals(Carrier.SMART, CarrierMatch.fromOperatorName("Smart Communications"))
        assertEquals(Carrier.SMART, CarrierMatch.fromOperatorName("SMART"))
        assertEquals(Carrier.SMART, CarrierMatch.fromOperatorName("TNT"))
        assertEquals(Carrier.SMART, CarrierMatch.fromOperatorName("Sun Cellular"))
        assertEquals(Carrier.DITO, CarrierMatch.fromOperatorName("DITO Telecommunity"))
        assertEquals(Carrier.DITO, CarrierMatch.fromOperatorName("dito"))
    }

    @Test
    fun numericMccMncCodes_mapToCampusCarriers() {
        // Some phones report the MCC/MNC instead of the name ("51566" = DITO).
        assertEquals(Carrier.DITO, CarrierMatch.fromOperatorName("51566"))
        assertEquals(Carrier.SMART, CarrierMatch.fromOperatorName("51503"))
        assertEquals(Carrier.SMART, CarrierMatch.fromOperatorName("51505"))
        assertEquals(Carrier.GLOBE, CarrierMatch.fromOperatorName("51502"))
        assertEquals(Carrier.GLOBE, CarrierMatch.fromOperatorName("51501"))
        assertEquals(Carrier.UNKNOWN, CarrierMatch.fromOperatorName("51599"))
    }

    @Test
    fun unknownOrBlankOperator_staysUnknown() {        assertEquals(Carrier.UNKNOWN, CarrierMatch.fromOperatorName(null))
        assertEquals(Carrier.UNKNOWN, CarrierMatch.fromOperatorName("   "))
        assertEquals(Carrier.UNKNOWN, CarrierMatch.fromOperatorName("Nowhere Mobile"))
    }

    @Test
    fun reportCarrier_wifiAlwaysGetsWifi() {
        val cellular = cellular(Carrier.DITO)
        assertEquals(Carrier.WIFI, CarrierMatch.forReport(Transport.WIFI, cellular, "Globe"))
    }

    @Test
    fun reportCarrier_prefersDeviceValueOverManualText() {
        val cellular = cellular(Carrier.SMART)
        assertEquals(Carrier.SMART, CarrierMatch.forReport(Transport.CELLULAR, cellular, "DITO"))
    }

    @Test
    fun reportCarrier_fallsBackToManualTextWhenDeviceIsUnknown() {
        assertEquals(
            Carrier.DITO,
            CarrierMatch.forReport(Transport.CELLULAR, cellular(Carrier.UNKNOWN), "DITO Telecommunity"),
        )
        assertEquals(
            Carrier.GLOBE,
            CarrierMatch.forReport(Transport.CELLULAR, null, " TM "),
        )
    }

    @Test
    fun reportCarrier_staysUnknownWithoutAnySource() {
        assertEquals(Carrier.UNKNOWN, CarrierMatch.forReport(Transport.CELLULAR, null, null))
        assertEquals(
            Carrier.UNKNOWN,
            CarrierMatch.forReport(Transport.CELLULAR, cellular(Carrier.UNKNOWN), "   "),
        )
    }

    private fun cellular(carrier: Carrier) =
        CellularSnapshot(carrier = carrier, networkGen = NetworkGen.G4, dbm = -100, operatorName = null)
}
