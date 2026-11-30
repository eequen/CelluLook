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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.wifind.app.R
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.components.wiCard
import com.wifind.app.ui.screens.auth.MAX_FIRST_NAME
import com.wifind.app.ui.screens.auth.MAX_LAST_NAME
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.FirebaseAuthHelper
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    onHistoryClick: () -> Unit,
    onPermissionsClick: () -> Unit,
    onAboutClick: () -> Unit,
    onLogoutClick: () -> Unit,
    isGuest: Boolean = false,
    onSignIn: () -> Unit = {},
) {
    val uid = FirebaseAuthHelper.currentUid() ?: ""
    val scope = rememberCoroutineScope()
    val allReports by WiFindRepository.reports.collectAsState()
    val ratingCount = remember(allReports, uid) { allReports.count { it.uid == uid } }

    // Start from the last known name so the Profile tab never flashes "Guest"
    val cached = remember(uid) { WiFindRepository.cachedProfile(uid) }
    var loaded by remember(uid) { mutableStateOf(cached != null) }
    var firstName by remember(uid) { mutableStateOf(cached?.firstName ?: "") }
    var lastName by remember(uid) { mutableStateOf(cached?.lastName ?: "") }
    var displayName by remember(uid) { mutableStateOf(cached?.displayName ?: "") }
    var showEdit by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(uid, isGuest) {
        if (uid.isNotBlank() && !isGuest) {
            WiFindRepository.getUserProfile(uid)?.let {
                firstName = it.firstName
                lastName = it.lastName
                displayName = it.displayName
                // Older profiles only have displayName: split it for the edit form.
                if (firstName.isBlank() && lastName.isBlank() && displayName.isNotBlank()) {
                    val parts = displayName.split(" ").filter { p -> p.isNotBlank() }
                    firstName = (if (parts.size > 1) parts.dropLast(1).joinToString(" ") else parts.first())
                        .take(MAX_FIRST_NAME)
                    lastName = (if (parts.size > 1) parts.last() else "").take(MAX_LAST_NAME)
                }
            }
            loaded = true
        }
    }

    val guestLabel = stringResource(R.string.profile_anonymous)
    val googleName = remember(uid) { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.displayName.orEmpty() }
    // Blank while the name is still loading (a grey bar is shown instead of the text)
    val nameLoading = !isGuest && displayName.isBlank() && !loaded
    val shownName = when {
        isGuest -> guestLabel
        displayName.isNotBlank() -> displayName
        nameLoading -> ""
        googleName.isNotBlank() -> googleName
        else -> guestLabel
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(WiFindPalette.surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WiFindDimens.screenHPadding, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Name card
        Row(
            Modifier
                .fillMaxWidth()
                .wiCard()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                Modifier
                    .size(64.dp)
                    .background(WiFindPalette.navy, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    shownName.firstOrNull()?.uppercase() ?: "",
                    style = WiFindType.heading1.copy(fontSize = 28.sp),
                    color = WiFindPalette.onNavy,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(Modifier.weight(1f)) {
                if (nameLoading) {
                    Box(
                        Modifier
                            .width(140.dp)
                            .height(20.dp)
                            .background(WiFindPalette.ink.copy(alpha = 0.08f), RoundedCornerShape(6.dp)),
                    )
                } else {
                    Text(
                        shownName,
                        style = WiFindType.sectionHeading,
                        color = WiFindPalette.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (isGuest) {
                    Text(
                        stringResource(R.string.profile_anon_hint),
                        style = WiFindType.caption,
                        color = WiFindPalette.ink.copy(alpha = 0.6f),
                    )
                }
            }
            if (!isGuest && displayName.isNotBlank()) {
                IconButton(onClick = { showEdit = true }) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.profile_edit_name),
                        tint = WiFindPalette.navy,
                        modifier = Modifier.size(22.dp),
                    )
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

        // Menu
        if (!isGuest) {
            ProfileMenuItem(
                icon = Icons.Filled.History,
                title = stringResource(R.string.profile_history),
                subtitle = if (ratingCount == 0) stringResource(R.string.profile_history_none)
                else stringResource(R.string.profile_history_count, ratingCount),
                onClick = onHistoryClick,
            )
        }
        ProfileMenuItem(
            icon = Icons.Filled.Settings,
            title = stringResource(R.string.settings_permissions),
            subtitle = stringResource(R.string.profile_permissions_sub),
            onClick = onPermissionsClick,
        )
        ProfileMenuItem(
            icon = Icons.Filled.Info,
            title = stringResource(R.string.profile_about),
            subtitle = stringResource(R.string.profile_about_sub),
            onClick = onAboutClick,
        )
        ProfileMenuItem(
            icon = Icons.Filled.Logout,
            title = stringResource(R.string.profile_logout),
            subtitle = null,
            tint = WiFindPalette.errorRed,
            onClick = { showLogoutConfirm = true },
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text(stringResource(R.string.profile_logout_confirm_title), style = WiFindType.cardTitle, color = WiFindPalette.ink) },
            text = {
                Text(
                    stringResource(if (isGuest) R.string.profile_logout_confirm_guest else R.string.profile_logout_confirm_body),
                    style = WiFindType.body1,
                    color = WiFindPalette.ink,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onLogoutClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WiFindPalette.errorRed),
                ) {
                    Text(stringResource(R.string.profile_logout), style = WiFindType.buttonLabel, color = WiFindPalette.onNavy)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text(stringResource(R.string.history_cancel), style = WiFindType.buttonLabel, color = WiFindPalette.navy)
                }
            },
        )
    }

    if (showEdit) {
        EditNameDialog(
            initialFirst = firstName,
            initialLast = lastName,
            onDismiss = { showEdit = false },
            onSave = { first, last, onDone ->
                scope.launch {
                    val ok = WiFindRepository.saveUserName(uid, first, last)
                    if (ok) {
                        firstName = first
                        lastName = last
                        displayName = "$first $last".trim()
                        showEdit = false
                    }
                    onDone(ok)
                }
            },
        )
    }
}

@Composable
private fun EditNameDialog(
    initialFirst: String,
    initialLast: String,
    onDismiss: () -> Unit,
    onSave: (first: String, last: String, onDone: (Boolean) -> Unit) -> Unit,
) {
    var first by remember { mutableStateOf(initialFirst) }
    var last by remember { mutableStateOf(initialLast) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val emptyError = stringResource(R.string.name_form_error)
    val saveError = stringResource(R.string.profile_name_save_failed)

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(stringResource(R.string.profile_edit_name), style = WiFindType.cardTitle, color = WiFindPalette.ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = first,
                    onValueChange = { first = it.take(MAX_FIRST_NAME); error = "" },
                    label = { Text(stringResource(R.string.name_form_first_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                OutlinedTextField(
                    value = last,
                    onValueChange = { last = it.take(MAX_LAST_NAME); error = "" },
                    label = { Text(stringResource(R.string.name_form_last_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                )
                if (error.isNotBlank()) {
                    Text(error, style = WiFindType.caption, color = WiFindPalette.errorRed)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                onClick = {
                    val f = first.trim().replace(Regex("\\s+"), " ")
                    val l = last.trim().replace(Regex("\\s+"), " ")
                    if (f.isBlank() || l.isBlank()) {
                        error = emptyError
                    } else {
                        saving = true
                        onSave(f, l) { ok ->
                            saving = false
                            if (!ok) error = saveError
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = WiFindPalette.navy),
            ) {
                if (saving) CircularProgressIndicator(color = WiFindPalette.onNavy, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(stringResource(R.string.history_save), style = WiFindType.buttonLabel, color = WiFindPalette.onNavy)
            }
        },
        dismissButton = {
            TextButton(enabled = !saving, onClick = onDismiss) {
                Text(stringResource(R.string.history_cancel), style = WiFindType.buttonLabel, color = WiFindPalette.navy)
            }
        },
    )
}

@Composable
private fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String?,
    tint: Color = WiFindPalette.ink,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .wiCard()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            Modifier
                .size(44.dp)
                .background(tint.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = WiFindType.body1, color = tint, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = WiFindType.caption, color = WiFindPalette.ink.copy(alpha = 0.6f))
            }
        }
        Icon(
            Icons.Filled.ArrowForward,
            contentDescription = null,
            tint = WiFindPalette.ink.copy(alpha = 0.4f),
            modifier = Modifier.size(20.dp),
        )
    }
}
