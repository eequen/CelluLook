package com.wifind.app.ui.screens.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wifind.app.ui.components.PurposeRatingRow

/**
 * Day 3: report form — auto-read Wi-Fi/cellular shown at top,
 * optional speed test, purpose ratings 1..5, offline queue on submit.
 */
@Composable
fun ReportScreen(spotId: String, onDone: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("New test at $spotId")
        // TODO (Day 2/3): WifiReader + CellularReader snapshot card,
        //  SpeedTestRunner button + result, manual fallback inputs.
        PurposeRatingRow(label = "Video class", rating = 0, onChange = {})
        PurposeRatingRow(label = "Uploading", rating = 0, onChange = {})
        PurposeRatingRow(label = "Downloading", rating = 0, onChange = {})
        PurposeRatingRow(label = "Reading", rating = 0, onChange = {})
        Button(onClick = onDone) { Text("Submit (stub)") }
    }
}
