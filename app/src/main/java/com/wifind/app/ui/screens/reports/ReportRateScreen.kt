package com.wifind.app.ui.screens.reports

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wifind.app.R
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.data.model.Transport
import com.wifind.app.device.CellularSnapshot
import com.wifind.app.device.DeviceDetails
import com.wifind.app.device.ManualNetworkInput
import com.wifind.app.di.AppGraph
import com.wifind.app.ui.components.ManualNetworkDialog
import com.wifind.app.ui.components.MetricRow
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.StarRatingRow
import com.wifind.app.ui.components.connectionDetailLine
import com.wifind.app.ui.components.manualCarrierPrefill
import com.wifind.app.ui.components.manualNetworkPrefill
import com.wifind.app.ui.components.rememberDeviceDetails
import com.wifind.app.ui.components.spotIcon
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.ui.viewmodel.ReportViewModel
import com.wifind.app.ui.viewmodel.ReportViewModel.ReportSubmissionState
import com.wifind.app.ui.viewmodel.SpeedUiState
import com.wifind.app.util.ConnectionFormat

/**
 * Reports step 3 (UI_SPEC §5.6): chosen-spot summary, the auto-read
 * connection snapshot with the optional speed test (step 6), one star row
 * per purpose with its helper line, and the optional 0/200 notes field, all
 * from the mockup's rate concept (page 7). Pushed inside the flow, so it
 * shows its own back header and no shell; back returns one step (§6).
 * Next submits the report and advances only after it is saved or queued.
 */
@Composable
fun ReportRateScreen(
    vm: ReportViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val form by vm.form.collectAsStateWithLifecycle()
    val speed by vm.speed.collectAsStateWithLifecycle()
    val manual by vm.manual.collectAsStateWithLifecycle()
    val submission by vm.submission.collectAsStateWithLifecycle()
    val transport by AppGraph.networkMonitor.transportFlow()
        .collectAsStateWithLifecycle(initialValue = Transport.UNKNOWN)
    val details = rememberDeviceDetails(AppGraph.wifiReader, AppGraph.cellularReader, transport)
    var showManual by rememberSaveable { mutableStateOf(false) }

    // §7 manual fallback: when the phone cannot report the carrier (some
    // dual-SIM/operator combinations), open the dialog once so the report is
    // not saved with an unknown carrier that Compare can never show.
    var manualPrompted by rememberSaveable { mutableStateOf(false) }
    val manualNeeded = transport == Transport.CELLULAR &&
        details?.cellular?.let(ConnectionFormat::needsManualCellularInput) == true &&
        ConnectionFormat.manualText(manual.carrier) == null
    LaunchedEffect(manualNeeded) {
        if (manualNeeded && !manualPrompted) {
            manualPrompted = true
            showManual = true
        }
    }

    LaunchedEffect(submission) {
        if (submission is ReportSubmissionState.Saved || submission is ReportSubmissionState.Queued) {
            onNext()
        }
    }

    if (showManual) {
        ManualNetworkDialog(
            carrier = manualCarrierPrefill(details, manual),
            networkType = manualNetworkPrefill(details, manual),
            onSave = { carrier, type ->
                vm.setManualNetwork(carrier, type)
                showManual = false
            },
            onDismiss = { showManual = false },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = WiFindDimens.screenHPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = WiFindPalette.ink,
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.rate_title),
                style = WiFindType.screenTitle,
                color = WiFindPalette.ink,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WiFindDimens.screenHPadding),
        ) {
            form.selectedSpot?.let { spot ->
                SpotSummaryCard(spot)
                Spacer(Modifier.height(20.dp))
            }
            ConnectionSnapshotCard(
                transport = transport,
                details = details,
                manual = manual,
                speed = speed,
                onRunTest = vm::runSpeedTest,
                onEditManual = { showManual = true },
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.rate_heading),
                style = WiFindType.sectionHeading,
                color = WiFindPalette.ink,
            )
            Spacer(Modifier.height(16.dp))
            for (purpose in Purpose.entries) {
                StarRatingRow(
                    icon = purposeIcon(purpose),
                    label = purposeLabel(purpose),
                    helper = stringResource(purposeHelperRes(purpose)),
                    rating = form.ratings[purpose] ?: 0,
                    onRate = { stars -> vm.setRating(purpose, stars) },
                )
                Spacer(Modifier.height(16.dp))
            }
            Text(
                text = stringResource(R.string.rate_details_label),
                style = WiFindType.bodyText,
                color = WiFindPalette.ink,
            )
            Spacer(Modifier.height(8.dp))
            DetailsField(value = form.details, onValueChange = vm::setDetails)
            Text(
                text = stringResource(R.string.rate_details_counter, form.details.length),
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ink.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                textAlign = TextAlign.End,
            )
            Spacer(Modifier.height(16.dp))
        }

        if (submission is ReportSubmissionState.Error) {
            Text(
                text = (submission as ReportSubmissionState.Error).message,
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ratingFair,
                modifier = Modifier.fillMaxWidth().padding(horizontal = WiFindDimens.screenHPadding, vertical = 8.dp),
            )
        }
        PrimaryButton(
            text = stringResource(
                if (submission == ReportSubmissionState.Submitting) R.string.report_submitting
                else R.string.next,
            ),
            onClick = { vm.submit(details, transport, speed) },
            enabled = submission != ReportSubmissionState.Submitting,
            modifier = Modifier.padding(horizontal = WiFindDimens.buttonHInset),
        )
        Spacer(Modifier.height(16.dp))
    }
}

