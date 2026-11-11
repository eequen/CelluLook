package com.wifind.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindGradients
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindTheme
import com.wifind.app.ui.theme.WiFindType

/**
 * PrimaryButton: full width within its container, navy vertical gradient,
 * white bold label (UI_SPEC §4.3). [enabled] = false dims the button and
 * blocks clicks (used while the reports flow needs a selection).
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(WiFindDimens.buttonRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(WiFindDimens.buttonHeight)
            .shadow(WiFindDimens.cardShadow, shape)
            .clip(shape)
            .background(WiFindGradients.navyVertical)
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = WiFindType.buttonLabel,
            color = WiFindPalette.onNavy,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 360)
@Composable
private fun PrimaryButtonPreview() {
    WiFindTheme {
        PrimaryButton(
            text = stringResource(R.string.test_my_connection),
            onClick = {},
            modifier = Modifier.padding(horizontal = WiFindDimens.buttonHInset),
        )
    }
}
