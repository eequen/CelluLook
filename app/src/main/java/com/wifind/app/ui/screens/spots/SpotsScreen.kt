package com.wifind.app.ui.screens.spots

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wifind.app.R
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Transport
import com.wifind.app.data.repository.SpotStats
import com.wifind.app.data.repository.SpotSummary
import com.wifind.app.data.repository.AreaMatcher
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.util.CampusGeo
import com.wifind.app.device.ConnectionStatus
import com.wifind.app.device.LocationHelper
import com.wifind.app.device.TestResult
import com.wifind.app.ui.components.BackCircle
import com.wifind.app.ui.components.InfoRow
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.RatingText
import com.wifind.app.ui.components.ScreenTitle
import com.wifind.app.ui.components.SuggestionList
import com.wifind.app.ui.components.WiTextField
import com.wifind.app.ui.components.spotIcon
import com.wifind.app.ui.components.spotSubtitle
import com.wifind.app.ui.components.wiCard
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.state.SharedState
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.Constants
import com.wifind.app.util.Freshness
import com.wifind.app.util.Permissions
import kotlin.math.roundToInt

@Composable
fun SpotsScreen(
    onAddLocation: () -> Unit,
    onCompareSpot: (String) -> Unit,
    isGuest: Boolean = false,
    onSignIn: () -> Unit = {},
    onFullScreenChange: (Boolean) -> Unit = {},
    vm: SpotsViewModel = viewModel(),
) {
    val summaries by WiFindRepository.summaries.collectAsState()
    val areas by WiFindRepository.areas.collectAsState()
    val status by vm.status.collectAsState()
    val panel by vm.panel.collectAsState()
    val filter by vm.filter.collectAsState()
    val carrierFilter by vm.carrierFilter.collectAsState()
    val query by vm.query.collectAsState()
    val fullScreen by vm.fullScreen.collectAsState()
    val locationAccuracy by vm.locationAccuracy.collectAsState()
    val locationUnavailable by vm.locationUnavailable.collectAsState()
    val here by vm.here.collectAsState()
    val focus = LocalFocusManager.current
    val mapController = remember { CampusMapController() }

    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }
    val missing = remember(refresh) { Permissions.missing(context) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { refresh++ }
    val onAllow: () -> Unit = {
        val activity = context as? Activity
        if (activity == null || Permissions.mustUseSettings(activity, missing)) {
            Permissions.openAppSettings(context)
        } else {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }

    // Guests can browse and test, but only Google users can rate (see firestore.rules).
    var showSignInPrompt by remember { mutableStateOf(false) }
    val guardedAddLocation: () -> Unit = {
        if (isGuest) showSignInPrompt = true else onAddLocation()
    }
    if (showSignInPrompt) {
        AlertDialog(
            onDismissRequest = { showSignInPrompt = false },
            title = { Text(stringResource(R.string.sign_in_to_rate_title)) },
            text = { Text(stringResource(R.string.sign_in_to_rate_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showSignInPrompt = false
                    onSignIn()
                }) { Text(stringResource(R.string.sign_in_with_google)) }
            },
            dismissButton = {
                TextButton(onClick = { showSignInPrompt = false }) {
                    Text(stringResource(R.string.not_now))
                }
            },
        )
    }

    val focusId by SharedState.spotsFocusId.collectAsState()
    LaunchedEffect(focusId) {
        val id = focusId ?: return@LaunchedEffect
        vm.selectSpot(id)
        SharedState.spotsFocusId.value = null
    }

    val selectedId = (panel as? SpotsPanel.Spot)?.spotId
    val suggestions = remember(query, summaries) {
        WiFindRepository.search(query).map { it.id to it.name }
    }

    // With a carrier selected, ratings and latest test come from that carrier only
    val filteredSummaries = remember(summaries, carrierFilter) {
        SpotStats.forCarrier(summaries, carrierFilter)
    }
    val selectedSummary = filteredSummaries.firstOrNull { it.spot.id == selectedId }

    // Full screen: the nav graph hides the header and bottom bar; Back collapses the map
    LaunchedEffect(fullScreen) {
        if (fullScreen) focus.clearFocus()
        onFullScreenChange(fullScreen)
    }
    BackHandler(enabled = fullScreen) { vm.setFullScreen(false) }

    LaunchedEffect(refresh) { vm.refreshLocation() }
    val locationAllowed = remember(refresh) { LocationHelper(context).hasPermission() }
    // Unknown position is not treated as outside: the Rate screen checks again before saving
    val outsideCampus = here?.let { (lat, lon) -> !CampusGeo.contains(lat, lon) } == true
    // The student may have moved since the last fix, so refresh it when results appear
    val showingResults = panel is SpotsPanel.Results
    LaunchedEffect(showingResults) { if (showingResults) vm.refreshLocation() }

    // Everything that changes between normal and full screen is animated, so it is smooth both ways
    val hPad by animateDpAsState(if (fullScreen) 0.dp else WiFindDimens.screenHPadding, tween(FULLSCREEN_MS), label = "hPad")
    val vPad by animateDpAsState(if (fullScreen) 0.dp else 12.dp, tween(FULLSCREEN_MS), label = "vPad")
    val corner by animateDpAsState(if (fullScreen) 0.dp else WiFindDimens.cardRadius, tween(FULLSCREEN_MS), label = "corner")
    val elevation by animateDpAsState(if (fullScreen) 0.dp else 3.dp, tween(FULLSCREEN_MS), label = "elevation")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = hPad, vertical = vPad),
    ) {
        AnimatedVisibility(visible = !fullScreen) {
            Column {
                ScreenTitle(stringResource(R.string.spots_title), stringResource(R.string.spots_subtitle))
                Spacer(Modifier.height(10.dp))
            }
        }

        Box(Modifier.weight(1f)) {
            Column(Modifier.fillMaxSize()) {
                AnimatedVisibility(visible = !fullScreen) {
                    Column {
                    WiTextField(
                        value = query,
                        onValueChange = vm::setQuery,
                        placeholder = stringResource(R.string.spots_search_hint),
                        leadingIcon = AppIcons.search(),
                        textStyle = TextStyle(fontSize = 13.sp, color = WiFindPalette.ink),
                        onDone = { focus.clearFocus() },
                    )
                    Spacer(Modifier.height(10.dp))
                    // Carrier filter sits above the map so it never covers pins or buttons
                    CarrierFilterChips(
                        selected = carrierFilter,
                        onSelect = vm::setCarrierFilter,
                    )
                    Spacer(Modifier.height(10.dp))
                    }
                }

                val shape = RoundedCornerShape(corner)
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .shadow(elevation, shape, clip = false)
                        .clip(shape)
                        .background(WiFindPalette.connectionCard),
                ) {
                    Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                        CampusMap(
                            spots = filteredSummaries,
                            filter = filter,
                            carrierFilter = carrierFilter,
                            selectedId = selectedId,
                            controller = mapController,
                            onSpotClick = { id -> focus.clearFocus(); vm.selectSpot(id) },
                            modifier = Modifier.fillMaxSize(),
                            locationAllowed = locationAllowed,
                        )
                        // Not AnimatedVisibility directly: inside Box nested in Column it resolves to
                        // the ColumnScope overload and fails to compile. See FullScreenFade below.
                        Column(Modifier.align(Alignment.TopStart).fillMaxWidth()) {
                            FullScreenFade(visible = fullScreen) {
                                CarrierFilterChips(
                                    selected = carrierFilter,
                                    onSelect = vm::setCarrierFilter,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                            if (outsideCampus) {
                                OutsideCampusAlert(Modifier.padding(10.dp))
                            }
                        }
                        // Task filter, map buttons, and (full screen only) the tapped spot card
                        Column(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(10.dp),
                        ) {
                            here?.takeUnless { outsideCampus }?.let { (lat, lon) ->
                                RangeChip(lat, lon, areas)
                                Spacer(Modifier.height(8.dp))
                            }
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                TaskFilter(selected = filter, onSelect = vm::setFilter)
                                MapButtons(
                                    controller = mapController,
                                    fullScreen = fullScreen,
                                    onLocate = {
                                        if (locationAllowed) {
                                            mapController.locate()
                                            vm.refreshLocation()
                                        } else {
                                            onAllow()
                                        }
                                    },
                                    onFullScreenToggle = { vm.setFullScreen(!fullScreen) },
                                )
                            }
                            AnimatedVisibility(visible = fullScreen && selectedSummary != null) {
                                selectedSummary?.let { sel ->
                                    Column {
                                        Spacer(Modifier.height(10.dp))
                                        FullScreenSpotCard(
                                            summary = sel,
                                            filter = filter,
                                            onCompare = {
                                                vm.setFullScreen(false)
                                                onCompareSpot(sel.spot.id)
                                            },
                                            onClose = vm::backToConnection,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    AnimatedVisibility(visible = !fullScreen) {
                        Box(Modifier.fillMaxWidth().background(WiFindPalette.connectionCard)) {
                            when (val p = panel) {
                                SpotsPanel.Connection -> ConnectionPanel(
                                    status, testing = false, missingAccess = missing.isNotEmpty(),
                                    onAllow = onAllow, onTest = vm::runTest,
                                    locationAccuracy = locationAccuracy,
                                    locationUnavailable = locationUnavailable,
                                )
                                SpotsPanel.Testing -> ConnectionPanel(
                                    status, testing = true, missingAccess = missing.isNotEmpty(),
                                    onAllow = onAllow, onTest = {},
                                    locationAccuracy = locationAccuracy,
                                    locationUnavailable = locationUnavailable,
                                )
                                is SpotsPanel.Results -> ResultsPanel(
                                    result = p.result,
                                    onBack = vm::backToConnection,
                                    onAddLocation = guardedAddLocation,
                                    isGuest = isGuest,
                                    outsideCampus = outsideCampus,
                                )
                                is SpotsPanel.Spot -> {
                                    val s = filteredSummaries.firstOrNull { it.spot.id == p.spotId }
                                    if (s == null) {
                                        ConnectionPanel(
                                            status, testing = false, missingAccess = missing.isNotEmpty(),
                                            onAllow = onAllow, onTest = vm::runTest,
                                            locationAccuracy = locationAccuracy,
                                            locationUnavailable = locationUnavailable,
                                        )
                                    } else {
                                        SpotPanel(
                                            summary = s,
                                            filter = filter,
                                            carrierFilter = carrierFilter,
                                            onBack = vm::backToConnection,
                                            onCompare = { onCompareSpot(s.spot.id) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (query.isNotBlank() && !fullScreen) {
                SuggestionList(
                    names = suggestions,
                    onPick = { id ->
                        focus.clearFocus()
                        vm.setQuery("")
                        vm.selectSpot(id)
                    },
                    modifier = Modifier
                        .padding(top = 54.dp)
                        .zIndex(2f),
                )
            }
        }
    }
}

@Composable
private fun FullScreenSpotCard(
    summary: SpotSummary,
    filter: Purpose?,
    onCompare: () -> Unit,
    onClose: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .wiCard(color = WiFindPalette.surface)
            .clickable(onClick = onCompare)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(summary.spot.name, style = WiFindType.cardTitle, color = WiFindPalette.ink)
            RatingText(summary.ratingFor(filter))
            Text(
                stringResource(R.string.spot_compare_carriers),
                style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
                color = WiFindPalette.navy,
            )
        }
        BackCircle(onClick = onClose, size = 26.dp)
    }
}

@Composable
private fun CarrierFilterChips(
    selected: Carrier?,
    onSelect: (Carrier?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val chips = listOf(
        null to stringResource(R.string.spots_filter_carrier_all),
        Carrier.GLOBE to stringResource(R.string.spots_filter_carrier_globe),
        Carrier.SMART to stringResource(R.string.spots_filter_carrier_smart),
        Carrier.DITO to stringResource(R.string.spots_filter_carrier_dito),
    )

    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        chips.forEach { (carrier, label) ->
            val isSel = carrier == selected
            Box(
                Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelect(carrier) }
                    .background(
                        if (isSel) WiFindPalette.navy else WiFindPalette.surface,
                        RoundedCornerShape(20.dp)
                    )
                    .border(if (isSel) 0.dp else 1.dp, if (isSel) Color.Transparent else WiFindPalette.cardBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    label,
                    style = WiFindType.chipLabel,
                    color = if (isSel) WiFindPalette.onNavy else WiFindPalette.ink,
                    fontWeight = if (isSel) FontWeight.Medium else FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
private fun TaskFilter(selected: Purpose?, onSelect: (Purpose?) -> Unit, modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    val bg = WiFindPalette.navSelected.copy(alpha = 0.95f)
    Column(modifier.width(150.dp)) {
        if (open) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .clip(shape)
                    .background(bg)
                    .border(1.dp, WiFindPalette.cardBorder, shape)
                    .verticalScroll(rememberScrollState()),
            ) {
                (Purpose.entries.reversed().map<Purpose, Purpose?> { it } + listOf(null)).forEach { p ->
                    val isSel = p == selected
                    Text(
                        text = p?.label ?: stringResource(R.string.spots_filter_all),
                        style = WiFindType.chipLabel,
                        color = if (isSel) WiFindPalette.onNavy else WiFindPalette.ink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSel) WiFindPalette.selectedFill else Color.Transparent)
                            .clickable { onSelect(p); open = false }
                            .padding(vertical = 8.dp),
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = WiFindPalette.cardBorder)
                }
            }
            Spacer(Modifier.height(4.dp))
        }
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(bg)
                .clickable { open = !open }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selected?.label ?: stringResource(R.string.spots_filter_all),
                style = WiFindType.chipLabel,
                color = WiFindPalette.ink,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Icon(
                if (open) Icons.Filled.KeyboardArrowDown else Icons.Filled.KeyboardArrowUp,
                contentDescription = "Filter by task",
                tint = WiFindPalette.ink,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** Warning shown over the top of the map while the student is off campus. */
@Composable
private fun OutsideCampusAlert(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier
            .fillMaxWidth()
            .shadow(4.dp, shape, clip = false)
            .clip(shape)
            .background(WiFindPalette.alertFill)
            .border(1.dp, WiFindPalette.errorRed, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Warning, null, tint = WiFindPalette.errorRed, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.map_outside_campus),
                style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
                color = WiFindPalette.errorRed,
            )
            Text(
                stringResource(R.string.map_outside_campus_detail),
                style = WiFindType.caption,
                color = WiFindPalette.ink,
            )
        }
    }
}

/** "You're at Cafeteria" or "You're 20 m from Cafeteria". Only shown on campus. */
@Composable
private fun RangeChip(lat: Double, lon: Double, areas: List<com.wifind.app.data.model.Area>) {
    val n = AreaMatcher.nearest(areas, lat, lon) ?: return
    val distance = AreaMatcher.formatDistance(n.meters)
    val text = when (n.proximity) {
        AreaMatcher.Proximity.AT -> stringResource(R.string.rate_loc_at, n.area.name, distance)
        AreaMatcher.Proximity.NEAR -> stringResource(R.string.rate_loc_near, distance, n.area.name)
        else -> stringResource(R.string.map_nearest, n.area.name, distance)
    }
    Box(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(WiFindPalette.navSelected.copy(alpha = 0.95f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(text, style = WiFindType.caption, color = WiFindPalette.ink)
    }
}

@Composable
private fun MapButtons(
    controller: CampusMapController,
    fullScreen: Boolean,
    onLocate: () -> Unit,
    onFullScreenToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        MapButton(Icons.Filled.MyLocation, "My location", onClick = onLocate)
        Spacer(Modifier.height(10.dp))
        val shape = RoundedCornerShape(8.dp)
        Column(Modifier.clip(shape).background(WiFindPalette.navSelected.copy(alpha = 0.95f))) {
            MapButton(Icons.Filled.Add, "Zoom in", plain = true) { controller.zoomIn() }
            MapButton(Icons.Filled.Remove, "Zoom out", plain = true) { controller.zoomOut() }
        }
        Spacer(Modifier.height(10.dp))
        MapButton(
            if (fullScreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
            stringResource(
                if (fullScreen) R.string.spots_fullscreen_exit else R.string.spots_fullscreen_enter
            ),
            plain = false,
            onClick = onFullScreenToggle,
        )
    }
}

@Composable
private fun MapButton(icon: ImageVector, label: String, plain: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        Modifier
            .size(34.dp)
            .then(if (plain) Modifier else Modifier.clip(shape).background(WiFindPalette.navSelected.copy(alpha = 0.95f)))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = WiFindPalette.ink, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ConnectionPanel(
    status: ConnectionStatus,
    testing: Boolean,
    missingAccess: Boolean,
    onAllow: () -> Unit,
    onTest: () -> Unit,
    locationAccuracy: Float?,
    locationUnavailable: Boolean,
) {
    Column(Modifier.fillMaxWidth().padding(18.dp)) {
        Text(
            stringResource(R.string.spots_your_connection),
            style = WiFindType.sectionHeading.copy(fontWeight = FontWeight.SemiBold),
            color = WiFindPalette.ink,
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            when (status.transport) {
                Transport.WIFI, Transport.UNKNOWN ->
                    Icon(AppIcons.wifi(), null, tint = WiFindPalette.ink, modifier = Modifier.size(48.dp))
                Transport.CELLULAR ->
                    Icon(Icons.Filled.SignalCellularAlt, null, tint = WiFindPalette.ink, modifier = Modifier.size(44.dp))
                Transport.OFFLINE ->
                    Icon(Icons.Filled.WifiOff, null, tint = WiFindPalette.ink, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(status.headline, style = WiFindType.sectionHeading, color = WiFindPalette.ink)
                Text(
                    if (testing) stringResource(R.string.spots_testing) else status.details,
                    style = WiFindType.caption,
                    color = WiFindPalette.ink,
                )
                // Location accuracy text
                if (locationAccuracy != null && locationAccuracy > 0) {
                    Text(
                        stringResource(R.string.spots_accuracy, locationAccuracy.roundToInt()),
                        style = WiFindType.caption.copy(fontWeight = FontWeight.Medium),
                        color = WiFindPalette.navy,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                } else if (locationUnavailable) {
                    Text(
                        stringResource(R.string.spots_location_unavailable),
                        style = WiFindType.caption,
                        color = WiFindPalette.ink,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            if (status.transport != Transport.OFFLINE) {
                Icon(
                    Icons.Outlined.CheckCircle,
                    contentDescription = "Connected",
                    tint = WiFindPalette.ratingGood,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        if (missingAccess) {
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.spots_missing_access),
                style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
                color = WiFindPalette.navy,
                modifier = Modifier.clickable(onClick = onAllow),
            )
        }
        Spacer(Modifier.height(14.dp))
        PrimaryButton(
            text = stringResource(R.string.spots_test_connection),
            onClick = onTest,
            loading = testing,
        )
    }
}

@Composable
private fun ResultsPanel(
    result: TestResult,
    onBack: () -> Unit,
    onAddLocation: () -> Unit,
    isGuest: Boolean,
    outsideCampus: Boolean,
) {
    Column(Modifier.fillMaxWidth().padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Connection Test Results",
                style = WiFindType.cardTitle,
                color = WiFindPalette.ink,
                modifier = Modifier.weight(1f),
            )
            BackCircle(onClick = onBack, size = 26.dp)
        }
        Spacer(Modifier.height(8.dp))
        TestResultRows(result)
        val onWifi = result.report.transport == Transport.WIFI || result.report.carrier == Carrier.WIFI
        val action = resultsAction(onWifi, outsideCampus, isGuest)
        if (result.speedFailed) {
            Text(
                if (action == ResultsAction.ADD) {
                    "Speed test couldn't reach the internet. You can still rate this spot."
                } else {
                    "Speed test couldn't reach the internet."
                },
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ink,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        when (action) {
            // Only mobile data tests can be rated, so there is no Add Location on Wi-Fi.
            ResultsAction.WIFI_BLOCKED -> Text(
                stringResource(R.string.rate_wifi_blocked),
                style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Medium),
                color = WiFindPalette.errorRed,
            )
            ResultsAction.OUTSIDE_CAMPUS -> {
                PrimaryButton(text = "Add Location", onClick = {}, enabled = false)
                Text(
                    stringResource(R.string.spots_add_outside_hint),
                    style = WiFindType.caption,
                    color = WiFindPalette.ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                )
            }
            ResultsAction.SIGN_IN -> PrimaryButton(
                text = stringResource(R.string.spots_sign_in_to_add),
                onClick = onAddLocation,
            )
            ResultsAction.ADD -> PrimaryButton(text = "Add Location", onClick = onAddLocation)
        }
    }
}

@Composable
fun TestResultRows(result: TestResult) {
    InfoRow("Carrier / Network Type", result.carrierLabel)
    InfoRow("Download Speed", result.downloadLabel)
    InfoRow("Latency", result.latencyLabel)
    InfoRow("Signal Strength", result.signalLabel)
}

@Composable
private fun SpotPanel(summary: SpotSummary, filter: Purpose?, carrierFilter: Carrier?, onBack: () -> Unit, onCompare: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(14.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .wiCard(color = WiFindPalette.connectionCard)
                .clickable(onClick = onCompare)
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(spotIcon(summary.spot.name), null, tint = WiFindPalette.ink, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(summary.spot.name, style = WiFindType.cardTitle, color = WiFindPalette.ink)
                    Text(spotSubtitle(summary, filter), style = WiFindType.cardSubtitle, color = WiFindPalette.ink)
                    // Show area and detail if available
                    val area = summary.spot.area
                    if (!area.isNullOrBlank()) {
                        Text(area, style = WiFindType.caption.copy(fontWeight = FontWeight.Medium), color = WiFindPalette.navy)
                    }
                    val detail = summary.spot.detail
                    if (!detail.isNullOrBlank()) {
                        Text(detail, style = WiFindType.caption, color = WiFindPalette.ink.copy(alpha = 0.7f))
                    }
                }
                RatingText(summary.ratingFor(filter))
            }
            Spacer(Modifier.height(10.dp))
            val latest = summary.latest
            if (latest != null) {
                TestResultRows(TestResult(latest))
            } else {
                InfoRow("Carrier / Network Type", "-")
                InfoRow("Download Speed", "-")
                InfoRow("Latency", "-")
                InfoRow("Signal Strength", "-")
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = if (summary.lastTestedEpochMs > 0)
                        stringResource(R.string.spot_tested_ago, Freshness.label(summary.lastTestedEpochMs))
                    else
                        stringResource(R.string.spot_compare_carriers),
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink,
                    modifier = Modifier.weight(1f),
                )
                BackCircle(onClick = onBack, size = 26.dp)
            }
        }
    }
}

private const val FULLSCREEN_MS = 260

/**
 * Fade wrapper that lives outside any layout scope, so AnimatedVisibility resolves to the
 * top-level overload. Calling it directly inside Box { } nested in Column { } fails because
 * the outer ColumnScope receiver is blocked by the Compose DSL marker.
 */
@Composable
private fun FullScreenFade(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(FULLSCREEN_MS)),
        exit = fadeOut(tween(FULLSCREEN_MS)),
    ) {
        content()
    }
}
