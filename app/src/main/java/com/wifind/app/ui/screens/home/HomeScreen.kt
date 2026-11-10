package com.wifind.app.ui.screens.home

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wifind.app.R
import com.wifind.app.di.AppGraph
import com.wifind.app.ui.components.ErrorState
import com.wifind.app.ui.components.LocationDropdown
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.SpotCard
import com.wifind.app.ui.components.SpotCardSkeleton
import com.wifind.app.ui.components.spotIcon
import com.wifind.app.ui.components.suggestionText
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.ui.viewmodel.HomeUiState
import com.wifind.app.ui.viewmodel.HomeViewModel
import com.wifind.app.util.Ratings
import com.wifind.app.util.Suggestion

/**
 * Home tab (UI_SPEC §5.1): "YOUR CONNECTION" card, "Find a good spot"
 * location dropdown, and the top-rated spots with their suggestion lines.
 * Connection status stays neutral until step 6 wires ConnectivityManager —
 * never a fake status (§8).
 */
@Composable
fun HomeScreen(
    onOpenSpot: (String) -> Unit,
    onTestConnection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: HomeViewModel = viewModel(initializer = { HomeViewModel(AppGraph.spotRepository) })
    val state by vm.uiState.collectAsStateWithLifecycle()
    val success = state as? HomeUiState.Success

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WiFindDimens.screenHPadding),
    ) {
        Spacer(Modifier.height(12.dp))
        ConnectionCard(onTest = onTestConnection)

        Spacer(Modifier.height(24.dp))
        SectionHeading(R.string.home_find_spot)
        Spacer(Modifier.height(12.dp))
        LocationPicker(success = success, onSelect = vm::selectSpot)

        Spacer(Modifier.height(24.dp))
        SectionHeading(R.string.home_recommended)
        Spacer(Modifier.height(12.dp))
        when {
            state is HomeUiState.Loading -> RecommendedSkeleton()
            state is HomeUiState.Error -> ErrorState(onRetry = vm::retry)
            success != null -> RecommendedList(
                state = success,
                onOpenSpot = onOpenSpot,
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SectionHeading(@StringRes titleRes: Int) {
    Text(
        text = stringResource(titleRes),
        style = WiFindType.sectionHeading,
        color = WiFindPalette.ink,
    )
}

/** Connection card (§5.1) in its pre-wiring state; step 6 fills in the real status. */
@Composable
private fun ConnectionCard(onTest: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    Column(
        modifier
            .fillMaxWidth()
            .shadow(WiFindDimens.cardShadow, shape)
            .clip(shape)
            .background(WiFindPalette.connectionCard)
            .padding(WiFindDimens.connectionCardPadding),
    ) {
        Text(
            text = stringResource(R.string.home_your_connection),
            style = WiFindType.cardTitle,
            color = WiFindPalette.ink,
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = AppIcons.wifi(),
                contentDescription = null,
                modifier = Modifier.size(WiFindDimens.connectionIconSize),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                // TODO (step 6): real headline from ConnectivityManager ("Wi-Fi connected" / "Mobile data connected" / "Offline").
                Text(
                    text = stringResource(R.string.home_conn_status_pending),
                    style = WiFindType.sectionHeading,
                    color = WiFindPalette.ink,
                )
                Text(
                    text = stringResource(R.string.home_conn_detail_pending),
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink,
                )
            }
            // TODO (step 6): green check on the right once the real status is known — never show it for a status we have not read.
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = stringResource(R.string.test_my_connection),
            onClick = onTest,
        )
    }
}

/**
 * Location dropdown with a spot picker (§9.3 default: choosing a spot sets
 * the current spot used by "Test my connection", once step 6 uses it).
 */
@Composable
private fun LocationPicker(
    success: HomeUiState.Success?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val selectedId = success?.selectedSpotId
    val selected = success?.spots?.firstOrNull { it.id == selectedId }

    Box(modifier.fillMaxWidth()) {
        LocationDropdown(
            title = selected?.name ?: stringResource(R.string.location_select_title),
            subtitle = selected?.detailLine()?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.location_select_subtitle),
            onClick = { if (success != null) menuOpen = true },
        )
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            success?.spots?.forEach { spot ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = spot.name,
                            style = WiFindType.bodyText,
                            color = WiFindPalette.ink,
                        )
                    },
                    onClick = {
                        onSelect(spot.id)
                        menuOpen = false
                    },
                )
            }
        }
    }
}

@Composable
private fun RecommendedSkeleton() {
    Column(verticalArrangement = Arrangement.spacedBy(WiFindDimens.spotCardSpacing)) {
        repeat(3) { SpotCardSkeleton() }
    }
}

@Composable
private fun RecommendedList(
    state: HomeUiState.Success,
    onOpenSpot: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(WiFindDimens.spotCardSpacing)) {
        state.recommended.forEach { spot ->
            SpotCard(
                icon = spotIcon(spot),
                title = spot.name,
                subtitle = suggestionText(Suggestion.kindFor(spot)).ifEmpty { spot.detailLine() },
                rating = Ratings.overall(spot),
                onClick = { onOpenSpot(spot.id) },
                freshnessEpochMs = spot.lastTestedEpochMs,
            )
        }
    }
}
