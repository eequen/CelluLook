package com.wifind.app.ui.screens.rate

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.ui.components.BackTitleRow
import com.wifind.app.ui.components.NoticeCard
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.SuggestionList
import com.wifind.app.ui.components.WiTextField
import com.wifind.app.ui.components.wiCard
import com.wifind.app.ui.screens.spots.TestResultRows
import com.wifind.app.ui.state.SharedState
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import kotlinx.coroutines.delay

@Composable
fun RateScreen(
    onBack: () -> Unit,
    onSubmitted: (isNewSpot: Boolean) -> Unit,
    vm: RateViewModel = viewModel(),
) {
    val ui by vm.ui.collectAsState()
    val test by SharedState.lastTest.collectAsState()
    val spots by WiFindRepository.spots.collectAsState()
    val focus = LocalFocusManager.current
    var nameFocusedTyping by remember { mutableStateOf(false) }

    val suggestions = remember(ui.locationName, spots) {
        val exact = WiFindRepository.findByName(ui.locationName)
        if (exact != null) emptyList()
        else WiFindRepository.search(ui.locationName, limit = 4).map { it.id to it.name }
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        BackTitleRow(title = "Rate Connection Quality", onBack = onBack)

        Box(Modifier.weight(1f)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = WiFindDimens.screenHPadding),
            ) {
                WiTextField(
                    value = ui.locationName,
                    onValueChange = { vm.setName(it); nameFocusedTyping = true },
                    placeholder = "Enter Location Name",
                    onDone = { focus.clearFocus(); nameFocusedTyping = false },
                )
                ErrorText(ui.nameError)
                if (ui.locationName.isNotBlank() && WiFindRepository.findByName(ui.locationName) != null) {
                    HintText("Adding your rating to this existing spot.")
                }
                Spacer(Modifier.height(16.dp))

                val t = test
                if (t == null) {
                    NoticeCard("No connection test yet", "Go back to Spots and tap Test my connection first.")
                } else {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .wiCard()
                            .padding(16.dp),
                    ) {
                        Text("Connection Test Results", style = WiFindType.cardTitle, color = WiFindPalette.ink)
                        Spacer(Modifier.height(8.dp))
                        TestResultRows(t)
                    }
                }

                Spacer(Modifier.height(28.dp))
                Text("Rate your experience", style = WiFindType.sectionHeading, color = WiFindPalette.ink)
                Text(
                    "Select all tasks you've tried at this location.",
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink,
                )
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Purpose.entries.forEach { p ->
                        TaskCard(
                            purpose = p,
                            checked = p in ui.checked,
                            stars = ui.stars[p] ?: 0,
                            onToggle = { vm.toggle(p) },
                            onStars = { vm.setStars(p, it) },
                        )
                    }
                }
                ErrorText(ui.ratingError)
                Spacer(Modifier.height(20.dp))
            }

            if (nameFocusedTyping && suggestions.isNotEmpty()) {
                SuggestionList(
                    names = suggestions,
                    onPick = { id ->
                        spots.firstOrNull { it.id == id }?.let { vm.setName(it.name) }
                        nameFocusedTyping = false
                        focus.clearFocus()
                    },
                    modifier = Modifier
                        .padding(top = 54.dp, start = WiFindDimens.screenHPadding, end = WiFindDimens.screenHPadding)
                        .zIndex(2f),
                )
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = WiFindDimens.buttonHInset, vertical = 12.dp),
        ) {
            ErrorText(ui.submitError, center = true)
            PrimaryButton(
                text = "Submit Ratings",
                loading = ui.submitting,
                onClick = {
                    focus.clearFocus()
                    vm.submit(onSubmitted)
                },
            )
        }
    }
}

@Composable
private fun TaskCard(
    purpose: Purpose,
    checked: Boolean,
    stars: Int,
    onToggle: () -> Unit,
    onStars: (Int) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .wiCard()
            .clickable(onClick = onToggle)
            .padding(start = 4.dp, end = 14.dp, top = 6.dp, bottom = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = WiFindPalette.navy,
                uncheckedColor = WiFindPalette.cardBorder,
            ),
        )
        Column(Modifier.weight(1f).padding(top = 8.dp)) {
            Text(purpose.label, style = WiFindType.cardTitle, color = WiFindPalette.ink)
            Text(purpose.description, style = WiFindType.cardSubtitle, color = WiFindPalette.ink)
            if (checked) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    (1..5).forEach { n ->
                        Icon(
                            imageVector = if (n <= stars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "$n star${if (n > 1) "s" else ""}",
                            tint = if (n <= stars) WiFindPalette.navy else WiFindPalette.cardBorder,
                            modifier = Modifier
                                .size(28.dp)
                                .clickable { onStars(n) }
                                .padding(2.dp),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text("$stars/5", style = WiFindType.cardSubtitle, color = WiFindPalette.ink)
                }
            }
        }
    }
}

@Composable
private fun ErrorText(text: String?, center: Boolean = false) {
    if (text == null) return
    Text(
        text,
        style = WiFindType.cardSubtitle,
        color = WiFindPalette.errorRed,
        textAlign = if (center) TextAlign.Center else TextAlign.Start,
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp),
    )
}

@Composable
private fun HintText(text: String) {
    Text(text, style = WiFindType.cardSubtitle, color = WiFindPalette.ink, modifier = Modifier.padding(top = 6.dp))
}

@Composable
fun RateSuccessScreen(isNewSpot: Boolean, onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2_500)
        onDone()
    }
    Column(Modifier.fillMaxSize()) {
        BackTitleRow(title = "Rate Connection Quality", onBack = onDone)
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = WiFindPalette.ratingGood,
                modifier = Modifier.size(64.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Ratings Submitted Successfully!",
                style = WiFindType.cardTitle,
                color = WiFindPalette.ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = (if (isNewSpot) "Location added! " else "") +
                        "Your experience helps other students find the best spots for their needs!",
                style = WiFindType.cardSubtitle.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = WiFindPalette.ink,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            "Wait to be redirected...",
            style = WiFindType.cardSubtitle,
            color = WiFindPalette.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 40.dp),
        )
    }
}