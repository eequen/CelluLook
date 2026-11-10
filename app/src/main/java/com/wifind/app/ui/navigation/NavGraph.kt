package com.wifind.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wifind.app.ui.components.AppHeader
import com.wifind.app.ui.components.BottomNavBar
import com.wifind.app.ui.screens.compare.CompareScreen
import com.wifind.app.ui.screens.home.HomeScreen
import com.wifind.app.ui.screens.report.ReportScreen
import com.wifind.app.ui.screens.reports.ReportsScreen
import com.wifind.app.ui.screens.settings.SettingsScreen
import com.wifind.app.ui.screens.spots.SpotDetailScreen
import com.wifind.app.ui.screens.spots.SpotsListScreen

/**
 * Navigation shell (build order step 1, UI_SPEC §10): AppHeader on top,
 * BottomNavBar at the bottom, four tab destinations with state kept per tab.
 * Spot detail, the report form, and Compare-with-spot are pushed on top.
 */
@Composable
fun WiFindNavGraph() {
    val nav = rememberNavController()
    val currentRoute = nav.currentBackStackEntryAsState().value?.destination?.route
    val onTab = currentRoute in Routes.TABS

    Scaffold(
        topBar = {
            if (onTab) {
                AppHeader(onSettingsClick = { nav.navigate(Routes.SETTINGS) })
            }
        },
        bottomBar = {
            if (onTab) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        nav.navigate(route) {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenSpot = { nav.navigate(Routes.compare(it)) },
                    // TODO (step 6): run the speed test; §9.2 results sheet afterwards.
                    onTestConnection = {},
                )
            }
            composable(Routes.SPOTS) {
                SpotsListScreen(
                    onOpenSpot = { nav.navigate(Routes.compare(it)) },
                )
            }
            composable(Routes.COMPARE) {
                // Step 4 (UI_SPEC §10): comparison table and info cards.
            }
            composable(Routes.REPORTS) {
                ReportsScreen()
            }
            composable(
                Routes.SPOT_DETAIL,
                arguments = listOf(navArgument("spotId") { type = NavType.StringType }),
            ) {
                val id = it.arguments?.getString("spotId").orEmpty()
                SpotDetailScreen(
                    spotId = id,
                    onBack = { nav.popBackStack() },
                    onAddReport = { nav.navigate(Routes.report(id)) },
                    onCompare = { nav.navigate(Routes.compare(id)) },
                )
            }
            composable(
                Routes.REPORT,
                arguments = listOf(navArgument("spotId") { type = NavType.StringType }),
            ) {
                val id = it.arguments?.getString("spotId").orEmpty()
                ReportScreen(spotId = id, onDone = { nav.popBackStack() })
            }
            composable(
                Routes.COMPARE_SPOT,
                arguments = listOf(navArgument("spotId") { type = NavType.StringType }),
            ) {
                val id = it.arguments?.getString("spotId").orEmpty()
                CompareScreen(spotId = id, onBack = { nav.popBackStack() })
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(onBack = { nav.popBackStack() })
            }
        }
    }
}
