package com.wifind.app.device

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.wifind.app.data.model.Transport
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Basic Data Communication + Mobile IP: online status and Wi-Fi/mobile
 * transitions via ConnectivityManager.NetworkCallback (Spec §6).
 */
class NetworkMonitor(private val context: Context) {

    /** One-shot read of the active transport (speed-test pre-check, step 6). */
    fun currentTransport(): Transport {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return Transport.OFFLINE
        val caps = cm.getNetworkCapabilities(net) ?: return Transport.UNKNOWN
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> Transport.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> Transport.CELLULAR
            else -> Transport.UNKNOWN
        }
    }

    fun transportFlow(): Flow<Transport> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        trySend(currentTransport())
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { trySend(currentTransport()) }
            override fun onLost(network: Network) { trySend(currentTransport()) }
            override fun onCapabilitiesChanged(n: Network, c: NetworkCapabilities) { trySend(currentTransport()) }
        }
        cm.registerDefaultNetworkCallback(cb)
        awaitClose { cm.unregisterNetworkCallback(cb) }
    }
}
