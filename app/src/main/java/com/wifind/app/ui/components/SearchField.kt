package com.wifind.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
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
 * SearchField: rounded [WiFindPalette.card] field with a search icon and the
 * placeholder "Search campus locations" (UI_SPEC §4.6).
 */
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(WiFindDimens.cardRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(WiFindDimens.searchFieldHeight)
            .clip(shape)
            .background(WiFindPalette.card)
            .border(WiFindDimens.hairline, WiFindPalette.cardBorder, shape)
            .padding(horizontal = WiFindDimens.cardPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = AppIcons.search(),
            contentDescription = null,
            tint = WiFindPalette.cardBorder,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = WiFindType.bodyText.copy(color = WiFindPalette.ink),
            cursorBrush = SolidColor(WiFindPalette.navy),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_hint),
                            style = WiFindType.bodyText,
                            color = WiFindPalette.cardBorder,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 360)
@Composable
private fun SearchFieldPreview() {
    WiFindTheme {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(WiFindDimens.screenHPadding),
            verticalArrangement = Arrangement.spacedBy(WiFindDimens.chipSpacing),
        ) {
            SearchField(value = "", onValueChange = {})
            SearchField(value = "Library", onValueChange = {})
        }
    }
}
