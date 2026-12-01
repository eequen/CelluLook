package com.wifind.app.ui.screens.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wifind.app.R
import com.wifind.app.ui.components.BackTitleRow
import com.wifind.app.ui.components.StarGuideSheet
import com.wifind.app.ui.components.wiCard
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

@Composable
fun AboutScreen(onBack: () -> Unit) {
    var showGuide by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(WiFindPalette.surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WiFindDimens.screenHPadding, vertical = 16.dp),
    ) {
        BackTitleRow(title = stringResource(R.string.about_title), onBack = onBack, horizontalPadding = 0.dp)

        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // The logo is a full-color image, so it is drawn as an Image (no tint).
            Image(
                painter = AppIcons.logo(),
                contentDescription = null,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(24.dp)),
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stringResource(R.string.app_name),
                    style = WiFindType.heading1,
                    color = WiFindPalette.ink,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.about_version, "1.0"),
                    style = WiFindType.body2,
                    color = WiFindPalette.ink.copy(alpha = 0.6f),
                )
            }

            Box(Modifier.fillMaxWidth().wiCard().padding(20.dp)) {
                Text(
                    stringResource(R.string.about_description),
                    style = WiFindType.body1,
                    color = WiFindPalette.ink,
                    lineHeight = 22.sp,
                )
            }

            Column(
                Modifier.fillMaxWidth().wiCard().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(R.string.about_ratings_title), style = WiFindType.cardTitle, color = WiFindPalette.ink)
                Text(
                    stringResource(R.string.about_ratings_body),
                    style = WiFindType.body2,
                    color = WiFindPalette.ink,
                    lineHeight = 20.sp,
                )
                TextButton(onClick = { showGuide = true }) {
                    Text(stringResource(R.string.about_view_guide), style = WiFindType.buttonLabel, color = WiFindPalette.navy)
                }
            }

            Column(
                Modifier.fillMaxWidth().wiCard().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(R.string.about_credits_title), style = WiFindType.cardTitle, color = WiFindPalette.ink)
                listOf(
                    R.string.about_credit_campus,
                    R.string.about_credit_osm,
                    R.string.about_credit_firebase,
                ).forEach {
                    Text(stringResource(it), style = WiFindType.body2, color = WiFindPalette.ink.copy(alpha = 0.7f))
                }
            }
        }
    }

    if (showGuide) StarGuideSheet(onDismiss = { showGuide = false })
}
