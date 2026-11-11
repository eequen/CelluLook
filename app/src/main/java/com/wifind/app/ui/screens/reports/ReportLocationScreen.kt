package com.wifind.app.ui.screens.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wifind.app.R
import com.wifind.app.di.AppGraph
import com.wifind.app.ui.components.ErrorState
import com.wifind.app.ui.components.FilterChipRow
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.SearchField
import com.wifind.app.ui.components.SpotCard
import com.wifind.app.ui.components.SpotCardSkeleton
import com.wifind.app.ui.components.spotIcon
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.ui.viewmodel.ReportViewModel
import com.wifind.app.ui.viewmodel.SpotsUiState
import com.wifind.app.ui.viewmodel.SpotsViewModel

/**
 * Reports step 2 (UI_SPEC §5.5): "Select Location" — search, purpose chips,
 * and every spot as a chevron card (no aggregate rating on this list, per the
 * mockup). Tapping a card selects it; the screen then collapses to the chosen
 * card above Next (mockup page 6) — tap that card to return to the list and
 * change it. Next stays disabled until a spot is chosen. The list/search/chips
 * state lives in [SpotsViewModel] (own instance, scoped to this step); the
 * selection lives in the flow-scoped [ReportViewModel].
 */
@Composable
fun ReportLocationScreen(
    vm: ReportViewModel,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val form by vm.form.collectAsStateWithLifecycle()
    val selected = form.selectedSpot

    val listVm: SpotsViewModel = viewModel(initializer = { SpotsViewModel(AppGraph.spotRepository) })
    val state by listVm.uiState.collectAsStateWithLifecycle()
    val query by listVm.query.collectAsStateWithLifecycle()
    val filter by listVm.filter.collectAsStateWithLifecycle()

    Column(modifier.fillMaxSize()) {
        if (selected == null) {
            Column(Modifier.fillMaxWidth().padding(horizontal = WiFindDimens.screenHPadding)) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.select_location_title),
                    style = WiFindType.screenTitle,
                    color = WiFindPalette.ink,
                )
                Spacer(Modifier.height(16.dp))
                SearchField(value = query, onValueChange = listVm::setQuery)
                Spacer(Modifier.height(12.dp))
                FilterChipRow(selected = filter, onSelect = listVm::setFilter)
                Spacer(Modifier.height(16.dp))
            }
            when (val current = state) {
                is SpotsUiState.Loading -> LoadingList(Modifier.weight(1f))
                is SpotsUiState.Error -> ErrorState(
                    onRetry = listVm::retry,
                    modifier = Modifier.weight(1f),
                )
                is SpotsUiState.Success -> {
                    if (current.spots.isEmpty()) {
                        EmptyList(
                            queryProvided = current.query.isNotBlank(),
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(WiFindDimens.spotCardSpacing),
                            contentPadding = PaddingValues(
                                horizontal = WiFindDimens.screenHPadding,
                                vertical = WiFindDimens.spotCardSpacing / 2,
                            ),
                        ) {
                            items(current.spots, key = { it.id }) { spot ->
                                SpotCard(
                                    icon = spotIcon(spot),
                                    title = spot.name,
                                    subtitle = spot.detailLine(),
                                    rating = null,
                                    showChevron = true,
                                    onClick = { vm.selectSpot(spot) },
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Spacer(Modifier.height(16.dp))
            SpotCard(
                icon = spotIcon(selected),
                title = selected.name,
                subtitle = selected.detailLine(),
                rating = null,
                showChevron = true,
                onClick = { vm.selectSpot(null) },
                modifier = Modifier.padding(horizontal = WiFindDimens.screenHPadding),
            )
            Spacer(Modifier.weight(1f))
        }
        PrimaryButton(
            text = stringResource(R.string.next),
            onClick = { if (selected != null) onNext() },
            enabled = selected != null,
            modifier = Modifier.padding(horizontal = WiFindDimens.buttonHInset - WiFindDimens.screenHPadding),
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun LoadingList(modifier: Modifier) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = WiFindDimens.screenHPadding),
        verticalArrangement = Arrangement.spacedBy(WiFindDimens.spotCardSpacing),
    ) {
        repeat(3) { SpotCardSkeleton() }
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
