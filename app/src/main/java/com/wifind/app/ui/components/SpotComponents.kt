package com.wifind.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.util.Freshness

/** Small age-of-result label (UI_SPEC §5). */
@Composable
fun FreshnessBadge(epochMs: Long) {
    Text(Freshness.label(epochMs))
}

/**
 * Static loading placeholder with a spot card's shape (UI_SPEC §7:
 * grey-blue rounded placeholder cards while spots load).
 */
@Composable
fun SpotCardSkeleton(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    Box(
        modifier
            .fillMaxWidth()
            .height(WiFindDimens.spotCardHeight)
            .clip(shape)
            .background(WiFindPalette.navSelected),
    )
}

@Composable
fun PurposeRatingRow(label: String, rating: Int, onChange: (Int) -> Unit) {
    Row {
        Text("$label: $rating / 5")
        // TODO: 5 tappable stars calling onChange
    }
}
