package com.wifind.app.device

/**
 * Manual carrier / network-type entry (UI_SPEC §7 "permission denied / no
 * signal data"): what the user types when TelephonyManager cannot report the
 * value (denied READ_PHONE_STATE, dual-SIM limits, unknown operator).
 * Device-reported values always win when present; this only fills the gap.
 */
data class ManualNetworkInput(
    val carrier: String? = null,
    val networkType: String? = null,
)
