package com.wifind.app.device

import android.content.Context
import android.os.Build
import android.telephony.SignalStrength
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.util.CarrierMatch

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
            val dataSub = dataSubscription(tm)
            val op = operatorName(tm, dataSub)
            val type = networkType(tm, dataSub)
            // SignalStrength normally arrives via a telephony callback; fall
            // back to the direct read so the card can show dBm. The call needs
            // API 28 and only yields dBm on 29+, so skip it below that.
            val strength = signal ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching { tm.signalStrength }.getOrNull()
            } else {
                null
            }
            CellularSnapshot(
                carrier = CarrierMatch.fromOperatorName(op),
                networkGen = type?.let { genOf(it) } ?: NetworkGen.UNKNOWN,
                dbm = strength?.let { extractDbm(it) },
                operatorName = op
            )
        } catch (_: Exception) {
            CellularSnapshot(Carrier.UNKNOWN, NetworkGen.UNKNOWN, null, null)
        }
    }

    /**
     * TelephonyManager bound to the subscription that currently carries data.
     * On dual-SIM phones the no-argument getters can be blank or describe the
     * other SIM, so the data subscription is read first (§7 fallback chain).
     */
    private fun dataSubscription(tm: TelephonyManager): TelephonyManager? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val subId = runCatching { SubscriptionManager.getDefaultDataSubscriptionId() }
            .getOrDefault(SubscriptionManager.INVALID_SUBSCRIPTION_ID)
        if (subId == SubscriptionManager.INVALID_SUBSCRIPTION_ID) return null
        return runCatching { tm.createForSubscriptionId(subId) }.getOrNull()
    }

    /**
     * Operator name, most specific source first: the data subscription, the
     * plain getter, then the SIM's own name. A numeric MCC/MNC (e.g. "51566"
     * for DITO on some Realme builds) is kept only when nothing readable
     * exists, and [CarrierMatch] still maps it (§7 fallback chain).
     */
    private fun operatorName(tm: TelephonyManager, dataSub: TelephonyManager?): String? {
        val candidates = listOf(
            runCatching { dataSub?.networkOperatorName }.getOrNull(),
            runCatching { tm.networkOperatorName }.getOrNull(),
            runCatching { tm.simOperatorName }.getOrNull(),
        ).mapNotNull { it?.trim()?.takeIf(String::isNotEmpty) }
        return candidates.firstOrNull { candidate -> candidate.any(Char::isLetter) }
            ?: candidates.firstOrNull()
    }

    /** Data network type, preferring the data subscription (§7). */
    @Suppress("MissingPermission") // Each call is wrapped in runCatching (see read()).
    private fun networkType(tm: TelephonyManager, dataSub: TelephonyManager?): Int? =
        runCatching {
            val fromDataSub = dataSub?.dataNetworkType ?: TelephonyManager.NETWORK_TYPE_UNKNOWN
            if (fromDataSub != TelephonyManager.NETWORK_TYPE_UNKNOWN) fromDataSub else tm.dataNetworkType
        }.getOrNull()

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