/** Selected spot summary card (mockup page 7): icon, name, detail line. */
@Composable
private fun SpotSummaryCard(spot: Spot, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(WiFindDimens.cardShadow, shape)
            .clip(shape)
            .background(WiFindPalette.card)
            .border(WiFindDimens.hairline, WiFindPalette.cardBorder, shape)
            .padding(horizontal = WiFindDimens.cardPadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = spotIcon(spot),
            contentDescription = null,
            modifier = Modifier.size(WiFindDimens.spotIconSize),
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = spot.name,
                style = WiFindType.cardTitle,
                color = WiFindPalette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = spot.detailLine(),
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Auto-read connection snapshot + optional speed test (step 6; §5.11 flow:
 * "auto-read Wi-Fi and cellular details, optionally run the speed test").
 * Missing device values render as "-" or open the §7 manual-input dialog —
 * never a fake reading (§8).
 */
@Composable
private fun ConnectionSnapshotCard(
    transport: Transport,
    details: DeviceDetails?,
    manual: ManualNetworkInput,
    speed: SpeedUiState,
    onRunTest: () -> Unit,
    onEditManual: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    val cellular = details?.cellular
        ?: CellularSnapshot(Carrier.UNKNOWN, NetworkGen.UNKNOWN, null, null)
    val showManual = transport == Transport.CELLULAR &&
        ConnectionFormat.needsManualCellularInput(cellular)

    Column(
        modifier
            .fillMaxWidth()
            .shadow(WiFindDimens.cardShadow, shape)
            .clip(shape)
            .background(WiFindPalette.card)
            .border(WiFindDimens.hairline, WiFindPalette.cardBorder, shape)
            .padding(WiFindDimens.cardPadding),
    ) {
        Text(
            text = stringResource(R.string.rate_snapshot_heading),
            style = WiFindType.cardTitle,
            color = WiFindPalette.ink,
        )
        Spacer(Modifier.height(8.dp))
        val detail = connectionDetailLine(transport, details, manual)
        Text(
            text = when {
                detail.isNotEmpty() -> detail
                transport == Transport.OFFLINE -> stringResource(R.string.home_conn_status_offline)
                transport == Transport.UNKNOWN -> stringResource(R.string.home_conn_status_pending)
                else -> stringResource(R.string.home_conn_detail_unavailable)
            },
            style = WiFindType.cardSubtitle,
            color = WiFindPalette.ink,
        )
        Spacer(Modifier.height(12.dp))
        val dash = stringResource(R.string.compare_no_data)
        when (speed) {
            SpeedUiState.Idle -> PrimaryButton(
                text = stringResource(R.string.rate_run_test),
                onClick = onRunTest,
            )

            SpeedUiState.Running -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = WiFindPalette.navy,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.test_running),
                    style = WiFindType.bodyText,
                    color = WiFindPalette.ink,
                )
            }

            is SpeedUiState.Done -> {
                MetricRow(
                    label = stringResource(R.string.result_download),
                    value = ConnectionFormat.mbps(speed.result.downloadMbps)
                        ?.let { stringResource(R.string.value_mbps, it) } ?: dash,
                )
                MetricRow(
                    label = stringResource(R.string.result_latency),
                    value = speed.result.latencyMs
                        ?.let { stringResource(R.string.value_ms, it) } ?: dash,
                )
                Spacer(Modifier.height(8.dp))
                PrimaryButton(
                    text = stringResource(R.string.rate_run_test),
                    onClick = onRunTest,
                )
            }

            SpeedUiState.NoConnection -> {
                Text(
                    text = stringResource(R.string.test_no_connection),
                    style = WiFindType.bodyText,
                    color = WiFindPalette.ink,
                )
                Spacer(Modifier.height(8.dp))
                PrimaryButton(
                    text = stringResource(R.string.retry),
                    onClick = onRunTest,
                )
            }

            SpeedUiState.Error -> {
                Text(
                    text = stringResource(R.string.test_failed),
                    style = WiFindType.bodyText,
                    color = WiFindPalette.ink,
                )
                Spacer(Modifier.height(8.dp))
                PrimaryButton(
                    text = stringResource(R.string.retry),
                    onClick = onRunTest,
                )
            }
        }
        if (showManual) {
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = onEditManual) {
                Text(
                    text = stringResource(R.string.manual_network_title),
                    color = WiFindPalette.navy,
                )
            }
        }
    }
}

