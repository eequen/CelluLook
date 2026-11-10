package com.wifind.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindTheme
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.Freshness
import java.util.Locale

/** UI_SPEC §8: a rating of 4.0 and above is green, below 4.0 is orange. */
private const val RATING_GOOD_MIN = 4.0

/**
 * SpotCard: leading spot icon, bold title, subtitle, and on the right either
 * the rating ("4.5/5", colored by threshold) or a chevron (UI_SPEC §4.4).
 *
 * [freshnessEpochMs] adds the small age-of-result line required by the
 * proposal (UI_SPEC §8) under the subtitle; the mockup omits it. When there
 * is no result yet the line is dropped and the right slot shows
 * "No ratings yet" (UI_SPEC §7), never a fake number.
 */
@Composable
fun SpotCard(
    icon: Painter,
    title: String,
    subtitle: String,
    rating: Double?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showChevron: Boolean = false,
    freshnessEpochMs: Long? = null,
) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = WiFindDimens.spotCardHeight)
            .clip(shape)
            .background(WiFindPalette.card)
            .border(WiFindDimens.hairline, WiFindPalette.cardBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = WiFindDimens.cardPadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.size(WiFindDimens.spotIconSize),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = WiFindType.cardTitle,
                color = WiFindPalette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (freshnessEpochMs != null && freshnessEpochMs > 0) {
                Text(
                    text = stringResource(R.string.tested_ago, Freshness.label(freshnessEpochMs)),
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink.copy(alpha = 0.65f),
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        when {
            showChevron -> Image(
                painter = AppIcons.chevronRight(),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            rating != null -> Text(
                text = String.format(Locale.US, "%.1f/5", rating),
                style = WiFindType.rating,
                color = if (rating >= RATING_GOOD_MIN) {
                    WiFindPalette.ratingGood
                } else {
                    WiFindPalette.ratingFair
                },
                maxLines = 1,
            )
            else -> Text(
                text = stringResource(R.string.no_ratings),
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ink,
                maxLines = 1,
            )
        }
    }
}

// Placeholder data below: previews only (UI_SPEC §8).

private val twoHoursAgo = System.currentTimeMillis() - 2 * 60 * 60 * 1000

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 360)
@Composable
private fun SpotCardPreview() {
    WiFindTheme {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(WiFindDimens.screenHPadding),
            verticalArrangement = Arrangement.spacedBy(WiFindDimens.spotCardSpacing),
        ) {
            SpotCard(
                icon = AppIcons.spotLibrary(),
                title = "Library",
                subtitle = "AEB Floor 2",
                rating = 4.5,
                onClick = {},
                freshnessEpochMs = twoHoursAgo,
            )
            SpotCard(
                icon = AppIcons.spotLounge(),
                title = "Student Lounge",
                subtitle = "In front of CICS",
                rating = 3.8,
                onClick = {},
            )
            SpotCard(
                icon = AppIcons.spotLab(),
                title = "Computer Laboratory 2 (CICS)",
                subtitle = "CICS Floor 3",
                rating = null,
                onClick = {},
            )
            SpotCard(
                icon = AppIcons.spotBuilding(),
                title = "RGR Building",
                subtitle = "",
                rating = null,
                onClick = {},
                showChevron = true,
            )
        }
    }
}
