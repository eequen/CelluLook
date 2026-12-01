package com.wifind.app.ui.screens.rate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wifind.app.R
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

@Composable
fun RateSuccessScreen(
    isNewSpot: Boolean,
    onDone: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(WiFindPalette.surface),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = WiFindDimens.screenHPadding, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Spacer(Modifier.weight(1f))

            // Success animation/icon
            Box(
                Modifier
                    .size(120.dp)
                    .background(WiFindPalette.navy.copy(alpha = 0.1f), RoundedCornerShape(60.dp))
                    .clip(RoundedCornerShape(60.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = WiFindPalette.navy,
                    modifier = Modifier.size(60.dp),
                )
            }

            // Title
            Text(
                stringResource(if (isNewSpot) R.string.rate_success_title else R.string.rate_success_title),
                style = WiFindType.heading1,
                color = WiFindPalette.ink,
                textAlign = TextAlign.Center,
            )

            // Message
            Text(
                stringResource(if (isNewSpot) R.string.rate_success_new else R.string.rate_success_existing),
                style = WiFindType.body1,
                color = WiFindPalette.ink.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
            )

            // Highlight card
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(WiFindPalette.navy.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .padding(20.dp)
                    .clip(RoundedCornerShape(12.dp)),
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(AppIcons.pin(), null, tint = WiFindPalette.navy, modifier = Modifier.size(28.dp))
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                stringResource(if (isNewSpot) R.string.rate_success_spot_added else R.string.rate_success_rating_added),
                                style = WiFindType.cardTitle,
                                color = WiFindPalette.ink,
                            )
                            Text(
                                stringResource(R.string.rate_success_help_others),
                                style = WiFindType.cardSubtitle,
                                color = WiFindPalette.ink.copy(alpha = 0.7f),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Continue button
            PrimaryButton(
                text = stringResource(R.string.rate_success_continue),
                onClick = onDone,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}