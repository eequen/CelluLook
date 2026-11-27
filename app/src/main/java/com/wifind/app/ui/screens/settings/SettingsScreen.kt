package com.wifind.app.ui.screens.settings

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.wifind.app.device.LocationHelper
import com.wifind.app.ui.components.BackTitleRow
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.wiCard
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.Permissions

@Composable
fun SettingsScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }

    val version = remember(context) {
        @Suppress("DEPRECATION")
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
    }
    val locationAllowed = remember(refresh) {
        Permissions.granted(context, Manifest.permission.ACCESS_FINE_LOCATION) ||
                Permissions.granted(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    }
    val phoneAllowed = remember(refresh) { Permissions.granted(context, Manifest.permission.READ_PHONE_STATE) }
    val locationOn = remember(refresh) { LocationHelper(context).isLocationOn() }

    Column(modifier.fillMaxSize()) {
        BackTitleRow(title = "Settings", onBack = onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WiFindDimens.screenHPadding)
                .padding(bottom = 24.dp),
        ) {
            Section("Permissions") {
                StatusRow(
                    title = "Location",
                    detail = "Shows your Wi-Fi name and pins new spots on the map.",
                    ok = locationAllowed,
                )
                Divider()
                StatusRow(
                    title = "Phone",
                    detail = "Shows your carrier, network type, and signal.",
                    ok = phoneAllowed,
                )
                Divider()
                StatusRow(
                    title = "Location services",
                    detail = "Must be on to pin new spots. Tap to change.",
                    ok = locationOn,
                    onText = "On",
                    offText = "Off",
                    onClick = { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
                )
                if (!locationAllowed || !phoneAllowed) {
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(text = "Open app settings", onClick = { Permissions.openAppSettings(context) })
                }
            }

            Section("About") {
                Text("WiFind", style = WiFindType.cardTitle, color = WiFindPalette.ink)
                Body("Version $version")
                Spacer(Modifier.height(8.dp))
                Body("Students test and rate Wi-Fi and mobile data at campus spots so others can find where they can actually connect. No account needed.")
                Spacer(Modifier.height(8.dp))
                Body("CS 312 · BatStateU Alangilan")
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Spacer(Modifier.height(16.dp))
    Text(title, style = WiFindType.sectionHeading, color = WiFindPalette.ink)
    Spacer(Modifier.height(8.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .wiCard()
            .padding(16.dp),
    ) { content() }
}

@Composable
private fun StatusRow(
    title: String,
    detail: String,
    ok: Boolean,
    onText: String = "Allowed",
    offText: String = "Not allowed",
    onClick: (() -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = WiFindType.cardTitle, color = WiFindPalette.ink)
            Body(detail)
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            if (ok) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
            contentDescription = null,
            tint = if (ok) WiFindPalette.ratingGood else WiFindPalette.ratingPoor,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            if (ok) onText else offText,
            style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
            color = if (ok) WiFindPalette.ratingGood else WiFindPalette.ratingPoor,
        )
    }
}

@Composable
private fun Divider() = HorizontalDivider(
    modifier = Modifier.padding(vertical = 6.dp),
    thickness = 0.5.dp,
    color = WiFindPalette.cardBorder,
)

@Composable
private fun Body(text: String) {
    Text(text, style = WiFindType.cardSubtitle, color = WiFindPalette.ink)
}