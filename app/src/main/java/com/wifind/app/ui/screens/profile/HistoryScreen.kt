package com.wifind.app.ui.screens.profile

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Transport
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.ui.components.BackTitleRow
import com.wifind.app.ui.components.StarHint
import com.wifind.app.ui.components.ratingColor
import com.wifind.app.ui.components.wiCard
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.FirebaseAuthHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(onBack: () -> Unit) {
    val uid = FirebaseAuthHelper.currentUid() ?: ""
    val spots by WiFindRepository.spots.collectAsState()
    val allReports by WiFindRepository.reports.collectAsState()
    // Live: updates by itself when a rating is added, edited or deleted.
    val reports = remember(allReports, uid) {
        allReports.filter { it.uid == uid }.sortedByDescending { it.createdEpochMs }
    }
    val scope = rememberCoroutineScope()

    var deleteTarget by remember { mutableStateOf<ConnectivityReport?>(null) }
    var deleting by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<ConnectivityReport?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val failedText = stringResource(R.string.history_failed)

    Column(
        Modifier
            .fillMaxSize()
            .background(WiFindPalette.surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WiFindDimens.screenHPadding, vertical = 16.dp),
    ) {
        BackTitleRow(title = stringResource(R.string.history_title), onBack = onBack, horizontalPadding = 0.dp)

        if (message != null) {
            Text(
                message!!,
                style = WiFindType.caption,
                color = WiFindPalette.errorRed,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }

        if (reports.isEmpty()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .wiCard()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    Icons.Filled.History,
                    contentDescription = null,
                    tint = WiFindPalette.ink.copy(alpha = 0.3f),
                    modifier = Modifier.size(48.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.history_empty),
                    style = WiFindType.body1,
                    color = WiFindPalette.ink.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                reports.forEach { report ->
                    RatingHistoryCard(
                        report = report,
                        spotName = spots.firstOrNull { it.id == report.spotId }?.name
                            ?: stringResource(R.string.history_unknown_spot),
                        onEdit = { message = null; editTarget = report },
                        onDelete = { message = null; deleteTarget = report },
                    )
                }
            }
        }
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { if (!deleting) deleteTarget = null },
            title = { Text(stringResource(R.string.history_confirm_delete), style = WiFindType.cardTitle, color = WiFindPalette.ink) },
            text = { Text(stringResource(R.string.history_confirm_delete_body), style = WiFindType.body1, color = WiFindPalette.ink) },
            confirmButton = {
                Button(
                    enabled = !deleting,
                    onClick = {
                        deleting = true
                        scope.launch {
                            val ok = WiFindRepository.deleteReport(target.id)
                            if (!ok) message = failedText
                            deleting = false
                            deleteTarget = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WiFindPalette.errorRed),
                ) {
                    if (deleting) CircularProgressIndicator(color = WiFindPalette.onNavy, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Text(stringResource(R.string.history_delete), style = WiFindType.buttonLabel, color = WiFindPalette.onNavy)
                }
            },
            dismissButton = {
                TextButton(enabled = !deleting, onClick = { deleteTarget = null }) {
                    Text(stringResource(R.string.history_cancel), style = WiFindType.buttonLabel, color = WiFindPalette.navy)
                }
            },
        )
    }

    editTarget?.let { target ->
        EditRatingsDialog(
            report = target,
            onDismiss = { editTarget = null },
            onSave = { ratings, onDone ->
                scope.launch {
                    val ok = WiFindRepository.updateReportRatings(target.id, ratings)
                    if (!ok) message = failedText
                    onDone()
                    editTarget = null
                }
            },
        )
    }
}

private val dateFormat = SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault())

