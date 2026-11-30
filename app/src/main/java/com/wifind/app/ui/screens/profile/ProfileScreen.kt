package com.wifind.app.ui.screens.profile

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.FirebaseAuthHelper
import kotlinx.coroutines.launch
import com.wifind.app.ui.components.wiCard

@Composable
fun ProfileScreen(
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onNameChange: (String) -> Unit,
    isGuest: Boolean = false,
    onSignIn: () -> Unit = {},
) {
    val uid = FirebaseAuthHelper.currentUid() ?: ""
    var userName by remember { mutableStateOf<String?>(null) }
    val isAnon = isGuest

    LaunchedEffect(uid) {
        if (uid.isNotBlank()) {
            userName = WiFindRepository.getUserName(uid)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(WiFindPalette.surface)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = WiFindDimens.screenHPadding, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Profile header
            Box(
                Modifier
                    .fillMaxWidth()
                    .wiCard()
                    .padding(20.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Avatar
                    Box(
                        Modifier
                            .size(72.dp)
                            .background(WiFindPalette.navy, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            userName?.firstOrNull()?.uppercase() ?: "?",
                            style = WiFindType.heading1.copy(fontSize = 32.sp),
                            color = WiFindPalette.onNavy,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Column(Modifier.weight(1f)) {
                        Text(
                            userName ?: stringResource(R.string.profile_anonymous),
                            style = WiFindType.sectionHeading,
                            color = WiFindPalette.ink,
                            maxLines = 1,
                        )
                        if (isAnon) {
                            Text(
                                stringResource(R.string.profile_anon_hint),
                                style = WiFindType.body2,
                                color = WiFindPalette.ink.copy(alpha = 0.5f),
                                maxLines = 2,
                            )
                        }
                    }

                    // Edit name button
                    androidx.compose.material3.IconButton(
                        onClick = { /* handled by name change dialog */ },
                        modifier = Modifier.padding(4.dp),
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit name", tint = WiFindPalette.navy, modifier = Modifier.size(22.dp))
                    }
                }
            }

            // Guests need a Google account to rate spots
            if (isGuest) {
                PrimaryButton(
                    text = stringResource(R.string.sign_in_with_google),
                    onClick = onSignIn,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Menu items
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                ProfileMenuItem(
                    icon = { Icon(Icons.Filled.History, contentDescription = null, tint = WiFindPalette.ink, modifier = Modifier.size(24.dp)) },
                    title = stringResource(R.string.profile_history),
                    subtitle = "View and edit your submitted ratings",
                    onClick = onHistoryClick,
                )
                ProfileMenuItem(
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null, tint = WiFindPalette.ink, modifier = Modifier.size(24.dp)) },
                    title = stringResource(R.string.profile_settings),
                    subtitle = "Permissions and app settings",
                    onClick = onSettingsClick,
                )
                ProfileMenuItem(
                    icon = { Icon(Icons.Filled.Info, contentDescription = null, tint = WiFindPalette.ink, modifier = Modifier.size(24.dp)) },
                    title = stringResource(R.string.profile_about),
                    subtitle = "About CelluLook and version info",
                    onClick = onAboutClick,
                )
                ProfileMenuItem(
                    icon = { Icon(Icons.Filled.Logout, contentDescription = null, tint = WiFindPalette.errorRed, modifier = Modifier.size(24.dp)) },
                    title = stringResource(R.string.profile_logout),
                    subtitle = "Sign out of your account",
                    titleColor = WiFindPalette.errorRed,
                    onClick = onLogoutClick,
                )
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    titleColor: androidx.compose.ui.graphics.Color = WiFindPalette.ink,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .wiCard()
            .clickable(onClick = onClick)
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
                    .background(WiFindPalette.navy.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = WiFindType.body1, color = titleColor, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = WiFindType.caption, color = WiFindPalette.ink.copy(alpha = 0.6f))
            }
            Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = WiFindPalette.ink.copy(alpha = 0.4f), modifier = Modifier.size(20.dp))
        }
    }
}