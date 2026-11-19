package com.wifind.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindPalette

/**
 * Circular back button: navy circle, white left arrow (AGENTS_REDESIGN §4.5).
 * 44 dp box so the tap target meets the mockup's accessibility floor.
 */
@Composable
fun CircularBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backLabel = stringResource(R.string.back)
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(WiFindPalette.navy)
            .semantics { contentDescription = backLabel }
            .testTag("backButton")
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = AppIcons.back(),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
    }
}