@Composable
private fun RatingHistoryCard(
    report: ConnectivityReport,
    spotName: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val isWifi = report.transport == Transport.WIFI || report.carrier == Carrier.WIFI
    val network = buildString {
        append(if (isWifi) Carrier.WIFI.label else report.carrier.label)
        if (!isWifi && report.networkGen.label.isNotBlank()) append(" · ").append(report.networkGen.label)
    }
    val speed = report.downloadMbps?.let { String.format(Locale.US, "%.1f Mbps", it) }

    Column(
        Modifier
            .fillMaxWidth()
            .wiCard()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(spotName, style = WiFindType.cardTitle, color = WiFindPalette.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            listOfNotNull(dateFormat.format(Date(report.createdEpochMs)), network, speed).joinToString("  ·  "),
            style = WiFindType.caption,
            color = WiFindPalette.ink.copy(alpha = 0.6f),
        )
        if (report.updatedEpochMs > 0) {
            Text(
                stringResource(R.string.history_edited, dateFormat.format(Date(report.updatedEpochMs))),
                style = WiFindType.caption,
                color = WiFindPalette.ink.copy(alpha = 0.5f),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Purpose.entries.forEach { purpose ->
                val stars = report.rating(purpose)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(purpose.label, style = WiFindType.body2, color = WiFindPalette.ink, modifier = Modifier.weight(1f))
                    if (stars == 0) {
                        Text(stringResource(R.string.history_not_rated), style = WiFindType.caption, color = WiFindPalette.ink.copy(alpha = 0.5f))
                    } else {
                        StarsRow(stars = stars, size = 16)
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onEdit) {
                Text(stringResource(R.string.history_edit), style = WiFindType.buttonLabel, color = WiFindPalette.navy)
            }
            TextButton(onClick = onDelete) {
                Text(stringResource(R.string.history_delete), style = WiFindType.buttonLabel, color = WiFindPalette.errorRed)
            }
        }
    }
}

@Composable
private fun StarsRow(stars: Int, size: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 1..5) {
            val filled = i <= stars
            Icon(
                if (filled) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = null,
                tint = if (filled) ratingColor(stars.toDouble()) else WiFindPalette.ink.copy(alpha = 0.3f),
                modifier = Modifier.size(size.dp),
            )
        }
    }
}

/** Edit only the five star ratings, with the same star guide as the Rate screen. */
@Composable
private fun EditRatingsDialog(
    report: ConnectivityReport,
    onDismiss: () -> Unit,
    onSave: (Map<Purpose, Int>, onDone: () -> Unit) -> Unit,
) {
    val ratings = remember { mutableStateOf(Purpose.entries.associateWith { report.rating(it) }) }
    var saving by remember { mutableStateOf(false) }
    val changed = Purpose.entries.filter { ratings.value[it] != report.rating(it) }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(stringResource(R.string.history_edit_rating_title), style = WiFindType.cardTitle, color = WiFindPalette.ink) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Purpose.entries.forEach { purpose ->
                    val stars = ratings.value[purpose] ?: 0
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(purpose.label, style = WiFindType.body1.copy(fontWeight = FontWeight.Medium), color = WiFindPalette.ink)
                        Row {
                            for (i in 1..5) {
                                IconButton(
                                    onClick = { ratings.value = ratings.value + (purpose to i) },
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Icon(
                                        if (i <= stars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                        contentDescription = "$i",
                                        tint = if (i <= stars) ratingColor(stars.toDouble()) else WiFindPalette.ink.copy(alpha = 0.4f),
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                            }
                        }
                        StarHint(purpose = purpose, stars = stars, error = false)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !saving && changed.isNotEmpty(),
                onClick = {
                    saving = true
                    onSave(changed.associateWith { ratings.value[it] ?: 0 }) { saving = false }
                },
                colors = ButtonDefaults.buttonColors(containerColor = WiFindPalette.navy),
            ) {
                if (saving) CircularProgressIndicator(color = WiFindPalette.onNavy, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(stringResource(R.string.history_save), style = WiFindType.buttonLabel, color = WiFindPalette.onNavy)
            }
        },
        dismissButton = {
            TextButton(enabled = !saving, onClick = onDismiss) {
                Text(stringResource(R.string.history_cancel), style = WiFindType.buttonLabel, color = WiFindPalette.navy)
            }
        },
    )
}
