package com.wifind.app.device

/**
 * Latest Wi-Fi + cellular readings shown by the connection card (UI_SPEC
 * §5.1) and the rate-step snapshot. Both halves are always present; fields
 * inside are null when the device or a denied permission withholds them.
 */
data class DeviceDetails(
    val wifi: WifiSnapshot,
    val cellular: CellularSnapshot,
)
