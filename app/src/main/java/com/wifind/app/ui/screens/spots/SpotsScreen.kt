package com.wifind.app.ui.screens.spots

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Transport
import com.wifind.app.data.repository.SpotSummary
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.device.ConnectionStatus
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
import com.wifind.app.util.Freshness
import com.wifind.app.util.Permissions

@Composable
fun SpotsScreen(
    onAddLocation: () -> Unit,
    onCompareSpot: (String) -> Unit,
    vm: SpotsViewModel = viewModel(),
) {
    val summaries by WiFindRepository.summaries.collectAsState()
    val status by vm.status.collectAsState()
    val panel by vm.panel.collectAsState()
    val filter by vm.filter.collectAsState()
    val query by vm.query.collectAsState()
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = WiFindDimens.screenHPadding, vertical = 16.dp),
    ) {
        ScreenTitle("Campus Spots", "Find a connection for your next task.")
        Spacer(Modifier.height(14.dp))

        Box(Modifier.weight(1f)) {
            Column(Modifier.fillMaxSize()) {
                WiTextField(
                    value = query,
                    onValueChange = vm::setQuery,
                    placeholder = "Search campus locations",
                    leadingIcon = AppIcons.search(),
                    textStyle = TextStyle(fontSize = 13.sp, color = WiFindPalette.ink),
                    onDone = { focus.clearFocus() },
                )
                Spacer(Modifier.height(14.dp))

                val shape = RoundedCornerShape(WiFindDimens.cardRadius)
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .shadow(3.dp, shape, clip = false)
                        .clip(shape)
                        .background(WiFindPalette.connectionCard),
                ) {
                    Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                        CampusMap(
                            spots = summaries,
                            filter = filter,
                            selectedId = selectedId,
                            controller = mapController,
                            onSpotClick = { id -> focus.clearFocus(); vm.selectSpot(id) },
                            modifier = Modifier.fillMaxSize(),
                        )
                        TaskFilter(
                            selected = filter,
                            onSelect = vm::setFilter,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp),
                        )
                        MapButtons(
                            controller = mapController,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp),
                        )
                    }
                    Box(Modifier.fillMaxWidth().background(WiFindPalette.connectionCard)) {
                        when (val p = panel) {
                            SpotsPanel.Connection -> ConnectionPanel(
                                status, testing = false, missingAccess = missing.isNotEmpty(),
                                onAllow = onAllow, onTest = vm::runTest,
                            )
                            SpotsPanel.Testing -> ConnectionPanel(
                                status, testing = true, missingAccess = missing.isNotEmpty(),
                                onAllow = onAllow, onTest = {},
                            )
                            is SpotsPanel.Results -> ResultsPanel(
                                result = p.result,
                                onBack = vm::backToConnection,
                                onAddLocation = onAddLocation,
                            )
                            is SpotsPanel.Spot -> {
                                val s = summaries.firstOrNull { it.spot.id == p.spotId }
                                if (s == null) {
                                    ConnectionPanel(
                                        status, testing = false, missingAccess = missing.isNotEmpty(),
                                        onAllow = onAllow, onTest = vm::runTest,
                                    )
                                } else {
                                    SpotPanel(
                                        summary = s,
                                        filter = filter,
                                        onBack = vm::backToConnection,
                                        onCompare = { onCompareSpot(s.spot.id) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (query.isNotBlank()) {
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
private fun TaskFilter(selected: Purpose?, onSelect: (Purpose?) -> Unit, modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    val bg = WiFindPalette.navSelected.copy(alpha = 0.95f)
    Column(modifier.width(150.dp)) {
        if (open) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(bg)
                    .border(1.dp, WiFindPalette.cardBorder, shape),
            ) {
                (Purpose.entries.reversed().map<Purpose, Purpose?> { it } + listOf(null)).forEach { p ->
                    val isSel = p == selected
                    Text(
                        text = p?.label ?: "All",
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
                text = selected?.label ?: "All",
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

@Composable
private fun MapButtons(controller: CampusMapController, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        MapButton(Icons.Filled.MyLocation, "My location") { controller.locate() }
        Spacer(Modifier.height(10.dp))
        val shape = RoundedCornerShape(8.dp)
        Column(Modifier.clip(shape).background(WiFindPalette.navSelected.copy(alpha = 0.95f))) {
            MapButton(Icons.Filled.Add, "Zoom in", plain = true) { controller.zoomIn() }
            MapButton(Icons.Filled.Remove, "Zoom out", plain = true) { controller.zoomOut() }
        }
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
) {
    Column(Modifier.fillMaxWidth().padding(18.dp)) {
        Text(
            "YOUR CONNECTION",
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
                    if (testing) "Testing your connection…" else status.details,
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink,
                )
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
                "Location and phone access are off, so your Wi-Fi name, carrier, and map pins may be missing. Tap to allow.",
                style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
                color = WiFindPalette.navy,
                modifier = Modifier.clickable(onClick = onAllow),
            )
        }
        Spacer(Modifier.height(14.dp))
        PrimaryButton(
            text = "Test my connection",
            onClick = onTest,
            loading = testing,
        )
    }
}

@Composable
private fun ResultsPanel(result: TestResult, onBack: () -> Unit, onAddLocation: () -> Unit) {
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
        if (result.speedFailed) {
            Text(
                "Speed test couldn't reach the internet. You can still rate this spot.",
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ink,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        PrimaryButton(text = "Add Location", onClick = onAddLocation)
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
private fun SpotPanel(summary: SpotSummary, filter: Purpose?, onBack: () -> Unit, onCompare: () -> Unit) {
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
                    text = if (summary.lastTestedEpochMs > 0) "Tested ${Freshness.label(summary.lastTestedEpochMs)} · Compare carriers ›"
                    else "Compare carriers ›",
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink,
                    modifier = Modifier.weight(1f),
                )
                BackCircle(onClick = onBack, size = 26.dp)
            }
        }
    }
}