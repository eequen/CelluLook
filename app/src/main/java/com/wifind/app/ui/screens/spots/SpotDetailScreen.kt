package com.wifind.app.ui.screens.spots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Spot detail: aggregates + recent reports + freshness (Spec §5). */
@Composable
fun SpotDetailScreen(
    spotId: String,
    onBack: () -> Unit,
    onAddReport: () -> Unit,
    onCompare: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Spot: $spotId")
        // TODO (Day 4): load Spot + last 50 reports, show FreshnessBadge,
        //  purpose averages, best carrier.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAddReport) { Text("Test here") }
            OutlinedButton(onClick = onCompare) { Text("Compare carriers") }
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
    }
}
