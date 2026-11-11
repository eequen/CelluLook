package com.wifind.app.device

import android.content.Context
import android.os.Build
import android.telephony.SignalStrength
import android.telephony.TelephonyManager
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen

/** Day 2: carrier + network type + signal via TelephonyManager (Spec §7). */
data class CellularSnapshot(
    val carrier: Carrier,
    val networkGen: NetworkGen,
    val dbm: Int?,
    val operatorName: String?
)

class CellularReader(private val context: Context) {

    @Suppress("MissingPermission")
    fun read(signal: SignalStrength? = null): CellularSnapshot {
        return try {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            // Each permission-sensitive read degrades on its own: without
            // READ_PHONE_STATE the carrier still shows and the rest falls
            // back to manual input (UI_SPEC §7).
            val op = runCatching { tm.networkOperatorName?.ifBlank { null } }.getOrNull()
            val type = runCatching { tm.dataNetworkType }.getOrNull()
            // SignalStrength normally arrives via a telephony callback; fall
            // back to the direct read so the card can show dBm. The call needs
            // API 28 and only yields dBm on 29+, so skip it below that.
            val strength = signal ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching { tm.signalStrength }.getOrNull()
            } else {
                null
            }
            CellularSnapshot(
                carrier = matchCarrier(op),
                networkGen = type?.let { genOf(it) } ?: NetworkGen.UNKNOWN,
                dbm = strength?.let { extractDbm(it) },
                operatorName = op
            )
        } catch (_: Exception) {
            CellularSnapshot(Carrier.UNKNOWN, NetworkGen.UNKNOWN, null, null)
        }
    }

    private fun matchCarrier(operatorName: String?): Carrier {
        val n = operatorName?.lowercase().orEmpty()
        return when {
            "globe" in n || "tm" == n -> Carrier.GLOBE
            "smart" in n || "tnt" in n || "sun" in n -> Carrier.SMART
            "dito" in n -> Carrier.DITO
            else -> Carrier.UNKNOWN
        }
    }

    private fun genOf(type: Int): NetworkGen = when (type) {
        TelephonyManager.NETWORK_TYPE_GPRS,
        TelephonyManager.NETWORK_TYPE_EDGE,
        TelephonyManager.NETWORK_TYPE_GSM -> NetworkGen.G2
        TelephonyManager.NETWORK_TYPE_UMTS,
        TelephonyManager.NETWORK_TYPE_HSDPA,
        TelephonyManager.NETWORK_TYPE_HSUPA,
        TelephonyManager.NETWORK_TYPE_HSPA,
        TelephonyManager.NETWORK_TYPE_HSPAP -> NetworkGen.G3
        TelephonyManager.NETWORK_TYPE_LTE -> NetworkGen.G4
        TelephonyManager.NETWORK_TYPE_NR -> NetworkGen.G5
        else -> if (Build.VERSION.SDK_INT >= 29 && type == TelephonyManager.NETWORK_TYPE_NR) NetworkGen.G5
        else NetworkGen.UNKNOWN
    }

    /**
     * dBm from [SignalStrength.cellSignalStrengths] (API 29+).
     * Returns null below Android 10: no public API exposes dBm there, so callers
     * use the manual-input fallback (AGENTS.md "manual input fallback" rule).
     */
    private fun extractDbm(signal: SignalStrength): Int? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            signal.cellSignalStrengths.maxOfOrNull { it.dbm }.takeIf { it != Int.MAX_VALUE }
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}
