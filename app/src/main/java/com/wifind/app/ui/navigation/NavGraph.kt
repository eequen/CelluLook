package com.wifind.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wifind.app.ui.screens.compare.CompareScreen
import com.wifind.app.ui.screens.report.ReportScreen
import com.wifind.app.ui.screens.spots.SpotDetailScreen
import com.wifind.app.ui.screens.spots.SpotsListScreen

/** Day 4–5 navigation: list → detail → report / carrier comparison. */
@Composable
fun WiFindNavGraph() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.SPOTS) {
        composable(Routes.SPOTS) {
            SpotsListScreen(
                onOpenSpot = { nav.navigate(Routes.detail(it)) },
                onAddReport = { nav.navigate(Routes.report(it)) }
            )
        }
        composable(
            Routes.SPOT_DETAIL,
            arguments = listOf(navArgument("spotId") { type = NavType.StringType })
        ) {
            val id = it.arguments?.getString("spotId").orEmpty()
            SpotDetailScreen(
                spotId = id,
                onBack = { nav.popBackStack() },
                onAddReport = { nav.navigate(Routes.report(id)) },
                onCompare = { nav.navigate(Routes.compare(id)) }
            )
        }
        composable(
            Routes.REPORT,
            arguments = listOf(navArgument("spotId") { type = NavType.StringType })
        ) {
            val id = it.arguments?.getString("spotId").orEmpty()
            ReportScreen(spotId = id, onDone = { nav.popBackStack() })
        }
        composable(
            Routes.COMPARE,
            arguments = listOf(navArgument("spotId") { type = NavType.StringType })
        ) {
            val id = it.arguments?.getString("spotId").orEmpty()
            CompareScreen(spotId = id, onBack = { nav.popBackStack() })
        }
    }
}
