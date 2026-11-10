package com.wifind.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.wifind.app.R
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

/**
 * Shared error state: short inline message with a retry action (UI_SPEC §7).
 * [messageRes] lets each screen use its own copy (default: spots).
 */
@Composable
fun ErrorState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes messageRes: Int = R.string.error_load,
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(WiFindDimens.screenHPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(messageRes),
            style = WiFindType.bodyText,
            color = WiFindPalette.ink,
        )
        TextButton(onClick = onRetry) {
            Text(
                text = stringResource(R.string.retry),
                style = WiFindType.chipLabel,
                color = WiFindPalette.navy,
            )
        }
    }
}
