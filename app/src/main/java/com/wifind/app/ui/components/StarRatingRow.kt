package com.wifind.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindTheme
import com.wifind.app.ui.theme.WiFindType

/**
 * StarRatingRow: leading icon, task label, five tappable stars with an
 * "n / 5" readout, and the helper line underneath (UI_SPEC §5.6, mockup
 * page 7). A rating of 0 means "not rated yet" — all stars stay hollow and
 * the readout shows "0/5"; nothing is ever prefilled with a fake score.
 */
@Composable
fun StarRatingRow(
    icon: Painter,
    label: String,
    helper: String,
    rating: Int,
    onRate: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Image(
            painter = icon,
            contentDescription = null,
            colorFilter = ColorFilter.tint(WiFindPalette.navy),
            modifier = Modifier.size(WiFindDimens.rateIconSize),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                style = WiFindType.cardTitle,
                color = WiFindPalette.ink,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                for (star in 1..5) {
                    Box(
                        modifier = Modifier
                            .size(WiFindDimens.starHitSize)
                            .clickable { onRate(star) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = AppIcons.star(),
                            contentDescription = stringResource(R.string.rate_star_desc, star),
                            colorFilter = ColorFilter.tint(
                                if (star <= rating) WiFindPalette.navy else WiFindPalette.navSelected,
                            ),
                            modifier = Modifier.size(WiFindDimens.starIconSize),
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.rate_rating_value, rating),
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink.copy(alpha = 0.65f),
                )
            }
            Text(
                text = helper,
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ink.copy(alpha = 0.65f),
            )
        }
    }
}

// Placeholder data below: previews only (UI_SPEC §8).

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 360)
@Composable
private fun StarRatingRowPreview() {
    WiFindTheme {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(WiFindDimens.screenHPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StarRatingRow(
                icon = AppIcons.taskStreaming(),
                label = "Streaming Media",
                helper = "Watching videos or listening to music online.",
                rating = 4,
                onRate = {},
            )
            StarRatingRow(
                icon = AppIcons.taskDownload(),
                label = "Downloading",
                helper = "Downloading files, documents, or learning materials.",
                rating = 5,
                onRate = {},
            )
            StarRatingRow(
                icon = AppIcons.taskLightBrowsing(),
                label = "Light Browsing",
                helper = "Reading websites and viewing text-based content.",
                rating = 0,
                onRate = {},
            )
        }
    }
}
