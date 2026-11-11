package com.wifind.app.ui.screens.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.RadioCard
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

/**
 * Reports step 1 (UI_SPEC §5.4): report type choice with Connectivity
 * Report selected by default. General Suggestion stays disabled with a
 * "Coming soon" label (§9.4) until the team confirms it, so the choice
 * cannot change yet. Shell (AppHeader + bottom nav) comes from NavGraph.
 */
@Composable
fun ReportsTypeScreen(
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().padding(horizontal = WiFindDimens.screenHPadding)) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.reports_title),
            style = WiFindType.screenTitle,
            color = WiFindPalette.ink,
        )
        Text(
            text = stringResource(R.string.reports_subtitle),
            style = WiFindType.bodyText,
            color = WiFindPalette.ink,
        )
        Spacer(Modifier.height(24.dp))
        RadioCard(
            title = stringResource(R.string.report_connectivity_title),
            description = stringResource(R.string.report_connectivity_desc),
            icon = AppIcons.wifi(),
            selected = true,
            onClick = {},
        )
        Spacer(Modifier.height(16.dp))
        RadioCard(
            title = stringResource(R.string.report_suggestion_title),
            description = stringResource(R.string.report_suggestion_desc),
            icon = AppIcons.pin(),
            selected = false,
            onClick = {},
            enabled = false,
            trailingLabel = stringResource(R.string.report_coming_soon),
        )
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = stringResource(R.string.next),
            onClick = onNext,
            modifier = Modifier.padding(horizontal = WiFindDimens.buttonHInset - WiFindDimens.screenHPadding),
        )
        Spacer(Modifier.weight(1f))
    }
}
