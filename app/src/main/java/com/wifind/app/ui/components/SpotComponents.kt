package com.wifind.app.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.wifind.app.util.Freshness

/** Small age-of-result label (UI_SPEC §5). */
@Composable
fun FreshnessBadge(epochMs: Long) {
    Text(Freshness.label(epochMs))
}

@Composable
fun PurposeRatingRow(label: String, rating: Int, onChange: (Int) -> Unit) {
    Row {
        Text("$label: $rating / 5")
        // TODO: 5 tappable stars calling onChange
    }
}
