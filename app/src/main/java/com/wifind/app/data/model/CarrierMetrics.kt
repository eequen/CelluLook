package com.wifind.app.data.model

/**
 * Per-carrier averages shown in the Compare table (UI_SPEC §5.3): signal in
 * dBm, download in Mbps, latency in ms. A null field means the spot has no
 * data for that metric, and the cell shows "-" (§5.3, §7: never a fake
 * number).
 */
data class CarrierMetrics(
    val signalDbm: Int? = null,
    val downloadMbps: Double? = null,
    val latencyMs: Long? = null,
)
