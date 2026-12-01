package com.wifind.app.ui.screens.rate

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wifind.app.R
import com.wifind.app.data.model.Area
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.data.model.Transport
import com.wifind.app.data.repository.AreaMatcher
import com.wifind.app.data.repository.SpotNames
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.device.TestResult
import com.wifind.app.ui.components.BackTitleRow
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.ScreenTitle
import com.wifind.app.ui.components.StarGuideSheet
import com.wifind.app.ui.components.StarHint
import com.wifind.app.ui.components.wiCard
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

@Composable
fun RateScreen(
    onBack: () -> Unit,
    onSubmitted: (Boolean) -> Unit,
    vm: RateViewModel = viewModel(),
) {
    val test by com.wifind.app.ui.state.SharedState.lastTest.collectAsState()
    val areas by WiFindRepository.areas.collectAsState()
    val spots by WiFindRepository.spots.collectAsState()
    val ui = vm.ui.collectAsState()
    val currentTest = test
    var showGuide by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.locate() }
    // Areas may load after the location does
    LaunchedEffect(areas) { vm.autoSelectArea() }

    Column(
        Modifier
            .fillMaxSize()
            .background(WiFindPalette.surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WiFindDimens.screenHPadding, vertical = 16.dp)
            .imePadding()
            .navigationBarsPadding(),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BackTitleRow(
                title = stringResource(R.string.rate_title),
                onBack = onBack,
                modifier = Modifier.weight(1f),
                horizontalPadding = 0.dp,
            )
            androidx.compose.material3.IconButton(onClick = { showGuide = true }) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = stringResource(R.string.star_guide_title),
                    tint = WiFindPalette.navy,
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        // Connection test card
        if (currentTest == null) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .wiCard()
                    .padding(16.dp),
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(AppIcons.wifi(), contentDescription = null, tint = WiFindPalette.navy, modifier = Modifier.size(48.dp))
                    Text(stringResource(R.string.rate_no_test), style = WiFindType.cardTitle, color = WiFindPalette.ink)
                    Text(stringResource(R.string.rate_no_test_msg), style = WiFindType.cardSubtitle, color = WiFindPalette.ink, textAlign = TextAlign.Center)
                }
            }
        } else {
            ConnectionTestCard(currentTest)
        }

        Spacer(Modifier.height(16.dp))

        // Where: Area + Detail
        Box(
            Modifier
                .fillMaxWidth()
                .wiCard()
                .padding(16.dp),
        ) {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.rate_where_title), style = WiFindType.sectionHeading, color = WiFindPalette.ink)

                LocationStatus(ui = ui.value, onUseArea = vm::setArea)

                DropdownAreaField(
                    label = stringResource(R.string.rate_area_label),
                    areas = AreaMatcher.sortByDistance(areas, ui.value.hereLat, ui.value.hereLon),
                    selectedAreaId = ui.value.areaId,
                    selectedAreaName = ui.value.areaName ?: stringResource(R.string.rate_area_choose),
                    onSelect = vm::setArea,
                    onNew = { vm.setShowNewAreaDialog(true) },
                    canAdd = ui.value.canRate,
                    hereLat = ui.value.hereLat,
                    hereLon = ui.value.hereLon,
                )
                if (ui.value.creatingArea) {
                    Text(stringResource(R.string.rate_area_adding), style = WiFindType.caption, color = WiFindPalette.navy)
                }
                ui.value.areaError?.let {
                    Text(it, style = WiFindType.caption, color = WiFindPalette.errorRed)
                }
                val chosen = areas.firstOrNull { it.id == ui.value.areaId }
                val tooFar = chosen != null && ui.value.hereLat != null && ui.value.hereLon != null &&
                    !AreaMatcher.isInRange(chosen, ui.value.hereLat!!, ui.value.hereLon!!)
                if (tooFar) {
                    Text(
                        stringResource(R.string.rate_area_too_far, chosen!!.name, AreaMatcher.SUGGEST_METERS.toInt()),
                        style = WiFindType.caption,
                        color = WiFindPalette.errorRed,
                    )
                }
                ui.value.areaNotice?.let {
                    Text(it, style = WiFindType.caption, color = WiFindPalette.navy)
                }

                // Detail text field
                androidx.compose.material3.TextField(
                    value = ui.value.detail,
                    onValueChange = vm::setDetail,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = androidx.compose.material3.TextFieldDefaults.colors(
                        focusedContainerColor = WiFindPalette.card,
                        unfocusedContainerColor = WiFindPalette.card,
                        focusedIndicatorColor = WiFindPalette.navy,
                        unfocusedIndicatorColor = WiFindPalette.cardBorder,
                        cursorColor = WiFindPalette.navy,
                        focusedTextColor = WiFindPalette.ink,
                        unfocusedTextColor = WiFindPalette.ink,
                        focusedPlaceholderColor = WiFindPalette.ink.copy(alpha = 0.4f),
                        unfocusedPlaceholderColor = WiFindPalette.ink.copy(alpha = 0.4f),
                        focusedLabelColor = WiFindPalette.ink.copy(alpha = 0.6f),
                        unfocusedLabelColor = WiFindPalette.ink.copy(alpha = 0.6f),
                    ),
                    label = { Text(stringResource(R.string.rate_detail_label), style = WiFindType.body1, color = WiFindPalette.ink.copy(alpha = 0.6f)) },
                    placeholder = { Text(stringResource(R.string.rate_detail_hint), style = WiFindType.body1, color = WiFindPalette.ink.copy(alpha = 0.4f)) },
                    shape = com.wifind.app.ui.theme.WiFindShapes.small,
                )

                SpotNameHints(
                    ui = ui.value,
                    spots = spots,
                    canPin = vm.canPinSpots(),
                    onPick = vm::pickSpot,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Task selection & star rating
        Box(
            Modifier
                .fillMaxWidth()
                .wiCard()
                .padding(16.dp),
        ) {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Select Tasks & Rate", style = WiFindType.sectionHeading, color = WiFindPalette.ink)
                Text(
                    stringResource(R.string.rate_select_tasks),
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink.copy(alpha = 0.7f),
                )

                Spacer(Modifier.height(8.dp))

                Purpose.entries.forEachIndexed { index, purpose ->
                    val checked = purpose in ui.value.checked
                    val stars = ui.value.stars[purpose] ?: 0
                    val error = ui.value.ratingError != null && checked && stars == 0

                    if (index > 0) {
                        androidx.compose.material3.HorizontalDivider(thickness = 0.5.dp, color = WiFindPalette.cardBorder)
                    }
                    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(
                            Modifier.fillMaxWidth().clickable { vm.toggle(purpose) },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { vm.toggle(purpose) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = WiFindPalette.navy,
                                    uncheckedColor = WiFindPalette.cardBorder,
                                ),
                            )
                            Icon(taskIcon(purpose), null, tint = WiFindPalette.ink, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(purpose.label, style = WiFindType.body1, color = WiFindPalette.ink, modifier = Modifier.weight(1f))
                        }

                        if (checked) {
                            // Stars and hint start at the same x as the task icon (checkbox is 48dp wide)
                            Row(Modifier.padding(start = 48.dp)) {
                                (1..5).forEach { n ->
                                    Box(
                                        Modifier.size(36.dp).clickable { vm.setStars(purpose, n) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (n <= stars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                            contentDescription = "$n star${if (n > 1) "s" else ""}",
                                            tint = if (n <= stars) WiFindPalette.navy else WiFindPalette.cardBorder,
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                }
                            }
                            StarHint(
                                purpose = purpose,
                                stars = stars,
                                error = error,
                                modifier = Modifier.padding(start = 48.dp, top = 2.dp, bottom = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Manual carrier/gen fallback
        if (currentTest != null && needsManualCarrier(currentTest)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .wiCard()
                    .padding(16.dp),
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Carrier not detected", style = WiFindType.sectionHeading, color = WiFindPalette.ink)
                    Text(
                        "Your phone couldn't identify the carrier. Please select manually:",
                        style = WiFindType.cardSubtitle,
                        color = WiFindPalette.ink.copy(alpha = 0.7f),
                    )
                    CarrierDropdown(selected = ui.value.manualCarrier, onSelect = vm::setManualCarrier)
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        if (currentTest != null && needsManualGen(currentTest)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .wiCard()
                    .padding(16.dp),
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Network type not detected", style = WiFindType.sectionHeading, color = WiFindPalette.ink)
                    Text(
                        "Your phone couldn't identify the network generation. Please select manually:",
                        style = WiFindType.cardSubtitle,
                        color = WiFindPalette.ink.copy(alpha = 0.7f),
                    )
                    NetworkGenDropdown(selected = ui.value.manualGen, onSelect = vm::setManualGen)
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // Submit button (not available on Wi-Fi: only mobile data tests can be rated)
        val onWifi = currentTest != null &&
            (currentTest.report.transport == Transport.WIFI || currentTest.report.carrier == Carrier.WIFI)
        if (onWifi) {
            Text(
                stringResource(R.string.rate_wifi_blocked),
                style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Medium),
                color = WiFindPalette.errorRed,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        } else if (ui.value.place == RateViewModel.Place.OUTSIDE || ui.value.place == RateViewModel.Place.NO_LOCATION) {
            Text(
                stringResource(
                    if (ui.value.place == RateViewModel.Place.OUTSIDE) R.string.rate_outside_campus
                    else R.string.rate_location_needed
                ),
                style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Medium),
                color = WiFindPalette.errorRed,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            PrimaryButton(
                text = if (ui.value.submitting) stringResource(R.string.rate_submitting) else stringResource(R.string.rate_submit),
                onClick = { vm.submit(onSubmitted) },
                loading = ui.value.submitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (ui.value.submitError != null) {
            Spacer(Modifier.height(12.dp))
            Text(ui.value.submitError!!, style = WiFindType.cardSubtitle, color = WiFindPalette.errorRed, textAlign = TextAlign.Center)
        }
    }

    // New Area Dialog
    if (ui.value.showNewAreaDialog) {
        NewAreaDialog(
            areas = areas,
            onCreate = { name ->
                vm.setShowNewAreaDialog(false)
                vm.addArea(name)
            },
            onUseExisting = { area ->
                vm.setShowNewAreaDialog(false)
                vm.setArea(area)
            },
            onCancel = { vm.setShowNewAreaDialog(false) },
        )
    }

    // Star Rating Guide Dialog
    if (showGuide) {
        StarGuideSheet(onDismiss = { showGuide = false })
    }
}

/** "You're at Cafeteria", "You're 45 m from Cafeteria", or why rating is blocked. */
@Composable
private fun LocationStatus(ui: RateViewModel.UiState, onUseArea: (Area) -> Unit) {
    val n = ui.nearest
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        when (ui.place) {
            RateViewModel.Place.CHECKING ->
                Text(stringResource(R.string.rate_loc_checking), style = WiFindType.cardSubtitle, color = WiFindPalette.ink.copy(alpha = 0.7f))
            RateViewModel.Place.NO_LOCATION ->
                Text(stringResource(R.string.rate_location_needed), style = WiFindType.cardSubtitle, color = WiFindPalette.errorRed)
            RateViewModel.Place.OUTSIDE ->
                Text(stringResource(R.string.rate_outside_campus), style = WiFindType.cardSubtitle, color = WiFindPalette.errorRed)
            RateViewModel.Place.ON_CAMPUS -> when {
                n == null -> Unit
                n.proximity == AreaMatcher.Proximity.AT -> Text(
                    stringResource(R.string.rate_loc_at, n.area.name, AreaMatcher.formatDistance(n.meters)),
                    style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
                    color = WiFindPalette.ratingGood,
                )
                n.proximity == AreaMatcher.Proximity.NEAR -> {
                    Text(
                        stringResource(R.string.rate_loc_near, AreaMatcher.formatDistance(n.meters), n.area.name),
                        style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
                        color = WiFindPalette.ink,
                    )
                    if (ui.areaId != n.area.id) {
                        Text(
                            stringResource(R.string.rate_loc_use, n.area.name),
                            style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
                            color = WiFindPalette.navy,
                            modifier = Modifier.clickable { onUseArea(n.area) }.padding(vertical = 4.dp),
                        )
                    }
                }
                else -> Text(
                    stringResource(R.string.rate_loc_far, n.area.name, AreaMatcher.formatDistance(n.meters)),
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink.copy(alpha = 0.7f),
                )
            }
        }
    }
}

@Composable
private fun DropdownAreaField(
    label: String,
    areas: List<Area>,
    selectedAreaId: String?,
    selectedAreaName: String,
    onSelect: (Area) -> Unit,
    onNew: () -> Unit,
    canAdd: Boolean,
    hereLat: Double?,
    hereLon: Double?,
) {
    var open by remember { mutableStateOf(false) }
    val shape = com.wifind.app.ui.theme.WiFindShapes.small

    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, style = WiFindType.body1, color = WiFindPalette.ink)
        Box {
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(shape)
                .background(WiFindPalette.card)
                .border(1.dp, WiFindPalette.cardBorder, shape)
                .clickable { open = true }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(AppIcons.pin(), null, tint = WiFindPalette.ink, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text(selectedAreaName, style = WiFindType.body1, color = WiFindPalette.ink, modifier = Modifier.weight(1f))
                Icon(Icons.Filled.KeyboardArrowDown, "Choose area", tint = WiFindPalette.ink)
            }
        }

        androidx.compose.material3.DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.background(WiFindPalette.surface),
        ) {
            areas.forEach { area ->
                val isSelected = area.id == selectedAreaId
                val reachable = hereLat == null || hereLon == null || AreaMatcher.isInRange(area, hereLat, hereLon)
                androidx.compose.material3.DropdownMenuItem(
                    enabled = reachable,
                    text = {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (isSelected) Icon(Icons.Filled.CheckCircle, null, tint = WiFindPalette.navy, modifier = Modifier.size(18.dp))
                            else Spacer(Modifier.size(18.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                area.name,
                                color = WiFindPalette.ink.copy(alpha = if (reachable) 1f else 0.4f),
                                style = WiFindType.body1,
                                modifier = Modifier.weight(1f),
                            )
                            if (hereLat != null && hereLon != null && area.hasLocation) {
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    AreaMatcher.formatDistance(AreaMatcher.distanceMeters(hereLat, hereLon, area.lat!!, area.lon!!)),
                                    color = WiFindPalette.ink.copy(alpha = 0.6f),
                                    style = WiFindType.caption,
                                )
                            }
                        }
                    },
                    onClick = { onSelect(area); open = false },
                )
            }

            if (canAdd) {
            androidx.compose.material3.HorizontalDivider(thickness = 0.5.dp, color = WiFindPalette.cardBorder)
            androidx.compose.material3.DropdownMenuItem(
                text = {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Add, null, tint = WiFindPalette.navy, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(stringResource(R.string.rate_area_new), color = WiFindPalette.navy, style = WiFindType.body1.copy(fontWeight = FontWeight.Medium))
                    }
                },
                onClick = { onNew(); open = false },
            )
            }
        }
        }
    }
}

@Composable
private fun NewAreaDialog(
    areas: List<Area>,
    onCreate: (String) -> Unit,
    onUseExisting: (Area) -> Unit,
    onCancel: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.rate_area_new), style = WiFindType.cardTitle, color = WiFindPalette.ink) },
        text = {
            Column(Modifier.padding(vertical = 8.dp)) {
                androidx.compose.material3.TextField(
                    value = name,
                    onValueChange = {
                        name = it.take(AreaMatcher.MAX_AREA_NAME)
                        if (it.isNotBlank()) error = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    // Placeholder (not label): the hint disappears as soon as the student types
                    placeholder = { Text(stringResource(R.string.rate_area_new_hint), style = WiFindType.body1, color = WiFindPalette.ink.copy(alpha = 0.4f)) },
                    textStyle = WiFindType.body1,
                    colors = androidx.compose.material3.TextFieldDefaults.colors(
                        focusedContainerColor = WiFindPalette.card,
                        unfocusedContainerColor = WiFindPalette.card,
                        focusedIndicatorColor = WiFindPalette.navy,
                        unfocusedIndicatorColor = WiFindPalette.cardBorder,
                        cursorColor = WiFindPalette.navy,
                        focusedTextColor = WiFindPalette.ink,
                        unfocusedTextColor = WiFindPalette.ink,
                        focusedPlaceholderColor = WiFindPalette.ink.copy(alpha = 0.4f),
                        unfocusedPlaceholderColor = WiFindPalette.ink.copy(alpha = 0.4f),
                        focusedLabelColor = WiFindPalette.ink.copy(alpha = 0.6f),
                        unfocusedLabelColor = WiFindPalette.ink.copy(alpha = 0.6f),
                        errorIndicatorColor = WiFindPalette.errorRed,
                        errorLabelColor = WiFindPalette.errorRed,
                    ),
                    isError = error.isNotBlank(),
                    // No supporting text slot unless there is an error, so there is no empty gap
                    supportingText = if (error.isNotBlank()) {
                        { Text(error, style = WiFindType.caption, color = WiFindPalette.errorRed) }
                    } else null,
                )
                val close = SpotNames.closeArea(name, areas)
                if (close != null) {
                    Text(
                        stringResource(R.string.rate_did_you_mean, close.name),
                        style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
                        color = WiFindPalette.navy,
                        modifier = Modifier
                            .clickable { onUseExisting(close) }
                            .padding(vertical = 8.dp),
                    )
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isBlank()) {
                        error = "Please enter an area name"
                    } else {
                        onCreate(trimmed)
                    }
                },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = WiFindPalette.navy),
            ) {
                Text(stringResource(R.string.rate_area_new_save), style = WiFindType.buttonLabel, color = WiFindPalette.onNavy)
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onCancel) {
                Text("Cancel", style = WiFindType.buttonLabel, color = WiFindPalette.navy)
            }
        },
    )
}

