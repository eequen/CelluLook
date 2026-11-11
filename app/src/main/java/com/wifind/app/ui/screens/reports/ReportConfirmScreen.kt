package com.wifind.app.ui.screens.reports

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

/**
 * Reports step 4 (UI_SPEC §9.5, not designed — built minimally): green check,
 * a short success message, and a button back to Home that clears the flow.
 * Full-screen (no shell); the "queued" offline wording arrives with step 7,
 * which also wires the actual submission — this screen is reached from the
 * rate step's Next regardless (§10 build order lists confirm in step 5).
 */
@Composable
fun ReportConfirmScreen(
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))
        Image(
            painter = AppIcons.checkCircle(),
            contentDescription = null,
            colorFilter = ColorFilter.tint(WiFindPalette.ratingGood),
            modifier = Modifier.size(WiFindDimens.confirmIconSize),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.confirm_title),
            style = WiFindType.screenTitle,
            color = WiFindPalette.ink,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.confirm_body),
            style = WiFindType.bodyText,
            color = WiFindPalette.ink.copy(alpha = 0.65f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = WiFindDimens.screenHPadding),
        )
        Spacer(Modifier.weight(1f))
        PrimaryButton(
            text = stringResource(R.string.confirm_home),
            onClick = onHome,
            modifier = Modifier.padding(horizontal = WiFindDimens.buttonHInset),
        )
        Spacer(Modifier.height(16.dp))
    }
}
