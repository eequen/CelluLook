package com.wifind.app.ui.screens.home

import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wifind.app.R
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Transport
import com.wifind.app.device.CellularSnapshot
import com.wifind.app.device.DeviceDetails
import com.wifind.app.device.ManualNetworkInput
import com.wifind.app.di.AppGraph
import com.wifind.app.ui.components.ErrorState
import com.wifind.app.ui.components.ManualNetworkDialog
import com.wifind.app.ui.components.MetricRow
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.SpotCard
import com.wifind.app.ui.components.SpotCardSkeleton
import com.wifind.app.ui.components.SpotPicker
import com.wifind.app.ui.components.carrierTypeParts
import com.wifind.app.ui.components.connectionDetailLine
import com.wifind.app.ui.components.manualCarrierPrefill
import com.wifind.app.ui.components.manualNetworkPrefill
import com.wifind.app.ui.components.rememberDeviceDetails
import com.wifind.app.ui.components.spotIcon
import com.wifind.app.ui.components.suggestionText
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.ui.viewmodel.HomeUiState
import com.wifind.app.ui.viewmodel.HomeViewModel
import com.wifind.app.ui.viewmodel.SpeedUiState
import com.wifind.app.util.ConnectionFormat
import com.wifind.app.util.Permissions
import com.wifind.app.util.Ratings
import com.wifind.app.util.Suggestion

/**
 * Home tab (UI_SPEC §5.1): "YOUR CONNECTION" card with the live transport
 * status from ConnectivityManager, the location dropdown, and the top-rated
 * spots. "Test my connection" runs the speed test and opens the §9.2
 * results sheet; denied permissions degrade the card to whatever the device
 * still reports and offer manual carrier/network-type input (§7).
 */