/** Shows what will happen to the spot name, existing spots, and "Did you mean...?". */
@Composable
private fun SpotNameHints(
    ui: RateViewModel.UiState,
    spots: List<Spot>,
    canPin: Boolean,
    onPick: (Spot) -> Unit,
) {
    val name = ui.spotName ?: return
    val existing = spots.firstOrNull { it.nameKey == Spot.keyOf(name) }

    Text(
        stringResource(R.string.rate_spot_name, name),
        style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
        color = WiFindPalette.ink,
    )
    if (existing != null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CheckCircle, null, tint = WiFindPalette.ratingGood, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.rate_name_existing),
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ratingGood,
            )
        }
    } else {
        val close = SpotNames.closeMatch(name, spots)
        if (close != null) {
            Text(
                stringResource(R.string.rate_did_you_mean, close.name),
                style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
                color = WiFindPalette.navy,
                modifier = Modifier.clickable { onPick(close) }.padding(vertical = 4.dp),
            )
        }
        Text(
            stringResource(if (canPin) R.string.rate_name_new else R.string.rate_name_no_location),
            style = WiFindType.caption,
            color = WiFindPalette.ink.copy(alpha = 0.7f),
        )
    }

    // Existing spots in the same area, so students reuse them instead of making copies
    val sameArea = spots.filter { ui.areaId != null && it.areaId == ui.areaId && it.id != existing?.id }
    if (sameArea.isNotEmpty()) {
        Text(
            stringResource(R.string.rate_spots_in_area),
            style = WiFindType.caption,
            color = WiFindPalette.ink.copy(alpha = 0.7f),
        )
        sameArea.take(5).forEach { spot ->
            Text(
                spot.name,
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.navy,
                modifier = Modifier.fillMaxWidth().clickable { onPick(spot) }.padding(vertical = 4.dp),
            )
        }
    }
}

