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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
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

/**
 * BottomNavBar (AGENTS_REDESIGN §12.1, strict to the mockup): four items
 * (Home, Spots, Compare, Reports) on Home and on the Reports tab's type
 * step, three items (Reports hidden) everywhere else including the report
 * flow's location step; icon above label, rounded `navSelected` pill behind
 * the selected item, on a 1 dp navy line. Reports stays reachable from
 * Home, the Reports tab, and the report flow.
 */
@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedTab = Routes.tabOf(currentRoute)
    val showReports = currentRoute == Routes.HOME || currentRoute == Routes.REPORTS
    Column(modifier = modifier.fillMaxWidth().navigationBarsPadding()) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(WiFindDimens.hairline)
                .background(WiFindPalette.navy),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            NavItem(
                route = Routes.HOME,
                painter = AppIcons.navHome(),
                label = stringResource(R.string.nav_home),
                selected = selectedTab == Routes.HOME,
                onClick = onNavigate,
            )
            NavItem(
                route = Routes.SPOTS,
                painter = AppIcons.navSpots(),
                label = stringResource(R.string.nav_spots),
                selected = selectedTab == Routes.SPOTS,
                onClick = onNavigate,
            )
            NavItem(
                route = Routes.COMPARE,
                painter = AppIcons.navCompare(),
                label = stringResource(R.string.nav_compare),
                selected = selectedTab == Routes.COMPARE,
                onClick = onNavigate,
            )
            if (showReports) {
                NavItem(
                    route = Routes.REPORTS,
                    painter = AppIcons.navReports(),
                    label = stringResource(R.string.nav_reports),
                    selected = selectedTab == Routes.REPORTS,
                    onClick = onNavigate,
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    route: String,
    painter: Painter,
    label: String,
    selected: Boolean,
    onClick: (String) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(WiFindDimens.navPillRadius))
            .background(if (selected) WiFindPalette.navSelected else Color.Transparent)
            .clickable { onClick(route) }
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Image(
            painter = painter,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = WiFindType.navLabel,
            color = WiFindPalette.ink,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun BottomNavBarHomeSelectedPreview() {
    WiFindTheme {
        BottomNavBar(currentRoute = Routes.HOME, onNavigate = {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun BottomNavBarCompareSelectedPreview() {
    WiFindTheme {
        BottomNavBar(currentRoute = Routes.COMPARE, onNavigate = {})
    }
}
