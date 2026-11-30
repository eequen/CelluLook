package com.wifind.app.ui.screens.profile

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wifind.app.R
import com.wifind.app.device.LocationHelper
import com.wifind.app.ui.components.BackTitleRow
import com.wifind.app.ui.components.wiCard
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.Permissions

@Composable
fun SettingsInProfileScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val locationHelper = remember { LocationHelper(context) }
    val scrollState = rememberScrollState()

    // Check permissions
    var locationGranted by remember { mutableStateOf(false) }
    var phoneGranted by remember { mutableStateOf(false) }
    var wifiGranted by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        locationGranted = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        phoneGranted = context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == android.content.pm.PackageManager.PERMISSION_GRANTED
        wifiGranted = context.checkSelfPermission(Manifest.permission.ACCESS_WIFI_STATE) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(WiFindPalette.surface)
            .verticalScroll(scrollState)
            .padding(horizontal = WiFindDimens.screenHPadding, vertical = 16.dp),
    ) {
        BackTitleRow(title = stringResource(R.string.settings_title), onBack = onBack)

        // Permissions section
        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeader(title = stringResource(R.string.settings_permissions))

            PermissionRow(
                icon = { Icon(Icons.Filled.LocationOn, contentDescription = null, tint = WiFindPalette.ink, modifier = Modifier.size(24.dp)) },
                title = stringResource(R.string.settings_permissions_location),
                subtitle = "Required for pinning spots on the map",
                granted = locationGranted,
                onOpenSettings = { openAppSettings(context) },
            )

            PermissionRow(
                icon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = WiFindPalette.ink, modifier = Modifier.size(24.dp)) },
                title = stringResource(R.string.settings_permissions_phone),
                subtitle = "Reads carrier, network type, and signal strength",
                granted = phoneGranted,
                onOpenSettings = { openAppSettings(context) },
            )

            PermissionRow(
                icon = { Icon(Icons.Filled.Wifi, contentDescription = null, tint = WiFindPalette.ink, modifier = Modifier.size(24.dp)) },
                title = stringResource(R.string.settings_permissions_wifi),
                subtitle = "Reads Wi-Fi SSID and signal (needs location permission)",
                granted = wifiGranted,
                onOpenSettings = { openAppSettings(context) },
            )
        }

        Spacer(Modifier.height(24.dp))

        // Version info
        SectionHeader(title = "App Info")
        Box(
            Modifier
                .fillMaxWidth()
                .wiCard()
                .padding(16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Version", style = WiFindType.body1, color = WiFindPalette.ink)
                Text(stringResource(R.string.settings_version_fmt, "1.0.0-mvp"), style = WiFindType.body1, color = WiFindPalette.ink.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(title, style = WiFindType.sectionHeading, color = WiFindPalette.ink, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp))
}

@Composable
private fun PermissionRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    granted: Boolean,
    onOpenSettings: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .wiCard()
            .padding(16.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .background(if (granted) WiFindPalette.ratingGood.copy(alpha = 0.1f) else WiFindPalette.cardBorder.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = WiFindType.body1, color = WiFindPalette.ink, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = WiFindType.caption, color = WiFindPalette.ink.copy(alpha = 0.6f))
            }
            if (!granted) {
                androidx.compose.material3.TextButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    Text("Enable", style = WiFindType.buttonLabel, color = WiFindPalette.navy)
                }
            } else {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Granted", tint = WiFindPalette.ratingGood, modifier = Modifier.size(24.dp))
            }
        }
    }
}

private fun openAppSettings(context: android.content.Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = android.net.Uri.fromParts("package", context.packageName, null)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
    context.startActivity(intent)
}