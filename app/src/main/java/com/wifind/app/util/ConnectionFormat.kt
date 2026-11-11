package com.wifind.app.util

import androidx.annotation.StringRes
import com.wifind.app.R
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.device.CellularSnapshot
import com.wifind.app.device.ManualNetworkInput
import java.util.Locale

/**
 * Pure formatting and fallback rules for the connection UI (UI_SPEC §5.1
 * detail line, §7 manual-input fallback). No Android calls, so each rule is
 * unit-testable; screens add the localized units around these values.
 */
object ConnectionFormat {

    /** Joins the detail-line parts with a bullet, dropping null/blank ones. */
    fun detailLine(parts: List<String?>): String =
        parts.filterNotNull().filter { it.isNotBlank() }.joinToString(" • ")

    /** "24.8" for the `%1$s Mbps` string; null when the test gave no value. */
    fun mbps(downloadMbps: Double?): String? =
        downloadMbps?.let { "%.1f".format(Locale.US, it) }

    /** Trims user-entered manual text; blank counts as "not provided". */
    fun manualText(text: String?): String? = text?.trim()?.takeIf { it.isNotEmpty() }

    /**
     * Carrier text precedence (§7): device-reported name, then the raw
     * operator name TelephonyManager reports, then what the user typed.
     * [deviceName] is the localized enum label, null when the enum is UNKNOWN.
     */
    fun carrierLine(
        deviceName: String?,
        cellular: CellularSnapshot?,
        manual: ManualNetworkInput,
    ): String? = deviceName ?: manualText(cellular?.operatorName) ?: manualText(manual.carrier)

    /** Network type precedence (§7): device label, then what the user typed. */
    fun networkTypeLine(
        deviceName: String?,
        manual: ManualNetworkInput,
    ): String? = deviceName ?: manualText(manual.networkType)

    /**
     * Whether the card should offer manual carrier/network-type input: the
     * device cannot report one of them (§7). Stays offered after the user
     * types a value so they can edit it; hides once TelephonyManager works.
     */
    fun needsManualCellularInput(cellular: CellularSnapshot): Boolean =
        (cellular.carrier == Carrier.UNKNOWN && manualText(cellular.operatorName) == null) ||
            cellular.networkGen == NetworkGen.UNKNOWN

    /** Carrier display name resource; null when the device never reported one. */
    @StringRes
    fun carrierRes(carrier: Carrier): Int? = when (carrier) {
        Carrier.GLOBE -> R.string.carrier_globe
        Carrier.SMART -> R.string.carrier_smart
        Carrier.DITO -> R.string.carrier_dito
        Carrier.WIFI -> R.string.carrier_wifi
        Carrier.UNKNOWN -> null
    }

    /** Network generation label ("2G".."5G"); null when unknown (manual input). */
    @StringRes
    fun genRes(networkGen: NetworkGen): Int? = when (networkGen) {
        NetworkGen.G2 -> R.string.net_gen_2g
        NetworkGen.G3 -> R.string.net_gen_3g
        NetworkGen.G4 -> R.string.net_gen_4g
        NetworkGen.G5 -> R.string.net_gen_5g
        NetworkGen.WIFI -> R.string.carrier_wifi
        NetworkGen.UNKNOWN -> null
    }
}
