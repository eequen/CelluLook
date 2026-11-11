package com.wifind.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

/**
 * Manual carrier / network-type entry (UI_SPEC §7 "permission denied / no
 * signal data"): offered when TelephonyManager cannot report one of the
 * values, shared by the Home connection card and the rate-step snapshot.
 */
@Composable
fun ManualNetworkDialog(
    carrier: String,
    networkType: String,
    onSave: (carrier: String, networkType: String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var carrierField by rememberSaveable { mutableStateOf(carrier) }
    var typeField by rememberSaveable { mutableStateOf(networkType) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = {
            Text(
                text = stringResource(R.string.manual_network_title),
                style = WiFindType.cardTitle,
                color = WiFindPalette.ink,
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = carrierField,
                    onValueChange = { carrierField = it },
                    label = { Text(stringResource(R.string.manual_network_carrier)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = typeField,
                    onValueChange = { typeField = it },
                    label = { Text(stringResource(R.string.manual_network_type)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(carrierField, typeField) }) {
                Text(
                    text = stringResource(R.string.manual_network_save),
                    color = WiFindPalette.navy,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.manual_network_cancel),
                    color = WiFindPalette.ink,
                )
            }
        },
    )
}
