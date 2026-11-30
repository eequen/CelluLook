package com.wifind.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wifind.app.R
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.ui.components.BackTitleRow
import com.wifind.app.ui.components.HistoryItem
import com.wifind.app.ui.components.wiCard
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.FirebaseAuthHelper
import kotlinx.coroutines.launch

@Composable
fun HistoryScreen(onBack: () -> Unit) {
    val uid = FirebaseAuthHelper.currentUid() ?: ""
    val spots by WiFindRepository.spots.collectAsState()
    var reports by remember { mutableStateOf<List<ConnectivityReport>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Show delete confirmation dialog
    var deleteReportId by remember { mutableStateOf<String?>(null) }
    var deleteLoading by remember { mutableStateOf(false) }

    // Show edit rating dialog
    var editReport by remember { mutableStateOf<ConnectivityReport?>(null) }
    var editPurpose by remember { mutableStateOf<Purpose?>(null) }
    var editStars by remember { mutableStateOf(0) }
    var editLoading by remember { mutableStateOf(false) }

    // Refresh reports when uid changes
    LaunchedEffect(uid) {
        if (uid.isNotBlank()) {
            reports = WiFindRepository.userReports(uid)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(WiFindPalette.surface)
            .verticalScroll(scrollState)
            .padding(horizontal = WiFindDimens.screenHPadding, vertical = 16.dp),
    ) {
        BackTitleRow(title = stringResource(R.string.history_title), onBack = onBack)

        if (reports.isEmpty()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .wiCard()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = WiFindPalette.ink.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(
                        stringResource(R.string.history_empty),
                        style = WiFindType.body1,
                        color = WiFindPalette.ink.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                reports.forEach { report ->
                    val spot = spots.firstOrNull { it.id == report.spotId }
                    HistoryItem(
                        report = report,
                        spotName = spot?.name ?: stringResource(R.string.history_unknown_spot),
                        onEdit = { purpose ->
                            editReport = report
                            editPurpose = purpose
                            editStars = report.rating(purpose)
                        },
                        onDelete = {
                            deleteReportId = report.id
                        },
                    )
                }
            }
        }
    }

    // Delete confirmation dialog
    if (deleteReportId != null) {
        AlertDialog(
            onDismissRequest = { deleteReportId = null },
            title = { Text(stringResource(R.string.history_confirm_delete), style = WiFindType.cardTitle, color = WiFindPalette.ink) },
            text = { },
            confirmButton = {
                Button(
                    onClick = {
                        deleteLoading = true
                        scope.launch {
                            WiFindRepository.deleteReport(deleteReportId!!)
                            reports = reports.filter { it.id != deleteReportId }
                            deleteReportId = null
                            deleteLoading = false
                        }
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = WiFindPalette.errorRed),
                ) {
                    if (deleteLoading) CircularProgressIndicator(color = WiFindPalette.onNavy, modifier = Modifier.size(20.dp))
                    else Text(stringResource(R.string.history_delete), style = WiFindType.buttonLabel, color = WiFindPalette.onNavy)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteReportId = null }) {
                    Text(stringResource(R.string.history_cancel), style = WiFindType.buttonLabel, color = WiFindPalette.navy)
                }
            },
        )
    }

    // Edit rating dialog
    if (editReport != null && editPurpose != null) {
        AlertDialog(
            onDismissRequest = {
                editReport = null
                editPurpose = null
                editStars = 0
            },
            title = {
                Text(
                    stringResource(R.string.history_edit_rating_title),
                    style = WiFindType.cardTitle,
                    color = WiFindPalette.ink
                )
            },
            text = {
                Column(Modifier.padding(vertical = 16.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (i in 1..5) {
                            val filled = i <= editStars
                            IconButton(onClick = { editStars = i }) {
                                Icon(
                                    if (filled) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = if (filled) "Star $i filled" else "Star $i empty",
                                    tint = if (filled) WiFindPalette.navy else WiFindPalette.ink.copy(alpha = 0.4f),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Tap stars to rate ${editPurpose?.label} (${editStars}/5)",
                        style = WiFindType.body1,
                        color = WiFindPalette.ink.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        editLoading = true
                        scope.launch {
                            WiFindRepository.updateReportRating(editReport!!.id, editPurpose!!, editStars)
                            // Refresh reports
                            reports = WiFindRepository.userReports(uid)
                            editReport = null
                            editPurpose = null
                            editStars = 0
                            editLoading = false
                        }
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = WiFindPalette.navy),
                ) {
                    if (editLoading) CircularProgressIndicator(color = WiFindPalette.onNavy, modifier = Modifier.size(20.dp))
                    else Text(stringResource(R.string.history_save), style = WiFindType.buttonLabel, color = WiFindPalette.onNavy)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    editReport = null
                    editPurpose = null
                    editStars = 0
                }) {
                    Text(stringResource(R.string.history_cancel), style = WiFindType.buttonLabel, color = WiFindPalette.navy)
                }
            },
        )
    }
}