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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
 * RadioCard: card with a radio indicator, large icon, title and description
 * (UI_SPEC §4.9). The selected card is filled with [WiFindPalette.selectedFill];
 * [enabled] = false dims the card for options that are not available yet
 * (UI_SPEC §9.4, "Coming soon"). [trailingLabel] shows that status text on
 * the card's trailing edge.
 */
@Composable
fun RadioCard(
    title: String,
    description: String,
    icon: Painter,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingLabel: String? = null,
) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
            .shadow(WiFindDimens.cardShadow, shape)
            .clip(shape)
            .background(if (selected) WiFindPalette.selectedFill else WiFindPalette.card)
            .border(WiFindDimens.hairline, WiFindPalette.cardBorder, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(WiFindDimens.cardPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = null, // the whole card is the click target
            enabled = enabled,
            colors = RadioButtonDefaults.colors(
                selectedColor = WiFindPalette.navy,
                unselectedColor = WiFindPalette.ink,
            ),
        )
        Spacer(Modifier.width(8.dp))
        Image(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.size(WiFindDimens.radioIconSize),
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
                text = description,
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailingLabel != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = trailingLabel,
                style = WiFindType.chipLabel,
                color = WiFindPalette.ink.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 360)
@Composable
private fun RadioCardPreview() {
    WiFindTheme {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(WiFindDimens.screenHPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RadioCard(
                title = stringResource(R.string.report_connectivity_title),
                description = stringResource(R.string.report_connectivity_desc),
                icon = AppIcons.wifi(),
                selected = true,
                onClick = {},
            )
            RadioCard(
                title = stringResource(R.string.report_suggestion_title),
                description = stringResource(R.string.report_suggestion_desc),
                icon = AppIcons.pin(),
                selected = false,
                onClick = {},
                enabled = false,
                trailingLabel = stringResource(R.string.report_coming_soon),
            )
        }
    }
}
