package com.wifind.app.ui.screens.auth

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import com.wifind.app.R
import com.wifind.app.ui.components.PrimaryButton
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

@Composable
fun NameFormScreen(
    onSave: (String) -> Unit,
    onBack: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    Box(
        Modifier
            .fillMaxSize()
            .background(WiFindPalette.surface)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = WiFindDimens.screenHPadding, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(40.dp))

            // Back button
            Row(Modifier.fillMaxWidth()) {
                androidx.compose.material3.IconButton(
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

            Spacer(Modifier.height(16.dp))

            // Name input
            val errorText = remember { mutableStateOf("") }
            androidx.compose.material3.TextField(
                value = name,
                onValueChange = {
                    name = it
                    if (it.isNotBlank()) errorText.value = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                singleLine = true,
                colors = androidx.compose.material3.TextFieldDefaults.colors(
                    focusedContainerColor = WiFindPalette.card,
                    unfocusedContainerColor = WiFindPalette.card,
                    focusedIndicatorColor = WiFindPalette.navy,
                    unfocusedIndicatorColor = WiFindPalette.cardBorder,
                    disabledIndicatorColor = WiFindPalette.cardBorder,
                    cursorColor = WiFindPalette.navy,
                    focusedTextColor = WiFindPalette.ink,
                    unfocusedTextColor = WiFindPalette.ink,
                    focusedPlaceholderColor = WiFindPalette.ink.copy(alpha = 0.4f),
                    unfocusedPlaceholderColor = WiFindPalette.ink.copy(alpha = 0.4f),
                    focusedLabelColor = WiFindPalette.ink.copy(alpha = 0.6f),
                    unfocusedLabelColor = WiFindPalette.ink.copy(alpha = 0.6f),
                ),
                label = { Text(stringResource(R.string.name_form_hint), style = WiFindType.body1, color = WiFindPalette.ink.copy(alpha = 0.6f)) },
                shape = RoundedCornerShape(WiFindDimens.inputRadius),
            )

            if (errorText.value.isNotBlank()) {
                Text(
                    errorText.value,
                    style = WiFindType.caption,
                    color = WiFindPalette.errorRed,
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                )
            }

            Spacer(Modifier.weight(1f))

            val saveText = stringResource(R.string.name_form_save)
            val emptyError = stringResource(R.string.name_form_error)
            PrimaryButton(
                text = saveText,
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isBlank()) {
                        errorText.value = emptyError
                    } else {
                        loading = true
                        onSave(trimmed)
                    }
                },
                loading = loading,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}