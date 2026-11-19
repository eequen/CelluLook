package com.wifind.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.wifind.app.R
import com.wifind.app.data.model.Purpose
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindTheme
import com.wifind.app.ui.theme.WiFindType

/**
 * FilterChipRow: "All" plus the five tasks (AGENTS_REDESIGN §4.8) —
 * single-select with "All" ([null]) selected by default (UI_SPEC §4.5).
 * Selected chip is filled with [WiFindPalette.selectedFill] and white text,
 * the others are outlined. Tapping the active chip returns to All.
 */
@Composable
fun FilterChipRow(
    selected: Purpose?,
    onSelect: (Purpose?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WiFindDimens.chipSpacing),
    ) {
        item(key = "all") {
            Chip(
                label = stringResource(R.string.filter_all),
                selected = selected == null,
                onClick = { onSelect(null) },
            )
        }
        items(Purpose.entries, key = { it.name }) { purpose ->
            Chip(
                label = purposeLabel(purpose),
                selected = selected == purpose,
                onClick = { onSelect(if (selected == purpose) null else purpose) },
            )
        }
    }
}

/** Localized label of a task row/chip (shared with the map's filter pill). */
@Composable
fun purposeLabel(purpose: Purpose): String = when (purpose) {
    Purpose.STREAMING_MEDIA -> stringResource(R.string.task_streaming)
    Purpose.ONLINE_CLASSES -> stringResource(R.string.task_online_classes)
    Purpose.UPLOADING -> stringResource(R.string.task_uploading)
    Purpose.DOWNLOADING -> stringResource(R.string.task_downloading)
    Purpose.LIGHT_BROWSING -> stringResource(R.string.task_light_browsing)
}

/** Fully rounded chip: filled when selected, outlined otherwise. */
@Composable
private fun Chip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(percent = 50)
    val base = modifier
        .clip(shape)
        .background(if (selected) WiFindPalette.selectedFill else WiFindPalette.surface)
    val decorated = if (selected) {
        base
    } else {
        base.border(WiFindDimens.hairline, WiFindPalette.cardBorder, shape)
    }
    Box(
        modifier = decorated
            .clickable(onClick = onClick)
            .padding(horizontal = WiFindDimens.chipHPadding, vertical = WiFindDimens.chipVPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = WiFindType.chipLabel,
            color = if (selected) WiFindPalette.onNavy else WiFindPalette.ink,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 360)
@Composable
private fun FilterChipRowPreview() {
    WiFindTheme {
        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(WiFindDimens.chipSpacing),
        ) {
            FilterChipRow(selected = null, onSelect = {})
            FilterChipRow(selected = Purpose.STREAMING_MEDIA, onSelect = {})
            FilterChipRow(selected = Purpose.LIGHT_BROWSING, onSelect = {})
        }
    }
}
