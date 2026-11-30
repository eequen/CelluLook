package com.wifind.app.ui.screens.rate

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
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
import com.wifind.app.data.model.Transport
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.device.LocationHelper
import com.wifind.app.device.TestResult
import com.wifind.app.ui.components.BackTitleRow
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.ScreenTitle
import com.wifind.app.ui.components.StarRatingGuide
import com.wifind.app.ui.components.spotIcon
import com.wifind.app.ui.components.wiCard
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.FirebaseAuthHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Composable
fun RateScreen(
    onBack: () -> Unit,
    onSubmitted: (Boolean) -> Unit,
    vm: RateViewModel = viewModel(),
) {
    val test by com.wifind.app.ui.state.SharedState.lastTest.collectAsState()
    val areas by WiFindRepository.areas.collectAsState()
    val ui = vm.ui.collectAsState()
    val scope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
    val focus = LocalFocusManager.current
    val currentTest = test
    var showGuide by remember { mutableStateOf(false) }

    // Update areas and find nearest when test completes
    LaunchedEffect(currentTest, areas) {
        if (currentTest != null && areas.isNotEmpty() && ui.value.areaId == null) {
            val here = LocationHelper(vm.getApplication()).current()
            if (here != null) {
                val nearest = vm.findNearestArea(here.latitude, here.longitude, areas)
                if (nearest != null) {
                    vm.setArea(nearest)
                }
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(WiFindPalette.surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WiFindDimens.screenHPadding, vertical = 16.dp)
            .imePadding()
            .navigationBarsPadding(),
    ) {
        BackTitleRow(title = stringResource(R.string.rate_title), onBack = onBack)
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

        // Location name field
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
                Text("Location Name", style = WiFindType.sectionHeading, color = WiFindPalette.ink)
                Text(
                    "Enter the name of this campus spot. If it already exists, your rating will be added to it.",
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink.copy(alpha = 0.7f),
                )
                Spacer(Modifier.height(4.dp))
                androidx.compose.material3.TextField(
                    value = ui.value.locationName,
                    onValueChange = vm::setName,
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
                        errorIndicatorColor = WiFindPalette.errorRed,
                        errorLabelColor = WiFindPalette.errorRed,
                    ),
                    label = { Text("Enter Location Name", style = WiFindType.body1, color = WiFindPalette.ink.copy(alpha = 0.6f)) },
                    isError = ui.value.nameError != null,
                    supportingText = { if (ui.value.nameError != null) Text(ui.value.nameError!!, style = WiFindType.caption, color = WiFindPalette.errorRed) },
                    shape = com.wifind.app.ui.theme.WiFindShapes.small,
                )

                // Show if existing spot
                val existing = WiFindRepository.findByName(ui.value.locationName)
                if (existing != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.CheckCircle, null, tint = WiFindPalette.ratingGood, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.rate_name_existing),
                            style = WiFindType.cardSubtitle,
                            color = WiFindPalette.ratingGood,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Area/Detail fields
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
                Text("Area & Detail", style = WiFindType.sectionHeading, color = WiFindPalette.ink)

                // Area dropdown
                val areaNames = areas.map { it.id to it.name } + listOf("new" to stringResource(R.string.rate_area_new))
                val currentAreaId = ui.value.areaId
                val currentAreaName = ui.value.areaName ?: stringResource(R.string.rate_area_auto)

                DropdownAreaField(
                    label = stringResource(R.string.rate_area_label),
                    areas = areas,
                    selectedAreaId = currentAreaId,
                    selectedAreaName = currentAreaName,
                    onSelect = { area -> vm.setArea(area) },
                    onAuto = { vm.setArea(null) },
                    onNew = { vm.setShowNewAreaDialog(true) },
                )

                // Detail text field
                androidx.compose.material3.TextField(
                    value = ui.value.detail ?: "",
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
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Select Tasks & Rate", style = WiFindType.sectionHeading, color = WiFindPalette.ink)
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = stringResource(R.string.star_guide_title),
                        tint = WiFindPalette.navy,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { showGuide = true },
                    )
                }
                Text(
                    stringResource(R.string.rate_select_tasks),
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink.copy(alpha = 0.7f),
                )

                // Star rating guide inline (compact)
                StarRatingGuide(compact = true)

                Spacer(Modifier.height(8.dp))

                Purpose.entries.forEach { purpose ->
                    val checked = purpose in ui.value.checked
                    val stars = ui.value.stars[purpose] ?: 0
                    val error = ui.value.ratingError != null && checked && stars == 0

                    Column(
                        Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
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
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { vm.toggle(purpose) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(spotIcon(purpose.label), null, tint = WiFindPalette.ink, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(purpose.label, style = WiFindType.body1, color = WiFindPalette.ink, modifier = Modifier.weight(1f))
                            }
                        }

                        if (checked) {
                            Row(
                                Modifier.fillMaxWidth().padding(start = 32.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                (1..5).forEach { n ->
                                    Icon(
                                        imageVector = if (n <= stars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                        contentDescription = "$n star${if (n > 1) "s" else ""}",
                                        tint = if (n <= stars) WiFindPalette.navy else WiFindPalette.cardBorder,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clickable { vm.setStars(purpose, n) },
                                    )
                                }
                            }
                            if (error) {
                                Text(
                                    "Tap a star to rate",
                                    style = WiFindType.caption,
                                    color = WiFindPalette.errorRed,
                                    modifier = Modifier.padding(start = 32.dp),
                                )
                            }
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

        // Submit button
        PrimaryButton(
            text = if (ui.value.submitting) stringResource(R.string.rate_submitting) else stringResource(R.string.rate_submit),
            onClick = { vm.submit(onSubmitted) },
            loading = ui.value.submitting,
            modifier = Modifier.fillMaxWidth(),
        )

        if (ui.value.submitError != null) {
            Spacer(Modifier.height(12.dp))
            Text(ui.value.submitError!!, style = WiFindType.cardSubtitle, color = WiFindPalette.errorRed, textAlign = TextAlign.Center)
        }

        // Wi-Fi test note
        if (currentTest != null && currentTest.report.transport == Transport.WIFI) {
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.rate_wifi_note),
                style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Medium),
                color = WiFindPalette.navy,
                textAlign = TextAlign.Center,
            )
        }
    }

    // New Area Dialog — create the area in Firestore, then select it
    if (ui.value.showNewAreaDialog) {
        NewAreaDialog(
            onCreate = { name ->
                vm.setShowNewAreaDialog(false)
                scope.launch {
                    val uid = FirebaseAuthHelper.currentUid() ?: ""
                    val here = LocationHelper(vm.getApplication()).current()
                    val newAreaId = WiFindRepository.createArea(name, here?.latitude, here?.longitude, uid)
                    if (newAreaId.isNotBlank()) {
                        val newArea = areas.firstOrNull { it.id == newAreaId }
                        newArea?.let { vm.setArea(it) }
                    }
                }
            },
            onCancel = { vm.setShowNewAreaDialog(false) },
        )
    }

    // Star Rating Guide Dialog
    if (showGuide) {
        StarRatingGuide(onDismiss = { showGuide = false })
    }
}

@Composable
private fun DropdownAreaField(
    label: String,
    areas: List<Area>,
    selectedAreaId: String?,
    selectedAreaName: String,
    onSelect: (Area) -> Unit,
    onAuto: () -> Unit,
    onNew: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val shape = com.wifind.app.ui.theme.WiFindShapes.small

    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, style = WiFindType.body1, color = WiFindPalette.ink)
        Box(
            Modifier
                .fillMaxWidth()
                .wiCard()
                .clickable { open = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(AppIcons.pin(), null, tint = WiFindPalette.ink, modifier = Modifier.size(24.dp))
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
            // Auto option
            androidx.compose.material3.DropdownMenuItem(
                text = {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.CheckCircle, null, tint = WiFindPalette.navy, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(stringResource(R.string.rate_area_auto), color = WiFindPalette.ink, style = WiFindType.body1)
                    }
                },
                onClick = { onAuto(); open = false },
            )
            androidx.compose.material3.HorizontalDivider(thickness = 0.5.dp, color = WiFindPalette.cardBorder)

            areas.forEach { area ->
                val isSelected = area.id == selectedAreaId
                androidx.compose.material3.DropdownMenuItem(
                    text = {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (isSelected) Icon(Icons.Filled.CheckCircle, null, tint = WiFindPalette.navy, modifier = Modifier.size(18.dp))
                            else Spacer(Modifier.size(18.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(area.name, color = WiFindPalette.ink, style = WiFindType.body1)
                        }
                    },
                    onClick = { onSelect(area); open = false },
                )
            }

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

@Composable
private fun NewAreaDialog(
    onCreate: (String) -> Unit,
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
                        name = it
                        if (it.isNotBlank()) error = ""
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    singleLine = true,
                    label = { Text(stringResource(R.string.rate_area_new_hint), style = WiFindType.body1, color = WiFindPalette.ink.copy(alpha = 0.6f)) },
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
                    supportingText = { if (error.isNotBlank()) Text(error, style = WiFindType.caption, color = WiFindPalette.errorRed) },
                )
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
                    Text(test.carrierLabel, style = WiFindType.cardTitle, color = WiFindPalette.ink)
                    Text(test.report.networkGen.label.ifBlank { "-" }, style = WiFindType.cardSubtitle, color = WiFindPalette.ink)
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

