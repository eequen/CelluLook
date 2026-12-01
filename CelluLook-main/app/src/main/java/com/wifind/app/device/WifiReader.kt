package com.wifind.app.device

import android.content.Context
import android.net.wifi.WifiManager

/** Day 2: Wi-Fi SSID / BSSID / RSSI via WifiManager (Spec §7). */
data class WifiSnapshot(val ssid: String?, val bssid: String?, val rssiDbm: Int?)

class WifiReader(private val context: Context) {
    @Suppress("MissingPermission")
    fun read(): WifiSnapshot {
        return try {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val info = wm.connectionInfo
            WifiSnapshot(
                ssid = info.ssid?.trim('"')?.takeIf { it != "<unknown ssid>" },
                bssid = info.bssid?.takeIf { it != "02:00:00:00:00:00" },
                rssiDbm = info.rssi.takeIf { it != -127 }
            )
        } catch (_: Exception) {
            WifiSnapshot(null, null, null)
        }
    }
}