private fun taskIcon(purpose: Purpose): ImageVector = when (purpose) {
    Purpose.STREAMING -> Icons.Filled.PlayCircle
    Purpose.ONLINE_CLASS -> Icons.Filled.Videocam
    Purpose.UPLOADING -> Icons.Filled.CloudUpload
    Purpose.DOWNLOADING -> Icons.Filled.CloudDownload
    Purpose.BROWSING -> Icons.Filled.Language
}

@Composable
private fun CarrierDropdown(selected: Carrier?, onSelect: (Carrier) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .wiCard()
                .clickable { open = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(selected?.label ?: "Select carrier", style = WiFindType.body1, color = WiFindPalette.ink)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Filled.KeyboardArrowDown, "Choose carrier", tint = WiFindPalette.ink)
        }
        androidx.compose.material3.DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.background(WiFindPalette.surface),
        ) {
            listOf(Carrier.GLOBE, Carrier.SMART, Carrier.DITO).forEach { c ->
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(c.label, color = WiFindPalette.ink, style = WiFindType.body1, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) },
                    onClick = { onSelect(c); open = false },
                )
            }
        }
    }
}

@Composable
private fun NetworkGenDropdown(selected: NetworkGen?, onSelect: (NetworkGen) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .wiCard()
                .clickable { open = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(selected?.label ?: "Select network type", style = WiFindType.body1, color = WiFindPalette.ink)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Filled.KeyboardArrowDown, "Choose network type", tint = WiFindPalette.ink)
        }
        androidx.compose.material3.DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.background(WiFindPalette.surface),
        ) {
            listOf(NetworkGen.G4, NetworkGen.G5, NetworkGen.G3).forEach { g ->
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(g.label, color = WiFindPalette.ink, style = WiFindType.body1, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) },
                    onClick = { onSelect(g); open = false },
                )
            }
        }
    }
}

