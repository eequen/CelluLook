package com.wifind.app.ui.screens.compare

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wifind.app.R
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.repository.CarrierStats
import com.wifind.app.data.repository.SpotStats
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.ui.components.ScreenTitle
import com.wifind.app.ui.components.wiCard
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.state.SharedState
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CompareScreen() {
    val summaries by WiFindRepository.summaries.collectAsState()
    val selectedId by SharedState.compareSpotId.collectAsState()
    var purpose by rememberSaveable { mutableStateOf<Purpose?>(null) }
    var carrierFilter by rememberSaveable { mutableStateOf<Carrier?>(null) }

    val selected = summaries.firstOrNull { it.spot.id == selectedId }
    val reports = selected?.reports.orEmpty()
    val stats = SpotStats.carrierStats(reports, purpose)
    val best = SpotStats.bestCarrier(stats, purpose)
    val lastTested = reports
        .filter { purpose == null || it.rating(purpose!!) in 1..5 }
        .maxOfOrNull { it.createdEpochMs }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
    ) {
        ScreenTitle(
            "Compare Carriers",
            "Compare mobile network performance at a campus spot.",
            modifier = Modifier.padding(horizontal = WiFindDimens.screenHPadding),
        )
        Spacer(Modifier.height(20.dp))

        LocationDropdown(
            names = summaries.sortedBy { it.spot.name }.map { it.spot.id to it.spot.name },
            selectedName = selected?.spot?.name,
            selectedDetail = selected?.let { "${it.reportCount} test${if (it.reportCount == 1) "" else "s"}" },
            onPick = { SharedState.compareSpotId.value = it },
            modifier = Modifier.padding(horizontal = WiFindDimens.screenHPadding),
        )
        Spacer(Modifier.height(14.dp))

        // Carrier filter chips
        CarrierFilterChips(
            selected = carrierFilter,
            onSelect = { carrierFilter = it },
            modifier = Modifier.padding(horizontal = WiFindDimens.screenHPadding),
        )
        Spacer(Modifier.height(14.dp))

        Row(
            Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = WiFindDimens.screenHPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Purpose.entries.forEach { p ->
                Chip(p.label, selected = purpose == p) { purpose = if (purpose == p) null else p }
            }
        }
        Spacer(Modifier.height(18.dp))

        // Filter stats by carrier if selected
        val filteredStats = if (carrierFilter == null) stats else stats.filter { it.carrier == carrierFilter }
        ComparisonTable(filteredStats, Modifier.padding(horizontal = WiFindDimens.screenHPadding))
        Spacer(Modifier.height(16.dp))

        InfoCard(
            icon = AppIcons.clock(),
            title = "Last Tested",
            body = when {
                selected == null -> "Select a campus location"
                lastTested == null -> "No tests yet"
                else -> formatTestedAt(lastTested)
            },
            modifier = Modifier.padding(horizontal = WiFindDimens.screenHPadding),
        )
        Spacer(Modifier.height(14.dp))
        InfoCard(
            icon = rememberVectorPainter(Icons.Outlined.StarBorder),
            title = when {
                selected == null -> "Pick a spot to see the best carrier."
                best == null -> "Not enough mobile data tests yet."
                purpose != null -> "${best.label} performs best for ${purpose!!.label}."
                else -> "${best.label} performs best."
            },
            body = null,
            modifier = Modifier.padding(horizontal = WiFindDimens.screenHPadding),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Based on students' tests on mobile data. Wi-Fi tests are not counted here.",
            style = WiFindType.cardSubtitle.copy(fontSize = 11.sp),
            color = WiFindPalette.cardBorder,
            modifier = Modifier.padding(horizontal = WiFindDimens.screenHPadding),
        )
    }
}

@Composable
private fun CarrierFilterChips(
    selected: Carrier?,
    onSelect: (Carrier?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val chips: List<Pair<Carrier?, String>> = listOf(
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
                    .clickable { onSelect(carrier) }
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
private fun LocationDropdown(
    names: List<Pair<String, String>>,
    selectedName: String?,
    selectedDetail: String?,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    Box(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .wiCard()
                .clickable { open = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(AppIcons.pin(), null, tint = WiFindPalette.ink, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    selectedName ?: "Select campus location",
                    style = WiFindType.cardTitle,
                    color = WiFindPalette.ink,
                )
                Text(
                    selectedDetail ?: "Library, laboratory, classroom...",
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink,
                )
            }
            Icon(Icons.Filled.KeyboardArrowDown, "Choose location", tint = WiFindPalette.ink)
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.background(WiFindPalette.surface),
        ) {
            if (names.isEmpty()) {
                DropdownMenuItem(text = { Text("No spots yet") }, onClick = { open = false })
            }
            names.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name, color = WiFindPalette.ink) },
                    onClick = { onPick(id); open = false },
                )
            }
        }
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Text(
        text = label,
        style = WiFindType.chipLabel.copy(fontWeight = FontWeight.Normal),
        color = if (selected) WiFindPalette.onNavy else WiFindPalette.ink,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) WiFindPalette.selectedFill else WiFindPalette.card)
            .border(1.dp, WiFindPalette.cardBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun ComparisonTable(stats: List<CarrierStats>, modifier: Modifier = Modifier) {
    val rows = listOf(
        "Download Speed\n(Mbps)" to stats.map { s -> s.avgDownloadMbps?.let { fmt("%.1f", it) } },
        "Latency (ms)" to stats.map { s -> s.avgLatencyMs?.let { fmt("%.0f", it) } },
        "Signal Strength\n(dBm)" to stats.map { s -> s.avgSignalDbm?.let { fmt("%.0f", it) } },
    )
    Column(modifier.fillMaxWidth().wiCard()) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Cell("Metric", header = true, weight = 1.6f)
            stats.forEach { Cell(it.carrier.label, header = true, weight = 1f) }
        }
        rows.forEach { (label, values) ->
            Row(Modifier.height(IntrinsicSize.Min)) {
                Cell(label, header = false, weight = 1.6f)
                values.forEach { Cell(it ?: "-", header = false, weight = 1f) }
            }
        }
    }
}

@Composable
private fun RowScope.Cell(text: String, header: Boolean, weight: Float) {
    Box(
        Modifier
            .weight(weight)
            .fillMaxHeight()
            .heightIn(min = if (header) 52.dp else 56.dp)
            .border(0.5.dp, WiFindPalette.cardBorder)
            .padding(6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = if (header) WiFindType.cardTitle else WiFindType.cardSubtitle,
            color = WiFindPalette.ink,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun InfoCard(icon: Painter, title: String, body: String?, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .wiCard()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = WiFindPalette.ink, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = WiFindType.cardTitle, color = WiFindPalette.ink)
            if (body != null) Text(body, style = WiFindType.cardSubtitle, color = WiFindPalette.ink)
        }
    }
}

private fun fmt(pattern: String, v: Double) = String.format(Locale.US, pattern, v)

private fun formatTestedAt(epochMs: Long): String {
    val time = SimpleDateFormat("h:mm a", Locale.US).format(Date(epochMs))
    val then = Calendar.getInstance().apply { timeInMillis = epochMs }
    val now = Calendar.getInstance()
    fun sameDay(a: Calendar, b: Calendar) =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    val yesterday = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when {
        sameDay(then, now) -> "Today, $time"
        sameDay(then, yesterday) -> "Yesterday, $time"
        else -> SimpleDateFormat("MMM d, h:mm a", Locale.US).format(Date(epochMs))
    }
}