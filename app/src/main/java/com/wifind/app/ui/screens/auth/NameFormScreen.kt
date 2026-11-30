package com.wifind.app.ui.screens.auth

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

// The two names are saved as one display name ("First Last"), and Firestore rules
// allow at most 30 characters. 15 + 1 space + 14 = 30.
private const val MAX_FIRST_NAME = 15
private const val MAX_LAST_NAME = 14

/**
 * Asks the student for a first and last name after signing in with Google.
 * The fields can be pre-filled from the Google account name.
 */
@Composable
fun NameFormScreen(
    onSave: (firstName: String, lastName: String) -> Unit,
    onBack: () -> Unit,
    initialFirstName: String = "",
    initialLastName: String = "",
) {
    var firstName by remember { mutableStateOf(initialFirstName) }
    var lastName by remember { mutableStateOf(initialLastName) }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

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
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(40.dp))

            // Back button
            Row(Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = WiFindPalette.ink,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    stringResource(R.string.name_form_title),
                    style = WiFindType.heading1,
                    color = WiFindPalette.ink,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "This name will appear on your ratings. You can change it later in Profile.",
                    style = WiFindType.body1,
                    color = WiFindPalette.ink.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(8.dp))

            NameField(
                value = firstName,
                onValueChange = {
                    firstName = it.take(MAX_FIRST_NAME)
                    error = ""
                },
                label = stringResource(R.string.name_form_first_hint),
                imeAction = ImeAction.Next,
            )

            NameField(
                value = lastName,
                onValueChange = {
                    lastName = it.take(MAX_LAST_NAME)
                    error = ""
                },
                label = stringResource(R.string.name_form_last_hint),
                imeAction = ImeAction.Done,
            )

            if (error.isNotBlank()) {
                Text(
                    error,
                    style = WiFindType.caption,
                    color = WiFindPalette.errorRed,
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                )
            }

            Spacer(Modifier.weight(1f))

            val emptyError = stringResource(R.string.name_form_error)
            PrimaryButton(
                text = stringResource(R.string.name_form_save),
                onClick = {
                    // Trim and collapse extra spaces inside each name
                    val first = firstName.trim().replace(Regex("\\s+"), " ")
                    val last = lastName.trim().replace(Regex("\\s+"), " ")
                    if (first.isBlank() || last.isBlank()) {
                        error = emptyError
                    } else {
                        loading = true
                        onSave(first, last)
                    }
                },
                loading = loading,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun NameField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    imeAction: ImeAction,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = imeAction,
        ),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = WiFindPalette.card,
            unfocusedContainerColor = WiFindPalette.card,
            focusedIndicatorColor = WiFindPalette.navy,
            unfocusedIndicatorColor = WiFindPalette.cardBorder,
            disabledIndicatorColor = WiFindPalette.cardBorder,
            cursorColor = WiFindPalette.navy,
            focusedTextColor = WiFindPalette.ink,
            unfocusedTextColor = WiFindPalette.ink,
            focusedLabelColor = WiFindPalette.ink.copy(alpha = 0.6f),
            unfocusedLabelColor = WiFindPalette.ink.copy(alpha = 0.6f),
        ),
        label = {
            Text(label, style = WiFindType.body1, color = WiFindPalette.ink.copy(alpha = 0.6f))
        },
        shape = RoundedCornerShape(WiFindDimens.inputRadius),
    )
}