@Composable
private fun ConnectionTestCard(test: TestResult) {
    Box(
        Modifier
            .fillMaxWidth()
            .wiCard()
            .padding(16.dp),
    ) {
        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Connection Test", style = WiFindType.sectionHeading, color = WiFindPalette.ink)
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (test.report.transport) {
                    Transport.WIFI -> Icon(AppIcons.wifi(), null, tint = WiFindPalette.ink, modifier = Modifier.size(40.dp))
                    Transport.CELLULAR -> Icon(Icons.Filled.SignalCellularAlt, null, tint = WiFindPalette.ink, modifier = Modifier.size(40.dp))
                    else -> Icon(Icons.Filled.WifiOff, null, tint = WiFindPalette.ink, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    // carrierLabel already includes the network type ("Globe · 4G"), so do not repeat it below
                    Text(test.carrierLabel, style = WiFindType.cardTitle, color = WiFindPalette.ink)
                    if (test.report.transport == Transport.WIFI) {
                        Text(stringResource(R.string.rate_wifi_note), style = WiFindType.cardSubtitle, color = WiFindPalette.ink)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            InfoRow("Download", test.downloadLabel)
            InfoRow("Latency", test.latencyLabel)
            InfoRow("Signal", test.signalLabel)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = WiFindType.cardSubtitle, color = WiFindPalette.ink.copy(alpha = 0.7f))
        Text(value, style = WiFindType.cardSubtitle, color = WiFindPalette.ink)
    }
}

