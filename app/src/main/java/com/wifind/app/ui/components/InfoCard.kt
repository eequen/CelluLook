package com.wifind.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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

/**
 * InfoCard: icon + bold title + one line of text (UI_SPEC §4.8), used for
 * "Last Tested" and "Best-performing Carrier" on Compare.
 */
@Composable
fun InfoCard(
    icon: Painter,
    title: String,
    text: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(WiFindDimens.cardShadow, shape)
            .clip(shape)
            .background(WiFindPalette.card)
            .border(WiFindDimens.hairline, WiFindPalette.cardBorder, shape)
            .padding(WiFindDimens.cardPadding),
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
                text = text,
                style = WiFindType.bodyText,
                color = WiFindPalette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 360)
@Composable
private fun InfoCardPreview() {
    WiFindTheme {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(WiFindDimens.screenHPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            InfoCard(
                icon = AppIcons.clock(),
                title = stringResource(R.string.info_last_tested),
                // Placeholder data: previews only (UI_SPEC §8).
                text = "Today, 10:42 AM",
            )
            InfoCard(
                icon = AppIcons.lightbulb(),
                title = "Best-performing Carrier",
                text = "Globe performs best overall.",
            )
        }
    }
}
