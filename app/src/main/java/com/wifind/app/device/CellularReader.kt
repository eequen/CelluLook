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
            val op = tm.networkOperatorName?.ifBlank { null }
            CellularSnapshot(
                carrier = matchCarrier(op),
                networkGen = genOf(tm.dataNetworkType),
                dbm = signal?.let { extractDbm(it) },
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
