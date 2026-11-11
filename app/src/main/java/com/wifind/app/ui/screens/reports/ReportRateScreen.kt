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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.StarRatingRow
import com.wifind.app.ui.components.spotIcon
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.ui.viewmodel.ReportViewModel

/**
 * Reports step 3 (UI_SPEC §5.6): chosen-spot summary, one star row per
 * purpose with its helper line, and the optional 0/200 notes field, all from
 * the mockup's rate concept (page 7). Pushed inside the flow, so it shows its
 * own back header and no shell; back returns one step (§6). Step 6 adds the
 * auto-read Wi-Fi/cellular snapshot and the speed test above the rating rows;
 * step 7 wires Next to `submit()`.
 */
@Composable
fun ReportRateScreen(
    vm: ReportViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val form by vm.form.collectAsStateWithLifecycle()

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

        PrimaryButton(
            text = stringResource(R.string.next),
            onClick = onNext,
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
    Purpose.VIDEO_CLASS -> AppIcons.taskVideo()
    Purpose.UPLOADING -> AppIcons.taskUpload()
    Purpose.DOWNLOADING -> AppIcons.taskDownload()
    Purpose.READING -> AppIcons.taskReading()
}

@Composable
private fun purposeLabel(purpose: Purpose): String = when (purpose) {
    Purpose.VIDEO_CLASS -> stringResource(R.string.rate_label_video)
    Purpose.UPLOADING -> stringResource(R.string.rate_label_upload)
    Purpose.DOWNLOADING -> stringResource(R.string.rate_label_download)
    Purpose.READING -> stringResource(R.string.rate_label_reading)
}

@StringRes
private fun purposeHelperRes(purpose: Purpose): Int = when (purpose) {
    Purpose.VIDEO_CLASS -> R.string.rate_helper_video
    Purpose.UPLOADING -> R.string.rate_helper_upload
    Purpose.DOWNLOADING -> R.string.rate_helper_download
    Purpose.READING -> R.string.rate_helper_reading
}
