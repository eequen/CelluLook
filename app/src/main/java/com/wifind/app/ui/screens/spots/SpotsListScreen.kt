package com.wifind.app.ui.screens.spots

import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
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
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Spot
import com.wifind.app.data.model.Transport
import com.wifind.app.data.repository.CarrierComparison
import com.wifind.app.device.DeviceDetails
import com.wifind.app.device.ManualNetworkInput
import com.wifind.app.di.AppGraph
import com.wifind.app.ui.components.CampusMapView
import com.wifind.app.ui.components.CircularBackButton
import com.wifind.app.ui.components.ConnectionPanel
import com.wifind.app.ui.components.ErrorState
import com.wifind.app.ui.components.ManualNetworkDialog
import com.wifind.app.ui.components.MetricRow
import com.wifind.app.ui.components.PermissionRationaleDialog
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.SearchField
import com.wifind.app.ui.components.carrierName
import com.wifind.app.ui.components.carrierNetworkText
import com.wifind.app.ui.components.manualCarrierPrefill
import com.wifind.app.ui.components.manualNetworkPrefill
import com.wifind.app.ui.components.networkGenName
import com.wifind.app.ui.components.rememberDeviceDetails
import com.wifind.app.ui.components.signalText
import com.wifind.app.ui.components.spotIcon
import com.wifind.app.ui.components.suggestionText
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.ui.viewmodel.SpeedUiState
import com.wifind.app.ui.viewmodel.SpotsUiState
import com.wifind.app.ui.viewmodel.SpotsViewModel
import com.wifind.app.util.ConnectionFormat
import com.wifind.app.util.Freshness
import com.wifind.app.util.Permissions
import com.wifind.app.util.Ratings
import com.wifind.app.util.Suggestion

/**
 * Spots tab (mockup "WiFind ui ux (1)" pages 3-6, AGENTS_REDESIGN §4.7):
 * the "Campus Spots" title, search, the campus map with a pin per rated
 * spot, and one panel underneath it that shows either the selected spot's
 * detail card (page 4), the speed test's results (page 6), the §7 load
 * error or empty state, or the default "Your Connection" panel (page 5).
 * The purpose filter lives on the map as the task pill (page 3) and the
 * spot card list is no longer drawn here; loading shows the map plus the
 * default panel until the repository emits.
 */
