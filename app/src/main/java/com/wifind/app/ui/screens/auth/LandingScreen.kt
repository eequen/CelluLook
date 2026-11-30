package com.wifind.app.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
fun LandingScreen(
    onGoogleSignIn: () -> Unit,
    onGuest: () -> Unit,
    guestPending: Boolean = false,
    googleSignInPending: Boolean = false,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(WiFindPalette.surface)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = WiFindDimens.screenHPadding, vertical = 40.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))

            // CelluLook logo
            Box(
                Modifier
                    .size(112.dp)
                    .background(WiFindPalette.surface, RoundedCornerShape(24.dp))
                    .border(1.dp, WiFindPalette.cardBorder, RoundedCornerShape(24.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(painter = AppIcons.logo(), contentDescription = null, modifier = Modifier.size(84.dp))
            }

            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    stringResource(R.string.landing_title),
                    style = WiFindType.heading1,
                    color = WiFindPalette.ink,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.landing_subtitle),
                    style = WiFindType.body1,
                    color = WiFindPalette.ink.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.weight(1f))

            // Google Sign-In button
            PrimaryButton(
                text = stringResource(R.string.landing_continue),
                onClick = onGoogleSignIn,
                loading = googleSignInPending,
                modifier = Modifier.fillMaxWidth(),
            )

            // Divider
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.foundation.layout.Box(
                    Modifier.weight(1f).height(1.dp).background(WiFindPalette.cardBorder)
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    "or",
                    style = WiFindType.body2,
                    color = WiFindPalette.ink.copy(alpha = 0.5f),
                )
                Spacer(Modifier.width(16.dp))
                androidx.compose.foundation.layout.Box(
                    Modifier.weight(1f).height(1.dp).background(WiFindPalette.cardBorder)
                )
            }

            // Guest button (browse only, no rating)
            androidx.compose.material3.OutlinedButton(
                onClick = onGuest,
                enabled = !guestPending && !googleSignInPending,
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    contentColor = WiFindPalette.ink,
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, WiFindPalette.cardBorder),
                shape = RoundedCornerShape(WiFindDimens.buttonRadius),
            ) {
                Text(
                    stringResource(R.string.landing_guest),
                    style = WiFindType.buttonLabel,
                )
            }

            // Short note about what guests can and cannot do
            Text(
                stringResource(R.string.landing_guest_hint),
                style = WiFindType.caption,
                color = WiFindPalette.ink.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}