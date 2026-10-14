package com.wifind.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wifind.app.data.model.Spot
import com.wifind.app.util.Freshness

/** Row card: name, avg, best carrier, freshness (Spec §5). */
@Composable
fun SpotCard(spot: Spot, avgForFilter: Double, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(spot.name)
            Text("★ ${"%.1f".format(avgForFilter)} · ${spot.bestCarrier} · ${spot.reportCount} tests")
            FreshnessBadge(epochMs = spot.lastTestedEpochMs)
        }
    }
}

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
