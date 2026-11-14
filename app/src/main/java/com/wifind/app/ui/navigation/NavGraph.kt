package com.wifind.app.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wifind.app.di.AppGraph
import com.wifind.app.ui.components.AppHeader
import com.wifind.app.ui.components.BottomNavBar
import com.wifind.app.ui.screens.compare.CompareScreen
import com.wifind.app.ui.screens.home.HomeScreen
import com.wifind.app.ui.screens.reports.ReportConfirmScreen
import com.wifind.app.ui.screens.reports.ReportLocationScreen
import com.wifind.app.ui.screens.reports.ReportRateScreen
import com.wifind.app.ui.screens.reports.ReportsTypeScreen
import com.wifind.app.ui.screens.settings.SettingsScreen
import com.wifind.app.ui.screens.spots.SpotDetailScreen
import com.wifind.app.ui.screens.spots.SpotsListScreen
import com.wifind.app.ui.viewmodel.ReportViewModel

/**
 * Navigation shell (UI_SPEC §6): AppHeader on top, BottomNavBar at the
 * bottom, four tab destinations with state kept per tab, and the reports
 * flow as a nested graph — type -> location -> rate -> confirm — where the
 * back arrow returns one step. The location step keeps the shell; rate and
 * confirmation are full-screen. Spot detail, settings, and Compare-with-spot
 * are pushed on top.
 */
@Composable
fun WiFindNavGraph() {
    val nav = rememberNavController()
    val currentRoute = nav.currentBackStackEntryAsState().value?.destination?.route
    val onShell = currentRoute in Routes.SHELL

    Scaffold(
        topBar = {
            if (onShell) {
                AppHeader(onSettingsClick = { nav.navigate(Routes.SETTINGS) })
            }
        },
        bottomBar = {
            if (onShell) {
                BottomNavBar(
                    currentRoute = Routes.tabOf(currentRoute),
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
            // Scaffold pads content by the system bars whenever a bar slot is
            // empty (M3); consuming that here keeps the statusBarsPadding /
            // navigationBarsPadding modifiers used by pushed screens (Settings,
            // Compare, reports rate/confirm) from applying a second copy.
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenSpot = { nav.navigate(Routes.compare(it)) },
                    onAddReport = { nav.navigate(Routes.REPORTS) },
                )
            }
            composable(Routes.SPOTS) {
                SpotsListScreen(
                    onOpenSpot = { nav.navigate(Routes.compare(it)) },
                )
            }
            composable(Routes.COMPARE) {
                CompareScreen()
            }

            // Reports flow (UI_SPEC §5.4–5.6): nested graph so back returns
            // one step and the flow's state can be scoped to the graph entry.
            navigation(startDestination = Routes.REPORTS, route = Routes.REPORTS_FLOW) {
                composable(Routes.REPORTS) { entry ->
                    val flowVm = reportsFlowViewModel(entry, nav)
                    // §9.3: Home's "Add to a report" preselects the spot the
                    // test was run for; consumed once, then cleared.
                    LaunchedEffect(Unit) {
                        AppGraph.pendingReportSpot.value?.let { spot ->
                            flowVm.selectSpot(spot)
                            AppGraph.pendingReportSpot.value = null
                        }
                    }
                    ReportsTypeScreen(onNext = { nav.navigate(Routes.REPORTS_LOCATION) })
                }
                composable(Routes.REPORTS_LOCATION) { entry ->
                    val flowVm = reportsFlowViewModel(entry, nav)
                    ReportLocationScreen(
                        vm = flowVm,
                        onNext = { nav.navigate(Routes.REPORTS_RATE) },
                    )
                }
                composable(Routes.REPORTS_RATE) { entry ->
                    val flowVm = reportsFlowViewModel(entry, nav)
                    ReportRateScreen(
                        vm = flowVm,
                        onBack = { nav.popBackStack() },
                        onNext = { nav.navigate(Routes.REPORTS_CONFIRM) },
                    )
                }
                composable(Routes.REPORTS_CONFIRM) { entry ->
                    val flowVm = reportsFlowViewModel(entry, nav)
                    val submission by flowVm.submission.collectAsStateWithLifecycle()
                    ReportConfirmScreen(
                        queued = submission == ReportViewModel.ReportSubmissionState.Queued,
                        onHome = {
                            flowVm.reset()
                            nav.navigate(Routes.HOME) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            }

            composable(
                Routes.SPOT_DETAIL,
                arguments = listOf(navArgument("spotId") { type = NavType.StringType }),
            ) {
                val id = it.arguments?.getString("spotId").orEmpty()
                SpotDetailScreen(
                    spotId = id,
                    onBack = { nav.popBackStack() },
                    onAddReport = { nav.navigate(Routes.REPORTS) },
                    onCompare = { nav.navigate(Routes.compare(id)) },
                )
            }
            composable(
                Routes.COMPARE_SPOT,
                arguments = listOf(navArgument("spotId") { type = NavType.StringType }),
            ) {
                val id = it.arguments?.getString("spotId").orEmpty()
                CompareScreen(initialSpotId = id, onBack = { nav.popBackStack() })
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(onBack = { nav.popBackStack() })
            }
        }
    }
}

/**
 * [ReportViewModel] scoped to the nested `reports_flow` graph entry, so the
 * selected spot and ratings survive step transitions and back navigation
 * (UI_SPEC §6) and are dropped with the flow's back stack entry. Keyed on
 * the calling step's [entry] so the lookup re-runs as steps change.
 */
@Composable
private fun reportsFlowViewModel(entry: NavBackStackEntry, nav: NavHostController): ReportViewModel {
    val graphEntry = remember(entry) { nav.getBackStackEntry(Routes.REPORTS_FLOW) }
    return viewModel(
        viewModelStoreOwner = graphEntry,
        initializer = {
            ReportViewModel(
                tester = AppGraph.connectionTester,
                manualInput = AppGraph.manualNetworkInput,
                reportRepository = AppGraph.reportRepository,
            )
        },
    )
}