/** Multi-line notes field with placeholder and a 0/200 counter below it. */
@Composable
private fun DetailsField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = WiFindDimens.detailsFieldMinHeight)
            .shadow(WiFindDimens.cardShadow, shape)
            .clip(shape)
            .background(WiFindPalette.card)
            .border(WiFindDimens.hairline, WiFindPalette.cardBorder, shape)
            .padding(WiFindDimens.cardPadding),
        textStyle = WiFindType.bodyText.copy(color = WiFindPalette.ink),
        cursorBrush = SolidColor(WiFindPalette.navy),
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.TopStart) {
                if (value.isEmpty()) {
                    Text(
                        text = stringResource(R.string.rate_details_hint),
                        style = WiFindType.bodyText,
                        color = WiFindPalette.cardBorder,
                    )
                }
                innerTextField()
            }
        },
    )
}

@Composable
private fun purposeIcon(purpose: Purpose): Painter = when (purpose) {
    Purpose.STREAMING_MEDIA -> AppIcons.taskStreaming()
    Purpose.ONLINE_CLASSES -> AppIcons.taskOnlineClasses()
    Purpose.UPLOADING -> AppIcons.taskUpload()
    Purpose.DOWNLOADING -> AppIcons.taskDownload()
    Purpose.LIGHT_BROWSING -> AppIcons.taskLightBrowsing()
}

@Composable
private fun purposeLabel(purpose: Purpose): String = when (purpose) {
    Purpose.STREAMING_MEDIA -> stringResource(R.string.task_streaming)
    Purpose.ONLINE_CLASSES -> stringResource(R.string.task_online_classes)
    Purpose.UPLOADING -> stringResource(R.string.task_uploading)
    Purpose.DOWNLOADING -> stringResource(R.string.task_downloading)
    Purpose.LIGHT_BROWSING -> stringResource(R.string.task_light_browsing)
}

@StringRes
private fun purposeHelperRes(purpose: Purpose): Int = when (purpose) {
    Purpose.STREAMING_MEDIA -> R.string.rate_helper_streaming
    Purpose.ONLINE_CLASSES -> R.string.rate_helper_online_classes
    Purpose.UPLOADING -> R.string.rate_helper_uploading
    Purpose.DOWNLOADING -> R.string.rate_helper_downloading
    Purpose.LIGHT_BROWSING -> R.string.rate_helper_light_browsing
}