@Composable
fun HomeScreen(
    onOpenSpot: (String) -> Unit,
    onAddReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: HomeViewModel = viewModel(initializer = {
        HomeViewModel(
            repository = AppGraph.spotRepository,
            tester = AppGraph.connectionTester,
            manualInput = AppGraph.manualNetworkInput,
        )
    })
    val state by vm.uiState.collectAsStateWithLifecycle()
    val success = state as? HomeUiState.Success
    val speed by vm.speed.collectAsStateWithLifecycle()
    val manual by vm.manual.collectAsStateWithLifecycle()

    // Live transport (§5.1 headline) and a fresh Wi-Fi/cellular read per
    // transport or permission change — both read real device data (§8).
    val transport by AppGraph.networkMonitor.transportFlow()
        .collectAsStateWithLifecycle(initialValue = Transport.UNKNOWN)

    val context = LocalContext.current
    var permissionsGranted by remember {
        mutableStateOf(
            Permissions.REQUIRED.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }
    val details = rememberDeviceDetails(
        wifiReader = AppGraph.wifiReader,
        cellularReader = AppGraph.cellularReader,
        key1 = transport,
        key2 = permissionsGranted,
    )

    var showRationale by rememberSaveable { mutableStateOf(false) }
    var showResults by rememberSaveable { mutableStateOf(false) }
    var showManual by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        permissionsGranted = Permissions.REQUIRED.all { result[it] == true }
    }

    // Explain before the system prompt (AGENTS.md: clear explanation).
    LaunchedEffect(Unit) {
        if (!permissionsGranted) showRationale = true
    }

    if (showRationale) {
        PermissionRationaleDialog(
            onContinue = {
                showRationale = false
                permissionLauncher.launch(Permissions.REQUIRED)
            },
            onDismiss = { showRationale = false },
        )
    }
    if (showManual) {
        ManualNetworkDialog(
            carrier = manualCarrierPrefill(details, manual),
            networkType = manualNetworkPrefill(details, manual),
            onSave = { carrier, type ->
                vm.setManualNetwork(carrier, type)
                showManual = false
            },
            onDismiss = { showManual = false },
        )
    }
    if (showResults) {
        ConnectionResultsSheet(
            state = speed,
            transport = transport,
            details = details,
            manual = manual,
            onRetry = vm::runSpeedTest,
            onAddReport = {
                // §9.3: the spot chosen for the test preselects the report flow.
                AppGraph.pendingReportSpot.value = success?.selectedSpotId
                    ?.let { id -> success.spots.find { it.id == id } }
                showResults = false
                onAddReport()
            },
            onDismiss = { showResults = false },
        )
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WiFindDimens.screenHPadding),
    ) {
        Spacer(Modifier.height(12.dp))
        ConnectionCard(
            transport = transport,
            details = details,
            manual = manual,
            permissionsGranted = permissionsGranted,
            onTest = {
                showResults = true
                vm.runSpeedTest()
            },
            onEditManual = { showManual = true },
            onGrantAccess = { showRationale = true },
        )

        Spacer(Modifier.height(24.dp))
        SectionHeading(R.string.home_find_spot)
        Spacer(Modifier.height(12.dp))
        SpotPicker(
            spots = success?.spots.orEmpty(),
            selectedSpotId = success?.selectedSpotId,
            onSelect = vm::selectSpot,
        )

        Spacer(Modifier.height(24.dp))
        SectionHeading(R.string.home_recommended)
        Spacer(Modifier.height(12.dp))
        when {
            state is HomeUiState.Loading -> RecommendedSkeleton()
            state is HomeUiState.Error -> ErrorState(onRetry = vm::retry)
            success != null -> RecommendedList(
                state = success,
                onOpenSpot = onOpenSpot,
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SectionHeading(@StringRes titleRes: Int) {
    Text(
        text = stringResource(titleRes),
        style = WiFindType.sectionHeading,
        color = WiFindPalette.ink,
    )
}

/**
 * Connection card (§5.1): headline from the live transport, the detail line
 * the device can actually report, a green check only once the status is
 * known, and the §7 fallbacks (grant access / enter manually).
 */
@Composable
private fun ConnectionCard(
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
            style = WiFindType.cardTitle,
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
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(WiFindPalette.ratingGood),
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

/** §9.2 results sheet: metrics, then "Add to a report" (or retry, §7). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConnectionResultsSheet(
    state: SpeedUiState,
    transport: Transport,
    details: DeviceDetails?,
    manual: ManualNetworkInput,
    onRetry: () -> Unit,
    onAddReport: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = WiFindPalette.surface,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = WiFindDimens.screenHPadding)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.test_results_title),
                style = WiFindType.screenTitle,
                color = WiFindPalette.ink,
            )
            Spacer(Modifier.height(16.dp))
            when (state) {
                SpeedUiState.Idle, SpeedUiState.Running -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = WiFindPalette.navy,
                        strokeWidth = 2.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.test_running),
                        style = WiFindType.bodyText,
                        color = WiFindPalette.ink,
                    )
                }

                is SpeedUiState.Done -> {
                    val dash = stringResource(R.string.compare_no_data)
                    val result = state.result
                    MetricRow(
                        label = stringResource(R.string.result_download),
                        value = ConnectionFormat.mbps(result.downloadMbps)
                            ?.let { stringResource(R.string.value_mbps, it) } ?: dash,
                    )
                    MetricRow(
                        label = stringResource(R.string.result_latency),
                        value = result.latencyMs
                            ?.let { stringResource(R.string.value_ms, it) } ?: dash,
                    )
                    MetricRow(
                        label = stringResource(R.string.result_signal),
                        value = signalText(transport, details),
                    )
                    MetricRow(
                        label = stringResource(R.string.result_carrier_network),
                        value = carrierNetworkText(transport, details, manual),
                    )
                    Spacer(Modifier.height(16.dp))
                    PrimaryButton(
                        text = stringResource(R.string.add_to_a_report),
                        onClick = onAddReport,
                    )
                }

                SpeedUiState.NoConnection -> {
                    Text(
                        text = stringResource(R.string.test_no_connection),
                        style = WiFindType.bodyText,
                        color = WiFindPalette.ink,
                    )
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(
                        text = stringResource(R.string.retry),
                        onClick = onRetry,
                    )
                }

                SpeedUiState.Error -> {
                    Text(
                        text = stringResource(R.string.test_failed),
                        style = WiFindType.bodyText,
                        color = WiFindPalette.ink,
                    )
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(
                        text = stringResource(R.string.retry),
                        onClick = onRetry,
                    )
                }
            }
        }
    }
}

/** Signal row of the results sheet: dBm of the active transport, or "-". */
@Composable
private fun signalText(transport: Transport, details: DeviceDetails?): String {
    val dbm = when (transport) {
        Transport.WIFI -> details?.wifi?.rssiDbm
        Transport.CELLULAR -> details?.cellular?.dbm
        else -> null
    }
    return dbm?.let { stringResource(R.string.value_dbm, it) }
        ?: stringResource(R.string.compare_no_data)
}

/** Carrier/network row of the results sheet (§9.2): name on Wi-Fi, carrier + type on mobile data. */
@Composable
private fun carrierNetworkText(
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
private fun PermissionRationaleDialog(onContinue: () -> Unit, onDismiss: () -> Unit) {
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

@Composable
private fun RecommendedSkeleton() {
    Column(verticalArrangement = Arrangement.spacedBy(WiFindDimens.spotCardSpacing)) {
        repeat(3) { SpotCardSkeleton() }
    }
}

@Composable
private fun RecommendedList(
    state: HomeUiState.Success,
    onOpenSpot: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(WiFindDimens.spotCardSpacing)) {
        state.recommended.forEach { spot ->
            SpotCard(
                icon = spotIcon(spot),
                title = spot.name,
                subtitle = suggestionText(Suggestion.kindFor(spot)).ifEmpty { spot.detailLine() },
                rating = Ratings.overall(spot),
                onClick = { onOpenSpot(spot.id) },
                freshnessEpochMs = spot.lastTestedEpochMs,
            )
        }
    }
}
