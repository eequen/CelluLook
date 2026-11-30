package com.wifind.app.ui.screens.profile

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wifind.app.R
import com.wifind.app.ui.components.BackTitleRow
import com.wifind.app.ui.components.wiCard
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val scrollState = rememberScrollState()

    Box(
        Modifier
            .fillMaxSize()
            .background(WiFindPalette.surface)
            .verticalScroll(scrollState)
            .padding(horizontal = WiFindDimens.screenHPadding, vertical = 16.dp),
    ) {
        BackTitleRow(title = stringResource(R.string.about_title), onBack = onBack)

        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // App icon
            Box(
                Modifier
                    .size(100.dp)
                    .background(WiFindPalette.navy, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AppIcons.logo(), contentDescription = null, tint = WiFindPalette.onNavy, modifier = Modifier.size(60.dp))
            }

            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    stringResource(R.string.app_name),
                    style = WiFindType.heading1,
                    color = WiFindPalette.ink,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.about_version, "1.0.0-mvp"),
                    style = WiFindType.body2,
                    color = WiFindPalette.ink.copy(alpha = 0.6f),
                )
            }

            Spacer(Modifier.height(8.dp))

            // Description
            Box(
                Modifier
                    .fillMaxWidth()
                    .wiCard()
                    .padding(20.dp),
            ) {
                Text(
                    stringResource(R.string.about_description),
                    style = WiFindType.body1,
                    color = WiFindPalette.ink,
                    lineHeight = 22.sp,
                )
            }

            // Star rating guide reference
            Box(
                Modifier
                    .fillMaxWidth()
                    .wiCard()
                    .padding(20.dp),
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Star Rating Guide", style = WiFindType.cardTitle, color = WiFindPalette.ink)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "1 star — Barely works: Constant buffering, failed uploads, timeouts.\n" +
                        "2 stars — Poor: Frequent interruptions, slow loads, dropped calls.\n" +
                        "3 stars — Okay: Works most of the time, occasional hiccups.\n" +
                        "4 stars — Good: Reliable, fast enough for the task.\n" +
                        "5 stars — Excellent: Flawless, fast, no issues at all.",
                        style = WiFindType.body2,
                        color = WiFindPalette.ink,
                        lineHeight = 20.sp,
                    )
                }
            }

            // Credits
            Box(
                Modifier
                    .fillMaxWidth()
                    .wiCard()
                    .padding(20.dp),
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Credits", style = WiFindType.cardTitle, color = WiFindPalette.ink)
                    Text("Built for CS 312: Mobile Computing, BatStateU Alangilan", style = WiFindType.body2, color = WiFindPalette.ink.copy(alpha = 0.7f))
                    Text("OpenStreetMap tiles via osmdroid", style = WiFindType.body2, color = WiFindPalette.ink.copy(alpha = 0.7f))
                    Text("Firebase Firestore + Auth", style = WiFindType.body2, color = WiFindPalette.ink.copy(alpha = 0.7f))
                    Text("OkHttp for speed tests", style = WiFindType.body2, color = WiFindPalette.ink.copy(alpha = 0.7f))
                }
            }
        }
    }
}