package com.wifind.app.ui.screens.spots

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
import com.wifind.app.ui.components.SearchField
import com.wifind.app.ui.components.SpotCard
import com.wifind.app.ui.components.SpotCardSkeleton
import com.wifind.app.ui.components.spotIcon
import com.wifind.app.ui.components.suggestionText
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.ui.viewmodel.SpotsUiState
import com.wifind.app.ui.viewmodel.SpotsViewModel
import com.wifind.app.util.Ratings
import com.wifind.app.util.Suggestion

/**
 * Spots tab (UI_SPEC §5.2): "Campus Spots" title, search, purpose chips,
 * and every spot as a card ranked by the chosen purpose. Loading skeleton and
 * error/empty states per §7; local fake data behind [com.wifind.app.data.repository.SpotRepository].
 */
@Composable
fun SpotsListScreen(
    onOpenSpot: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: SpotsViewModel = viewModel(initializer = { SpotsViewModel(AppGraph.spotRepository) })
    val state by vm.uiState.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val filter by vm.filter.collectAsStateWithLifecycle()

    Column(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = WiFindDimens.screenHPadding)) {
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
            Spacer(Modifier.height(12.dp))
            FilterChipRow(selected = filter, onSelect = vm::setFilter)
            Spacer(Modifier.height(16.dp))
        }

        when (val current = state) {
            is SpotsUiState.Loading -> LoadingList()
            is SpotsUiState.Error -> ErrorState(onRetry = vm::retry)
            is SpotsUiState.Success -> {
                if (current.spots.isEmpty()) {
                    EmptyList(queryProvided = current.query.isNotBlank())
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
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
                                subtitle = suggestionText(Suggestion.kindFor(spot))
                                    .ifEmpty { spot.detailLine() },
                                rating = Ratings.forPurpose(spot, current.filter),
                                onClick = { onOpenSpot(spot.id) },
                                freshnessEpochMs = spot.lastTestedEpochMs,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingList() {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = WiFindDimens.screenHPadding),
        verticalArrangement = Arrangement.spacedBy(WiFindDimens.spotCardSpacing),
    ) {
        repeat(3) { SpotCardSkeleton() }
    }
}

@Composable
private fun EmptyList(queryProvided: Boolean) {
    Text(
        text = stringResource(
            if (queryProvided) R.string.spots_no_match else R.string.spots_empty,
        ),
        style = WiFindType.bodyText,
        color = WiFindPalette.ink.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth().padding(WiFindDimens.screenHPadding),
    )
}
