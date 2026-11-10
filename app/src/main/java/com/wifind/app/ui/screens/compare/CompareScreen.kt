package com.wifind.app.ui.screens.compare

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wifind.app.R
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.CarrierMetrics
import com.wifind.app.data.repository.CarrierComparison
import com.wifind.app.di.AppGraph
import com.wifind.app.ui.components.ErrorState
import com.wifind.app.ui.components.FilterChipRow
import com.wifind.app.ui.components.InfoCard
import com.wifind.app.ui.components.SpotPicker
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindTheme
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.ui.viewmodel.CompareUiState
import com.wifind.app.ui.viewmodel.CompareViewModel
import com.wifind.app.util.Freshness
import java.util.Locale

/**
 * Compare screen (UI_SPEC §5.3): spot dropdown, purpose chips, the
 * Metric | Globe | Smart | DITO table, and the "Last Tested" /
 * "Best-performing Carrier" info cards.
 *
 * Two entry points share this content: the Compare tab (shell supplies the
 * AppHeader and bottom nav) and the pushed `compare/{spotId}` route with
 * [initialSpotId] preselected (§6). The pushed variant is not designed, so
 * it only adds a back row — reported as an §9-style default.
 */
@Composable
fun CompareScreen(
    modifier: Modifier = Modifier,
    initialSpotId: String? = null,
    onBack: (() -> Unit)? = null,
) {
    val vm: CompareViewModel = viewModel(
        initializer = { CompareViewModel(AppGraph.spotRepository, AppGraph.reportFeedRepository) },
    )
    val state by vm.uiState.collectAsStateWithLifecycle()
    val purpose by vm.purpose.collectAsStateWithLifecycle()
    LaunchedEffect(initialSpotId) {
        if (initialSpotId != null) vm.selectSpot(initialSpotId)
    }
    val success = state as? CompareUiState.Success
    val pushed = onBack != null

    Column(
        modifier
            .fillMaxSize()
            .then(if (pushed) Modifier.statusBarsPadding() else Modifier)
            .verticalScroll(rememberScrollState())
            .then(if (pushed) Modifier.navigationBarsPadding() else Modifier),
    ) {
        if (onBack != null) {
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = WiFindPalette.ink,
                    )
                }
                Text(
                    text = stringResource(R.string.compare_title),
                    style = WiFindType.screenTitle,
                    color = WiFindPalette.ink,
                )
            }
        }

        Column(Modifier.padding(horizontal = WiFindDimens.screenHPadding)) {
            if (onBack == null) {
                Text(
                    text = stringResource(R.string.compare_title),
                    style = WiFindType.screenTitle,
                    color = WiFindPalette.ink,
                )
            }
            Text(
                text = stringResource(R.string.compare_subtitle),
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ink,
            )
            Spacer(Modifier.height(24.dp))

            SpotPicker(
                spots = success?.spots.orEmpty(),
                selectedSpotId = success?.selectedSpotId,
                onSelect = vm::selectSpot,
            )
            Spacer(Modifier.height(32.dp))

            FilterChipRow(selected = purpose, onSelect = vm::setFilter)
            Spacer(Modifier.height(20.dp))

            when (val current = state) {
                is CompareUiState.Loading -> CompareTableSkeleton()
                is CompareUiState.Error -> ErrorState(
                    messageRes = R.string.compare_error,
                    onRetry = vm::retry,
                )
                is CompareUiState.Success -> {
                    ComparisonTable(metrics = current.metrics)
                    Spacer(Modifier.height(16.dp))
                    if (current.lastTestedEpochMs != null) {
                        InfoCard(
                            icon = AppIcons.clock(),
                            title = stringResource(R.string.info_last_tested),
                            text = Freshness.label(current.lastTestedEpochMs),
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                    val best = current.bestCarrier
                    if (best != null) {
                        InfoCard(
                            icon = AppIcons.lightbulb(),
                            title = stringResource(R.string.info_best_carrier),
                            text = stringResource(
                                R.string.compare_best_carrier_text,
                                carrierName(best),
                            ),
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

/** Column widths of the table: the Metric column is wider (UI_SPEC §5.3). */
private val tableColumnWeights = listOf(1.75f, 1f, 1f, 1f)

/**
 * Comparison table (§5.3): bordered cells inside a rounded `card` container;
 * carriers without data show "-". Header row uses [WiFindType.cardTitle],
 * body rows [WiFindType.bodyText].
 */
@Composable
private fun ComparisonTable(
    metrics: Map<Carrier, CarrierMetrics>,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    val dash = stringResource(R.string.compare_no_data)
    val carriers = CarrierComparison.campusCarriers

    Column(
        modifier
            .fillMaxWidth()
            .shadow(WiFindDimens.cardShadow, shape)
            .clip(shape)
            .background(WiFindPalette.card)
            .border(WiFindDimens.hairline, WiFindPalette.cardBorder, shape),
    ) {
        TableRow(
            cells = listOf(
                stringResource(R.string.compare_col_metric),
                stringResource(R.string.carrier_globe),
                stringResource(R.string.carrier_smart),
                stringResource(R.string.carrier_dito),
            ),
            style = WiFindType.cardTitle,
        )
        TableDivider()
        TableRow(
            cells = listOf(stringResource(R.string.compare_row_signal)) +
                carriers.map { metrics[it]?.signalDbm?.toString() ?: dash },
            style = WiFindType.bodyText,
        )
        TableDivider()
        TableRow(
            cells = listOf(stringResource(R.string.compare_row_download)) +
                carriers.map { carrier ->
                    metrics[carrier]?.downloadMbps
                        ?.let { String.format(Locale.US, "%.1f", it) }
                        ?: dash
                },
            style = WiFindType.bodyText,
        )
        TableDivider()
        TableRow(
            cells = listOf(stringResource(R.string.compare_row_latency)) +
                carriers.map { metrics[it]?.latencyMs?.toString() ?: dash },
            style = WiFindType.bodyText,
        )
    }
}

@Composable
private fun TableDivider() {
    HorizontalDivider(
        thickness = WiFindDimens.hairline,
        color = WiFindPalette.cardBorder,
    )
}

/** One table row: fixed height, cells centered, hairline between columns. */
@Composable
private fun TableRow(cells: List<String>, style: TextStyle, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .height(WiFindDimens.tableRowHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        cells.forEachIndexed { index, text ->
            if (index > 0) {
                Box(
                    Modifier
                        .width(WiFindDimens.hairline)
                        .fillMaxHeight()
                        .background(WiFindPalette.cardBorder),
                )
            }
            Box(
                Modifier
                    .weight(tableColumnWeights[index])
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = text,
                    style = style,
                    color = WiFindPalette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Table-shaped loading placeholder (§7: same shape as the loaded content). */
@Composable
private fun CompareTableSkeleton(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    Box(
        modifier
            .fillMaxWidth()
            .height(WiFindDimens.tableRowHeight * 4)
            .clip(shape)
            .background(WiFindPalette.navSelected),
    )
}

@Composable
private fun carrierName(carrier: Carrier): String = when (carrier) {
    Carrier.GLOBE -> stringResource(R.string.carrier_globe)
    Carrier.SMART -> stringResource(R.string.carrier_smart)
    Carrier.DITO -> stringResource(R.string.carrier_dito)
    Carrier.WIFI -> stringResource(R.string.carrier_wifi)
    Carrier.UNKNOWN -> stringResource(R.string.carrier_unknown)
}

// Placeholder data below: previews only (UI_SPEC §8).

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 360)
@Composable
private fun ComparisonTablePreview() {
    WiFindTheme {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(WiFindDimens.screenHPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ComparisonTable(
                metrics = mapOf(
                    Carrier.GLOBE to CarrierMetrics(-62, 24.8, 28),
                    Carrier.SMART to CarrierMetrics(-70, 18.7, 36),
                    Carrier.DITO to CarrierMetrics(-75, 12.5, 52),
                ),
            )
            InfoCard(
                icon = AppIcons.clock(),
                title = stringResource(R.string.info_last_tested),
                text = "Today, 10:42 AM",
            )
            InfoCard(
                icon = AppIcons.lightbulb(),
                title = stringResource(R.string.info_best_carrier),
                text = "Globe performs best overall.",
            )
        }
    }
}
