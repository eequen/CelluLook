package com.wifind.app.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Transport
import com.wifind.app.device.CellularReader
import com.wifind.app.device.CellularSnapshot
import com.wifind.app.device.DeviceDetails
import com.wifind.app.device.ManualNetworkInput
import com.wifind.app.device.WifiReader
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.CarrierMatch
import com.wifind.app.util.ConnectionFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Shared pieces of the connection UI (step 6): the one-off device read for
 * the Home card and the rate-step snapshot, the localized carrier and
 * generation names (Compare reuses them), and the §5.1 detail line —
 * "SSID or carrier, network type, and signal strength when available".
 * Missing values simply drop out of the line; nothing is ever faked (§8).
 */

/** Reads Wi-Fi + cellular off the main thread; null until the first read lands. */
@Composable
fun rememberDeviceDetails(
    wifiReader: WifiReader,
    cellularReader: CellularReader,
    key1: Any?,
    key2: Any? = null,
): DeviceDetails? = produceState<DeviceDetails?>(initialValue = null, key1 = key1, key2 = key2) {
    value = withContext(Dispatchers.IO) {
        DeviceDetails(wifi = wifiReader.read(), cellular = cellularReader.read())
    }
}.value

/** Localized carrier name (Compare table + connection UI). */
@Composable
fun carrierName(carrier: Carrier): String =
    ConnectionFormat.carrierRes(carrier)?.let { stringResource(it) }
        ?: stringResource(R.string.carrier_unknown)

/** Localized network generation ("4G".."5G"), null when the device reported none. */
@Composable
fun networkGenName(networkGen: NetworkGen): String? =
    ConnectionFormat.genRes(networkGen)?.let { stringResource(it) }

/**
 * Carrier + network-type parts for cellular (§5.1 detail line, §9.2 sheet
 * row), with the §7 fallbacks: device name, raw operator, manual entry.
 */
@Composable
fun carrierTypeParts(details: DeviceDetails?, manual: ManualNetworkInput): List<String?> {
    val cellular = details?.cellular
    return listOf(
        ConnectionFormat.carrierLine(
            deviceName = deviceCarrierName(cellular),
            cellular = cellular,
            manual = manual,
        ),
        ConnectionFormat.networkTypeLine(
            deviceName = cellular?.networkGen?.let { networkGenName(it) },
            manual = manual,
        ),
    )
}

/**
 * Localized carrier name as reported by the phone: the resolved enum first,
 * then the raw operator string (which can be a numeric MCC/MNC such as
 * "51566" for DITO on some builds).
 */
@Composable
private fun deviceCarrierName(cellular: CellularSnapshot?): String? {
    val carrier = cellular?.let {
        if (it.carrier != Carrier.UNKNOWN) it.carrier else CarrierMatch.fromOperatorName(it.operatorName)
    } ?: return null
    if (carrier == Carrier.UNKNOWN) return null
    return ConnectionFormat.carrierRes(carrier)?.let { stringResource(it) }
}

/**
 * Detail line for the active transport (§5.1): SSID + signal on Wi-Fi,
 * carrier + network type + signal on mobile data; empty when offline or
 * not yet read (the headline says so instead).
 */
@Composable
fun connectionDetailLine(
    transport: Transport,
    details: DeviceDetails?,
    manual: ManualNetworkInput,
): String = when (transport) {
    Transport.WIFI -> ConnectionFormat.detailLine(
        listOf(
            details?.wifi?.ssid,
            details?.wifi?.rssiDbm?.let { stringResource(R.string.value_dbm, it) },
        )
    )

    Transport.CELLULAR -> ConnectionFormat.detailLine(
        carrierTypeParts(details, manual) +
            listOf(details?.cellular?.dbm?.let { stringResource(R.string.value_dbm, it) })
    )

    Transport.OFFLINE, Transport.UNKNOWN -> ""
}

/** Label + value row used by the §9.2 results sheet, the Spots panels and the rate snapshot (mockup pages 2, 6, 7: same size, value bold). */
@Composable
fun MetricRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = WiFindType.cardSubtitle,
            color = WiFindPalette.ink,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
            color = WiFindPalette.ink,
        )
    }
}

/** Pre-filled manual dialog carrier: device value first, then typed (§7). */
@Composable
fun manualCarrierPrefill(details: DeviceDetails?, manual: ManualNetworkInput): String {
    val cellular = details?.cellular
    val deviceName = deviceCarrierName(cellular)
    return ConnectionFormat.carrierLine(deviceName, cellular, manual).orEmpty()
}

/** Pre-filled manual dialog network type: device value first, then typed (§7). */
@Composable
fun manualNetworkPrefill(details: DeviceDetails?, manual: ManualNetworkInput): String {
    val deviceName = details?.cellular?.networkGen?.let { gen ->
        ConnectionFormat.genRes(gen)?.let { stringResource(it) }
    }
    return ConnectionFormat.networkTypeLine(deviceName, manual).orEmpty()
}
