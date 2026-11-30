package com.wifind.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.navigation.Routes
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindTheme
import com.wifind.app.ui.theme.WiFindType

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().navigationBarsPadding()) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(WiFindPalette.cardBorder),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WiFindDimens.screenHPadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            NavItem(
                icon = AppIcons.home(),
                label = stringResource(R.string.nav_home),
                selected = currentRoute == Routes.HOME,
                onClick = { onNavigate(Routes.HOME) },
                modifier = Modifier.weight(1f),
            )
            NavItem(
                icon = AppIcons.mapPin(),
                label = stringResource(R.string.nav_spots),
                selected = currentRoute == Routes.SPOTS,
                onClick = { onNavigate(Routes.SPOTS) },
                modifier = Modifier.weight(1f),
            )
            NavItem(
                icon = AppIcons.compare(),
                label = stringResource(R.string.nav_compare),
                selected = currentRoute == Routes.COMPARE,
                onClick = { onNavigate(Routes.COMPARE) },
                modifier = Modifier.weight(1f),
            )
            NavItem(
                icon = AppIcons.profile(),
                label = stringResource(R.string.nav_profile),
                selected = currentRoute == Routes.PROFILE,
                onClick = { onNavigate(Routes.PROFILE) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun NavItem(
    icon: androidx.compose.ui.graphics.painter.Painter,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (selected) WiFindPalette.navy else WiFindPalette.ink.copy(alpha = 0.5f)
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Image(
            painter = icon,
            contentDescription = null,
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(color),
            modifier = Modifier.size(24.dp),
        )
        Text(
            label,
            style = WiFindType.caption.copy(fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Normal),
            color = color,
        )
    }
}