@Composable
fun SpotsListScreen(
    onAddReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: SpotsViewModel = viewModel(initializer = {
        SpotsViewModel(
            repository = AppGraph.spotRepository,
            reportFeedRepository = AppGraph.reportFeedRepository,
            tester = AppGraph.connectionTester,
            manualInput = AppGraph.manualNetworkInput,
        )
    })
    val state by vm.uiState.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val filter by vm.filter.collectAsStateWithLifecycle()
    val selected by vm.selectedSpot.collectAsStateWithLifecycle()
    val speed by vm.speed.collectAsStateWithLifecycle()
    val manual by vm.manual.collectAsStateWithLifecycle()
    val detailReports by vm.detailReports.collectAsStateWithLifecycle()

    // Live transport and a fresh device read per transport/permission change
    // (§8: real data only); same wiring as Home's connection panel.
    val transport by AppGraph.networkMonitor.transportFlow()
        .collectAsStateWithLifecycle(initialValue = Transport.UNKNOWN)
    val context = LocalContext.current
    var permissionsGranted by remember {
        mutableStateOf(
            Permissions.REQUIRED.all {
                ContextCompat.checkSelfPermission(context, it) ==
                    PackageManager.PERMISSION_GRANTED
            },
        )
    }
    val details = rememberDeviceDetails(
        wifiReader = AppGraph.wifiReader,
        cellularReader = AppGraph.cellularReader,
        key1 = transport,
        key2 = permissionsGranted,
    )

    var showRationale by rememberSaveable { mutableStateOf(false) }
    var showManual by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        permissionsGranted = Permissions.REQUIRED.all { result[it] == true }
    }

    // Home's recommended card opens that spot's detail card here (page 12 -> 4).
    LaunchedEffect(state) {
        val pendingId = AppGraph.pendingSpotDetail.value ?: return@LaunchedEffect
        when (val s = state) {
            is SpotsUiState.Success -> {
                s.spots.find { it.id == pendingId }?.let { vm.selectSpot(it) }
                AppGraph.pendingSpotDetail.value = null
            }
            SpotsUiState.Error -> AppGraph.pendingSpotDetail.value = null
            SpotsUiState.Loading -> Unit // wait until the spot list arrives
        }
    }

    // System back closes the detail card before leaving the tab (page 4).
    BackHandler(enabled = selected != null) { vm.clearSelection() }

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

    val spots = (state as? SpotsUiState.Success)?.spots
    val selectedSpot = selected
    // Pins follow the filter, but the open detail spot stays pinned even if
    // the current filter or search would have hidden it.
    val mapSpots = remember(spots, selectedSpot) {
        val visible = spots.orEmpty()
        if (selectedSpot != null && visible.none { it.id == selectedSpot.id }) {
            visible + selectedSpot
        } else {
            visible
        }
    }

    Column(modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = WiFindDimens.screenHPadding),
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.spots_title),
                style = WiFindType.screenTitle,
                color = WiFindPalette.ink,
            )
            Text(
                text = stringResource(R.string.spots_subtitle),
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ink,
            )
            Spacer(Modifier.height(16.dp))
            SearchField(value = query, onValueChange = vm::setQuery)
            Spacer(Modifier.height(16.dp))
        }

        CampusMapView(
            campus = AppGraph.campusGeo,
            spots = mapSpots,
            filter = filter,
            onFilterChange = vm::setFilter,
            onSpotTap = vm::selectSpot,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = WiFindDimens.screenHPadding),
        )

        Spacer(Modifier.height(12.dp))

        // One panel, priority order: detail > results > error > empty > default.
        val spotDetail = selectedSpot
        when {
            spotDetail != null -> SpotDetailPanel(
                spot = spotDetail,
                rating = Ratings.forPurpose(spotDetail, filter),
                reports = detailReports,
                onBack = vm::clearSelection,
                modifier = Modifier.padding(horizontal = WiFindDimens.screenHPadding),
            )

            speed !is SpeedUiState.Idle -> ConnectionResultsPanel(
                state = speed,
                transport = transport,
                details = details,
                manual = manual,
                onRetry = vm::runSpeedTest,
                onBack = vm::resetSpeed,
                onAddLocation = {
                    // The results panel only shows when no detail is open,
                    // so the location step relies on its GPS preselect (§4.7).
                    AppGraph.pendingReportSpot.value = null
                    AppGraph.pendingSpeedResult.value =
                        (speed as? SpeedUiState.Done)?.result
                    vm.resetPanel()
                    onAddReport()
                },
                modifier = Modifier.padding(horizontal = WiFindDimens.screenHPadding),
            )

            state is SpotsUiState.Error -> ErrorState(onRetry = vm::retry)

            spots != null && spots.isEmpty() -> EmptyList(
                queryProvided = query.isNotBlank(),
                modifier = Modifier,
            )

            else -> ConnectionPanel(
                transport = transport,
                details = details,
                manual = manual,
                permissionsGranted = permissionsGranted,
                onTest = vm::runSpeedTest,
                onEditManual = { showManual = true },
                onGrantAccess = { showRationale = true },
                modifier = Modifier.padding(horizontal = WiFindDimens.screenHPadding),
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

/**
 * The selected spot's detail card (mockup page 4): icon, name, suggestion
 * and rating on top, then the four metric rows read from that spot's real
 * reports, the freshness label (AGENTS.md: always show a result's age),
 * and the circular back button. A metric nobody has reported shows "-"
 * (§7: never a fake number) and an unrated spot hides the rating.
 */
@Composable
private fun SpotDetailPanel(
    spot: Spot,
    rating: Double?,
    reports: List<ConnectivityReport>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outerShape = RoundedCornerShape(WiFindDimens.cardRadius)
    val innerShape = RoundedCornerShape(WiFindDimens.panelCardRadius)
    val dash = stringResource(R.string.compare_no_data)

    // Best carrier among the spot's own reports; the recorded best carrier
    // is the seed until a report is available.
    val carrier = CarrierComparison.bestSpeedCarrier(reports) ?: spot.bestCarrier
    val metrics = CarrierComparison.metricsByCarrier(reports)[carrier]
    val networkGen = reports
        .filter { it.carrier == carrier }
        .maxByOrNull { it.createdEpochMs }
        ?.networkGen

    Column(
        modifier
            .fillMaxWidth()
            .shadow(WiFindDimens.cardShadow, outerShape)
            .clip(outerShape)
            .background(WiFindPalette.connectionCard)
            .padding(WiFindDimens.panelInset),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(innerShape)
                .background(WiFindPalette.panelCard)
                .border(
                    width = WiFindDimens.hairline,
                    color = WiFindPalette.panelCardBorder,
                    shape = innerShape,
                )
                .padding(WiFindDimens.connectionCardPadding),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = spotIcon(spot),
                    contentDescription = null,
                    modifier = Modifier.size(WiFindDimens.spotIconSize),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = spot.name,
                        style = WiFindType.cardTitle,
                        color = WiFindPalette.ink,
                    )
                    Text(
                        text = suggestionText(Suggestion.kindFor(spot))
                            .ifEmpty { spot.detailLine() },
                        style = WiFindType.cardSubtitle,
                        color = WiFindPalette.ink,
                    )
                }
                Spacer(Modifier.width(8.dp))
                if (rating != null) {
                    Text(
                        text = Ratings.format(rating),
                        style = WiFindType.rating,
                        color = if (Ratings.isGood(rating)) {
                            WiFindPalette.ratingGood
                        } else {
                            WiFindPalette.ratingFair
                        },
                    )
                } else {
                    Text(
                        text = stringResource(R.string.no_ratings),
                        style = WiFindType.cardSubtitle,
                        color = WiFindPalette.ink.copy(alpha = 0.65f),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            MetricRow(
                label = stringResource(R.string.result_carrier_network),
                value = carrierDetail(carrier, networkGen, dash),
            )
            MetricRow(
                label = stringResource(R.string.result_download),
                value = ConnectionFormat.mbps(metrics?.downloadMbps)
                    ?.let { stringResource(R.string.value_mbps, it) } ?: dash,
            )
            MetricRow(
                label = stringResource(R.string.result_latency),
                value = metrics?.latencyMs
                    ?.let { stringResource(R.string.value_ms, it) } ?: dash,
            )
            MetricRow(
                label = stringResource(R.string.result_signal),
                value = metrics?.signalDbm
                    ?.let { stringResource(R.string.value_dbm, it) } ?: dash,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        R.string.tested_ago,
                        Freshness.label(spot.lastTestedEpochMs),
                    ),
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink.copy(alpha = 0.7f),
                    modifier = Modifier.weight(1f),
                )
                CircularBackButton(onClick = onBack)
            }
        }
    }
}

