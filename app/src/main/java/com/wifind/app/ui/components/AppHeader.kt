package com.wifind.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
 * AppHeader: logo tile + name + tagline on the left, settings gear on the
 * right, thin divider below (UI_SPEC §4.1).
 */
@Composable
fun AppHeader(onSettingsClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().statusBarsPadding()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WiFindDimens.screenHPadding, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = AppIcons.logo(),
                contentDescription = null,
                modifier = Modifier.size(WiFindDimens.headerLogoSize),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = WiFindType.screenTitle,
                    color = WiFindPalette.ink,
                )
                Text(
                    text = stringResource(R.string.tagline),
                    style = WiFindType.cardSubtitle,
                    color = WiFindPalette.ink,
                )
            }
            IconButton(onClick = onSettingsClick) {
                Icon(
                    painter = AppIcons.settings(),
                    contentDescription = stringResource(R.string.settings_title),
                    tint = WiFindPalette.ink,
                )
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = WiFindDimens.screenHPadding),
            thickness = WiFindDimens.hairline,
            color = WiFindPalette.cardBorder,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun AppHeaderPreview() {
    WiFindTheme {
        AppHeader(onSettingsClick = {})
    }
}
