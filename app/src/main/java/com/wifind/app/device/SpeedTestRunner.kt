package com.wifind.app.device

import com.wifind.app.util.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import kotlin.system.measureTimeMillis

data class SpeedResult(val downloadMbps: Double?, val latencyMs: Long?)

class SpeedTestRunner(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build(),
    private val testUrl: String = "https://speed.cloudflare.com/__down?bytes=${Constants.SPEED_TEST_BYTES}",
    private val pingUrl: String = "https://speed.cloudflare.com/__down?bytes=0",
) {
    suspend fun run(): SpeedResult = withContext(Dispatchers.IO) {
        var latency: Long? = null
        var mbps: Double? = null
        try {
            val ping = Request.Builder().url(pingUrl).build()
            client.newCall(ping).execute().close()
            latency = measureTimeMillis { client.newCall(ping).execute().close() }

            var bytes = 0L
            val elapsed = measureTimeMillis {
                client.newCall(Request.Builder().url(testUrl).build()).execute().use { resp ->
                    val stream = resp.body?.byteStream() ?: return@use
                    val buf = ByteArray(16 * 1024)
                    while (true) {
                        val n = stream.read(buf)
                        if (n <= 0) break
                        bytes += n
                    }
                }
            }
            if (elapsed > 0 && bytes > 0) {
                mbps = (bytes * 8.0 / 1_000_000.0) / (elapsed / 1000.0)
            }
        } catch (_: Exception) {
        }
        SpeedResult(mbps, latency)
    }
}