/** "DITO · 4G" for a known carrier and generation, "-" when none was ever reported. */
@Composable
private fun carrierDetail(carrier: Carrier, networkGen: NetworkGen?, dash: String): String {
    if (carrier == Carrier.UNKNOWN) return dash
    val name = carrierName(carrier)
    val gen = networkGen?.let { networkGenName(it) }
    return when {
        gen == null || gen == name -> name
        else -> "$name · $gen"
    }
}

/**
 * The speed test's results panel (mockup page 6): heading with the circular
 * back button, the same four metric rows as the detail card (live device
 * readings for signal and carrier, the test's own numbers for speed and
 * latency), then the navy "Add Location" button that hands the result to
 * the report flow. The §7 failure states show their message plus retry.
 */
@Composable
private fun ConnectionResultsPanel(
    state: SpeedUiState,
    transport: Transport,
    details: DeviceDetails?,
    manual: ManualNetworkInput,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onAddLocation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    val dash = stringResource(R.string.compare_no_data)

    Column(
        modifier
            .fillMaxWidth()
            .shadow(WiFindDimens.cardShadow, shape)
            .clip(shape)
            .background(WiFindPalette.connectionCard)
            .padding(WiFindDimens.connectionCardPadding),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.test_results_title),
                style = WiFindType.cardTitle,
                color = WiFindPalette.ink,
                modifier = Modifier.weight(1f),
            )
            CircularBackButton(onClick = onBack)
        }
        Spacer(Modifier.height(12.dp))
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
                val result = state.result
                MetricRow(
                    label = stringResource(R.string.result_carrier_network),
                    value = carrierNetworkText(transport, details, manual),
                )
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
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    text = stringResource(R.string.add_location),
                    onClick = onAddLocation,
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

@Composable
private fun EmptyList(queryProvided: Boolean, modifier: Modifier) {
    Text(
        text = stringResource(
            if (queryProvided) R.string.spots_no_match else R.string.spots_empty,
        ),
        style = WiFindType.bodyText,
        color = WiFindPalette.ink.copy(alpha = 0.65f),
        modifier = modifier.fillMaxWidth().padding(WiFindDimens.screenHPadding),
    )
}
