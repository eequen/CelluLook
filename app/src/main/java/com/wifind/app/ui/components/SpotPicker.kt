package com.wifind.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.wifind.app.R
import com.wifind.app.data.model.Spot
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

/**
 * LocationDropdown with a spot picker menu (UI_SPEC §4.7): shows the
 * "Select campus location" placeholder until a spot is chosen, then its
 * name and detail line. Used by Home ("Find a good spot") and Compare.
 */
@Composable
fun SpotPicker(
    spots: List<Spot>,
    selectedSpotId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val selected = spots.firstOrNull { it.id == selectedSpotId }

    Box(modifier.fillMaxWidth()) {
        LocationDropdown(
            title = selected?.name ?: stringResource(R.string.location_select_title),
            subtitle = selected?.detailLine()?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.location_select_subtitle),
            onClick = { if (spots.isNotEmpty()) menuOpen = true },
        )
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            spots.forEach { spot ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = spot.name,
                            style = WiFindType.bodyText,
                            color = WiFindPalette.ink,
                        )
                    },
                    onClick = {
                        onSelect(spot.id)
                        menuOpen = false
                    },
                )
            }
        }
    }
}
