package com.wifind.app.device

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlin.system.measureTimeMillis

/** Day 5: small-file download speed + latency test (keeps data use low). */
data class SpeedResult(val downloadMbps: Double?, val latencyMs: Long?)

class SpeedTestRunner(
    private val client: OkHttpClient = OkHttpClient(),
    /** Small test file URL — replace with campus/CDN-hosted file. */
    private val testUrl: String = "https://speed.cloudflare.com/__down?bytes=1000000"
) {
    suspend fun run(): SpeedResult = withContext(Dispatchers.IO) {
        var latency: Long? = null
        var mbps: Double? = null
        try {
            latency = measureTimeMillis {
                client.newCall(Request.Builder().url(testUrl).head().build())
                    .execute().close()
            }
            var bytes = 0L
            val elapsed = measureTimeMillis {
                client.newCall(Request.Builder().url(testUrl).build()).execute().use { resp ->
                    val body = resp.body ?: return@withContext SpeedResult(null, latency)
                    val buf = ByteArray(8 * 1024)
                    while (true) {
                        val n = body.byteStream().read(buf)
                        if (n <= 0) break
                        bytes += n
                    }
                }
            }
            if (elapsed > 0 && bytes > 0) {
                mbps = (bytes * 8.0 / 1_000_000.0) / (elapsed / 1000.0)
            }
        } catch (_: Exception) {
            // stays null → UI shows "test failed, manual rating still allowed"
        }
        SpeedResult(mbps, latency)
    }
}
