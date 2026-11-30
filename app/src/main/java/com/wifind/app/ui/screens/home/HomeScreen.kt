package com.wifind.app.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wifind.app.R
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.repository.SpotStats
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.ui.components.BackTitleRow
import com.wifind.app.ui.components.NoticeCard
import com.wifind.app.ui.components.SpotCard
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.state.SharedState
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

@Composable
fun HomeScreen(
    onViewAll: () -> Unit,
    onSpotClick: (String) -> Unit,
    onGoToSpots: () -> Unit,
) {
    val summaries by WiFindRepository.summaries.collectAsState()
    val reports by WiFindRepository.reports.collectAsState()
    val loading by WiFindRepository.loading.collectAsState()
    val error by WiFindRepository.error.collectAsState()
    val configured by WiFindRepository.isConfigured.collectAsState()
    var carrierFilter by remember { mutableStateOf<Carrier?>(null) }
    
    // Filter recommended by carrier
    val top = SpotStats.recommendedByCarrier(summaries, carrierFilter, reports).take(3)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WiFindDimens.screenHPadding, vertical = 20.dp),
    ) {
        val bannerShape = RoundedCornerShape(WiFindDimens.cardRadius)
        Image(
            painter = AppIcons.homeBanner(),
            contentDescription = "BatStateU Alangilan. Stay connected anywhere on campus.",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.635f)
                .shadow(3.dp, bannerShape, clip = false)
                .clip(bannerShape),
        )

        Spacer(Modifier.height(28.dp))

        // Carrier filter chips
        CarrierFilterChips(
            selected = carrierFilter,
            onSelect = { carrierFilter = it },
        )
        Spacer(Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Recommended Spots",
                style = WiFindType.sectionHeading,
                color = WiFindPalette.ink,
                modifier = Modifier.weight(1f),
            )
            if (summaries.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(onClick = onViewAll).padding(4.dp),
                ) {
                    Text(
                        "View All",
                        style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                        color = WiFindPalette.ink,
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = WiFindPalette.ink,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        when {
            !configured -> NoticeCard(
                "Firebase isn't set up yet",
                "Add app/google-services.json to the project and rebuild to see shared ratings.",
            )
            error != null -> NoticeCard(
                stringResource(R.string.home_load_error_title),
                stringResource(R.string.home_load_error_body, error ?: ""),
                modifier = Modifier.clickable { WiFindRepository.refresh() },
            )
            loading -> Column(
                Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(color = WiFindPalette.navy)
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(R.string.home_loading),
                    style = WiFindType.caption,
                    color = WiFindPalette.ink.copy(alpha = 0.6f),
                )
            }
            top.isEmpty() -> NoticeCard(
                "No rated spots yet",
                "Go to Spots, test your connection, and add the first location.",
                modifier = Modifier.clickable(onClick = onGoToSpots),
            )
            else -> Column(verticalArrangement = Arrangement.spacedBy(WiFindDimens.spotCardSpacing)) {
                top.forEach { s -> SpotCard(s, onClick = { onSpotClick(s.spot.id) }) }
            }
        }
    }
}

@Composable
private fun CarrierFilterChips(
    selected: Carrier?,
    onSelect: (Carrier?) -> Unit,
) {
    val chips: List<Pair<Carrier?, String>> = listOf(
        null to stringResource(R.string.home_carrier_all),
        Carrier.GLOBE to stringResource(R.string.home_carrier_globe),
        Carrier.SMART to stringResource(R.string.home_carrier_smart),
        Carrier.DITO to stringResource(R.string.home_carrier_dito),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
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
fun AllSpotsScreen(onBack: () -> Unit, onSpotClick: (String) -> Unit) {
    val summaries by WiFindRepository.summaries.collectAsState()
    val rated = SpotStats.recommended(summaries)
    val unrated = summaries.filter { it.overall == null }.sortedBy { it.spot.name }

    Column(Modifier.fillMaxSize()) {
        BackTitleRow(title = "Recommended Spots", onBack = onBack)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(WiFindDimens.spotCardSpacing),
            contentPadding = PaddingValues(
                start = WiFindDimens.screenHPadding,
                end = WiFindDimens.screenHPadding,
                bottom = 20.dp,
            ),
        ) {
            items(rated + unrated, key = { it.spot.id }) { s ->
                SpotCard(s, onClick = { onSpotClick(s.spot.id) })
            }
        }
    }
}