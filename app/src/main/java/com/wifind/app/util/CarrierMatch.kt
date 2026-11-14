package com.wifind.app.util

import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.Transport
import com.wifind.app.device.CellularSnapshot
import java.util.Locale

/**
 * Maps operator names to a campus carrier (AGENTS.md: Globe, Smart, DITO).
 *
 * Devices spell the same carrier differently — "DITO Telecommunity",
 * "Globe Telecom", "SMART", "TM", "TNT", "Sun Cellular" — so matching is
 * case-insensitive and substring-based. Pure, so every spelling is
 * unit-tested (UI_SPEC §7 fallback chain: device name -> raw operator ->
 * manual entry).
 */
object CarrierMatch {

    /** PH MCC/MNC codes some phones report instead of the operator name. */
    private val mccMnc: Map<String, Carrier> = mapOf(
        "51501" to Carrier.GLOBE, // Islacom (Globe group)
        "51502" to Carrier.GLOBE, // Globe Telecom
        "51503" to Carrier.SMART, // Smart Communications
        "51505" to Carrier.SMART, // Sun Cellular (now under Smart)
        "51566" to Carrier.DITO, // DITO Telecommunity
    )

    /** Campus carrier for an operator string; [Carrier.UNKNOWN] when it names none. */
    fun fromOperatorName(operatorName: String?): Carrier {
        val name = operatorName?.trim()?.lowercase(Locale.US).orEmpty()
        if (name.isEmpty()) return Carrier.UNKNOWN
        mccMnc[name]?.let { return it }
        return when {
            "globe" in name || name == "tm" -> Carrier.GLOBE
            "smart" in name || "tnt" in name || "sun" in name -> Carrier.SMART
            "dito" in name -> Carrier.DITO
            else -> Carrier.UNKNOWN
        }
    }

    /**
     * Carrier stored on a report (§7 precedence): Wi-Fi tests are labelled
     * [Carrier.WIFI], cellular tests use the device value when the phone could
     * resolve one, and only then fall back to the typed manual carrier.
     */
    fun forReport(
        transport: Transport,
        cellular: CellularSnapshot?,
        manualCarrier: String?,
    ): Carrier = when {
        transport == Transport.WIFI -> Carrier.WIFI
        cellular != null && cellular.carrier != Carrier.UNKNOWN -> cellular.carrier
        else -> fromOperatorName(manualCarrier)
    }
}
