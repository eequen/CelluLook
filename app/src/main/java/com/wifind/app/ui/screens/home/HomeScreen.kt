package com.wifind.app.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wifind.app.data.repository.SpotStats
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.ui.components.BackTitleRow
import com.wifind.app.ui.components.NoticeCard
import com.wifind.app.ui.components.SpotCard
import com.wifind.app.ui.icons.AppIcons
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
    val loading by WiFindRepository.loading.collectAsState()
    val configured by WiFindRepository.isConfigured.collectAsState()
    val top = SpotStats.recommended(summaries).take(3)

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
            loading -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                CircularProgressIndicator(color = WiFindPalette.navy, modifier = Modifier.padding(24.dp))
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