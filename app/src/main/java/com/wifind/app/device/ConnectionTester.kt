package com.wifind.app.device

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Transport
import java.util.Locale

data class TestResult(val report: ConnectivityReport) {

    val carrierLabel: String
        get() = when (report.transport) {
            Transport.WIFI -> "Wi-Fi" + (report.wifiSsid?.let { " · $it" } ?: "")
            else -> {
                val name = if (report.carrier == Carrier.UNKNOWN) "Unknown carrier" else report.carrier.label
                val gen = report.networkGen.label
                if (gen.isBlank()) name else "$name · $gen"
            }
        }

    val downloadLabel: String
        get() = report.downloadMbps?.let { String.format(Locale.US, "%.1f Mbps", it) } ?: "-"

    val latencyLabel: String
        get() = report.latencyMs?.let { "$it ms" } ?: "-"

    val signalLabel: String
        get() = report.signalDbm?.let { "$it dBm" } ?: "-"

    val speedFailed: Boolean get() = report.downloadMbps == null && report.latencyMs == null
}

data class ConnectionStatus(
    val transport: Transport,
    val headline: String,
    val details: String,
)

class ConnectionTester(private val context: Context) {

    private val wifi = WifiReader(context)
    private val cellular = CellularReader(context)
    private val speed = SpeedTestRunner()

    fun currentTransport(): Transport {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val net = cm.activeNetwork ?: return Transport.OFFLINE
            val caps = cm.getNetworkCapabilities(net) ?: return Transport.UNKNOWN
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> Transport.WIFI
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> Transport.CELLULAR
                else -> Transport.UNKNOWN
            }
        } catch (_: Exception) {
            Transport.UNKNOWN
        }
    }

    fun status(transport: Transport): ConnectionStatus = when (transport) {
        Transport.WIFI -> {
            val w = wifi.read()
            val parts = listOfNotNull(w.ssid, w.rssiDbm?.let { "$it dBm" })
            ConnectionStatus(
                transport,
                "Wi-Fi connected",
                parts.joinToString(" · ").ifBlank { "Network details appear here" },
            )
        }
        Transport.CELLULAR -> {
            val c = cellular.read()
            val name = if (c.carrier == Carrier.UNKNOWN) c.operatorName else c.carrier.label
            val parts = listOfNotNull(name, c.networkGen.label.ifBlank { null }, c.dbm?.let { "$it dBm" })
            ConnectionStatus(
                transport,
                "Mobile data connected",
                parts.joinToString(" · ").ifBlank { "Network details appear here" },
            )
        }
        Transport.OFFLINE -> ConnectionStatus(
            transport,
            "You're offline",
            "Connect to Wi-Fi or mobile data to test",
        )
        Transport.UNKNOWN -> ConnectionStatus(transport, "Connected", "Network details appear here")
    }

    suspend fun run(): TestResult {
        val transport = currentTransport()
        val w = if (transport == Transport.WIFI) wifi.read() else null
        val c = cellular.read()
        val s = if (transport == Transport.OFFLINE) SpeedResult(null, null) else speed.run()
        val report = ConnectivityReport(
            wifiSsid = w?.ssid,
            wifiBssid = w?.bssid,
            wifiRssiDbm = w?.rssiDbm,
            carrier = if (transport == Transport.WIFI) Carrier.WIFI else c.carrier,
            networkGen = if (transport == Transport.WIFI) NetworkGen.WIFI else c.networkGen,
            cellDbm = if (transport == Transport.WIFI) null else c.dbm,
            transport = transport,
            downloadMbps = s.downloadMbps,
            latencyMs = s.latencyMs,
            createdEpochMs = System.currentTimeMillis(),
        )
        return TestResult(report)
    }
}