package com.wifind.app.ui.components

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wifind.app.R
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

@Composable
fun StarRatingGuide(
    compact: Boolean = false,
    onDismiss: (() -> Unit)? = null,
) {
    if (compact) {
        // Compact inline version
        Row(
            Modifier
                .fillMaxWidth()
                .background(WiFindPalette.navy.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = WiFindPalette.navy, modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f)) {
                Text("1★ Barely works · 2★ Poor · 3★ Okay · 4★ Good · 5★ Excellent", style = WiFindType.caption, color = WiFindPalette.ink)
                Text("Tap a star to rate each task you tried", style = WiFindType.caption, color = WiFindPalette.ink.copy(alpha = 0.7f))
            }
        }
    } else {
        // Full bottom sheet / dialog version
        if (onDismiss != null) {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.star_guide_title), style = WiFindType.cardTitle, color = WiFindPalette.ink) },
                text = {
                    Column(
                        Modifier.padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Star definitions
                        Column(
                            Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StarGuideRow(1, stringResource(R.string.star_guide_1))
                            StarGuideRow(2, stringResource(R.string.star_guide_2))
                            StarGuideRow(3, stringResource(R.string.star_guide_3))
                            StarGuideRow(4, stringResource(R.string.star_guide_4))
                            StarGuideRow(5, stringResource(R.string.star_guide_5))
                        }

                        androidx.compose.material3.HorizontalDivider(thickness = 1.dp, color = WiFindPalette.cardBorder)

                        // Task definitions
                        Column(
                            Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TaskGuideRow(stringResource(R.string.star_guide_streaming))
                            TaskGuideRow(stringResource(R.string.star_guide_online_class))
                            TaskGuideRow(stringResource(R.string.star_guide_uploading))
                            TaskGuideRow(stringResource(R.string.star_guide_downloading))
                            TaskGuideRow(stringResource(R.string.star_guide_browsing))
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onDismiss,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = WiFindPalette.navy),
                    ) {
                        Text("Got it", style = WiFindType.buttonLabel, color = WiFindPalette.onNavy)
                    }
                },
            )
        }
    }
}

@Composable
private fun StarGuideRow(stars: Int, description: String) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.size(20.dp, 20.dp)) {
            (1..5).forEach { n ->
                Icon(
                    imageVector = if (n <= stars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = "",
                    tint = if (n <= stars) WiFindPalette.navy else WiFindPalette.cardBorder,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Text(description, style = WiFindType.body2, color = WiFindPalette.ink, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun TaskGuideRow(description: String) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.size(20.dp))
        Text(description, style = WiFindType.body2, color = WiFindPalette.ink.copy(alpha = 0.8f))
    }
}