package com.wifind.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import com.wifind.app.R
import com.wifind.app.data.local.SeedSpots
import com.wifind.app.data.model.Spot
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.util.SuggestionKind

/**
 * Icon shown on a spot card; unknown ids (spots added later via Firestore)
 * fall back to the building icon. Keyed by [SeedSpots] ids.
 */
@Composable
fun spotIcon(spot: Spot): Painter = when (spot.id) {
    SeedSpots.LIBRARY -> AppIcons.spotLibrary()
    SeedSpots.CICS_LAB_2 -> AppIcons.spotLab()
    SeedSpots.STUDENT_LOUNGE -> AppIcons.spotLounge()
    else -> AppIcons.spotBuilding()
}

/** Suggestion line wording from strings.xml (UI_SPEC §8); empty when the spot has no data. */
@Composable
fun suggestionText(kind: SuggestionKind): String = when (kind) {
    SuggestionKind.STREAMING -> stringResource(R.string.suggestion_streaming)
    SuggestionKind.MEETINGS -> stringResource(R.string.suggestion_meetings)
    SuggestionKind.UPLOADS -> stringResource(R.string.suggestion_uploads)
    SuggestionKind.BROWSING -> stringResource(R.string.suggestion_browsing)
    SuggestionKind.STUDYING -> stringResource(R.string.suggestion_studying)
    SuggestionKind.BASIC -> stringResource(R.string.suggestion_basic)
    SuggestionKind.NONE -> ""
}
