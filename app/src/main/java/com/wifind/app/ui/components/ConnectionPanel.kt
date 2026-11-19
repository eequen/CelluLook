package com.wifind.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Transport
import com.wifind.app.device.CellularSnapshot
import com.wifind.app.device.DeviceDetails
import com.wifind.app.device.ManualNetworkInput
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.ConnectionFormat

/**
 * "YOUR CONNECTION" panel (AGENTS_REDESIGN §4.6): the shared blue-gray panel
 * used on Home (page 12) and under the Spots map (page 5) — headline from the
 * live transport, the detail line the device can actually report, a green
 * check only once the status is known, the §7 fallbacks (grant access /
 * enter manually), and the "Test my connection" button.
 */
@Composable
fun ConnectionPanel(
    transport: Transport,
    details: DeviceDetails?,
    manual: ManualNetworkInput,
    permissionsGranted: Boolean,
    onTest: () -> Unit,
    onEditManual: () -> Unit,
    onGrantAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    val cellular = details?.cellular
        ?: CellularSnapshot(Carrier.UNKNOWN, NetworkGen.UNKNOWN, null, null)
    val detailMissing = when (transport) {
        Transport.WIFI -> details?.wifi?.ssid == null || details?.wifi?.rssiDbm == null
        Transport.CELLULAR ->
            ConnectionFormat.needsManualCellularInput(cellular) || cellular.dbm == null
        else -> false
    }
    val showGrant = !permissionsGranted && detailMissing
    val showManual = transport == Transport.CELLULAR &&
        ConnectionFormat.needsManualCellularInput(cellular)

    Column(
        modifier
            .fillMaxWidth()
            .shadow(WiFindDimens.cardShadow, shape)
            .clip(shape)
            .background(WiFindPalette.connectionCard)
            .padding(WiFindDimens.connectionCardPadding),
    ) {
        Text(
            text = stringResource(R.string.home_your_connection),
            style = WiFindType.sectionHeading,
            color = WiFindPalette.ink,
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = when (transport) {
                    Transport.CELLULAR -> AppIcons.cellular()
                    Transport.OFFLINE -> AppIcons.wifiOff()
                    else -> AppIcons.wifi()
                },
                contentDescription = null,
                modifier = Modifier.size(WiFindDimens.connectionIconSize),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = when (transport) {
                        Transport.WIFI -> stringResource(R.string.home_conn_status_wifi)
                        Transport.CELLULAR -> stringResource(R.string.home_conn_status_mobile)
                        Transport.OFFLINE -> stringResource(R.string.home_conn_status_offline)
                        Transport.UNKNOWN -> stringResource(R.string.home_conn_status_pending)
                    },
                    style = WiFindType.sectionHeading,
                    color = WiFindPalette.ink,
                )
                val detail = connectionDetailLine(transport, details, manual)
                val detailText = when {
                    transport == Transport.UNKNOWN ->
                        stringResource(R.string.home_conn_detail_pending)
                    transport == Transport.OFFLINE -> null // the headline says it
                    detail.isNotEmpty() -> detail
                    else -> stringResource(R.string.home_conn_detail_unavailable)
                }
                if (detailText != null) {
                    Text(
                        text = detailText,
                        style = WiFindType.cardSubtitle,
                        color = WiFindPalette.ink,
                    )
                }
            }
            // Green check only for a status we have actually read (§5.1).
            if (transport == Transport.WIFI || transport == Transport.CELLULAR) {
                Image(
                    painter = AppIcons.checkCircle(),
                    contentDescription = null,
                    modifier = Modifier.size(WiFindDimens.spotIconSize),
                    colorFilter = ColorFilter.tint(WiFindPalette.ratingGood),
                )
            }
        }
        if (showGrant || showManual) {
            Spacer(Modifier.height(4.dp))
            Row {
                if (showGrant) {
                    TextButton(onClick = onGrantAccess) {
                        Text(stringResource(R.string.perm_grant), color = WiFindPalette.navy)
                    }
                }
                if (showManual) {
                    TextButton(onClick = onEditManual) {
                        Text(stringResource(R.string.manual_network_title), color = WiFindPalette.navy)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = stringResource(R.string.test_my_connection),
            onClick = onTest,
        )
    }
}

/** Signal row of the results panel: dBm of the active transport, or "-". */
@Composable
fun signalText(transport: Transport, details: DeviceDetails?): String {
    val dbm = when (transport) {
        Transport.WIFI -> details?.wifi?.rssiDbm
        Transport.CELLULAR -> details?.cellular?.dbm
        else -> null
    }
    return dbm?.let { stringResource(R.string.value_dbm, it) }
        ?: stringResource(R.string.compare_no_data)
}

/** Carrier/network row of the results panel (§9.2): name on Wi-Fi, carrier + type on mobile data. */
@Composable
fun carrierNetworkText(
    transport: Transport,
    details: DeviceDetails?,
    manual: ManualNetworkInput,
): String {
    val dash = stringResource(R.string.compare_no_data)
    return when (transport) {
        Transport.WIFI -> details?.wifi?.ssid ?: dash
        Transport.CELLULAR -> ConnectionFormat.detailLine(carrierTypeParts(details, manual))
            .ifEmpty { dash }
        else -> dash
    }
}

/** §7: explain why the permissions are asked before the system prompt. */
@Composable
fun PermissionRationaleDialog(onContinue: () -> Unit, onDismiss: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.perm_title),
                style = WiFindType.cardTitle,
                color = WiFindPalette.ink,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.perm_body),
                style = WiFindType.bodyText,
                color = WiFindPalette.ink,
            )
        },
        confirmButton = {
            TextButton(onClick = onContinue) {
                Text(stringResource(R.string.perm_continue), color = WiFindPalette.navy)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.perm_not_now), color = WiFindPalette.ink)
            }
        },
    )
}
