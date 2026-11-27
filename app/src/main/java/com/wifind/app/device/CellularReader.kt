package com.wifind.app.device

import android.content.Context
import android.os.Build
import android.telephony.SignalStrength
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen

data class CellularSnapshot(
    val carrier: Carrier,
    val networkGen: NetworkGen,
    val dbm: Int?,
    val operatorName: String?
)

class CellularReader(private val context: Context) {

    @Suppress("MissingPermission")
    fun read(): CellularSnapshot {
        return try {
            val base = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val dataSub = SubscriptionManager.getDefaultDataSubscriptionId()
            val tm = if (dataSub != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
                base.createForSubscriptionId(dataSub)
            } else {
                base
            }
            val op = (tm.networkOperatorName ?: tm.simOperatorName)?.ifBlank { null }
            val gen = runCatching { genOf(tm.dataNetworkType) }.getOrDefault(NetworkGen.UNKNOWN)
            val signal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                runCatching { tm.signalStrength }.getOrNull()
            } else {
                null
            }
            CellularSnapshot(
                carrier = matchCarrier(op),
                networkGen = gen,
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
            "globe" in n || n == "tm" || "touch mobile" in n || "gomo" in n -> Carrier.GLOBE
            "smart" in n || "tnt" in n || "talk n text" in n || "sun" in n -> Carrier.SMART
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
        else -> NetworkGen.UNKNOWN
    }

    private fun extractDbm(signal: SignalStrength): Int? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            signal.cellSignalStrengths
                .map { it.dbm }
                .filter { it != Int.MAX_VALUE && it < 0 }
                .maxOrNull()
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}