package com.wifind.app.ui.screens.compare

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Day 5: which carrier performs best at this spot. */
@Composable
fun CompareScreen(spotId: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Best carrier at $spotId")
        // TODO (Day 5): avg download/latency per carrier via CarrierComparison.
        OutlinedButton(onClick = onBack) { Text("Back") }
    }
}
