package com.wifind.app.ui.screens.spots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wifind.app.data.model.Purpose
import com.wifind.app.ui.components.SpotCard

/**
 * Day 4: spots list — avg rating, best carrier, last-tested timestamp,
 * filterable by purpose (Spec §5 Spots List).
 */
@Composable
fun SpotsListScreen(
    onOpenSpot: (String) -> Unit,
    onAddReport: (String) -> Unit
) {
    var filter by remember { mutableStateOf<Purpose?>(null) }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("WiFind — find where you can actually connect")
        // Purpose filter chips
        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = filter == null,
                    onClick = { filter = null },
                    label = { Text("All") }
                )
            }
            items(Purpose.entries) { p ->
                FilterChip(
                    selected = filter == p,
                    onClick = { filter = if (filter == p) null else p },
                    label = { Text(p.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }
        // TODO (Day 4): replace with Firestore-backed list from SpotsViewModel,
        // sorted by most recent first, showing FreshnessBadge per spot.
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(emptyList<String>()) { _ -> }
        }
    }
}
