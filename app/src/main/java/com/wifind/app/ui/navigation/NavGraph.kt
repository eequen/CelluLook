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
 * flow as a nested graph that starts at the location step (mockup page 5)
 * — type -> [flow] -> rate -> confirm — where the back arrow returns one
 * step. The type step is the Reports tab and pushes into the graph; the
 * location step keeps the shell; rate and confirmation are full-screen.
 * Spot detail, settings, and Compare-with-spot are pushed on top.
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
                    // Raw route: the bar hides Reports itself (Home and the
                    // type step only), so the flow's location step must not
                    // arrive here already mapped to the Reports tab.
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
            // Scaffold pads content by the system bars whenever a bar slot is
            // empty (M3); consuming that here keeps the statusBarsPadding /
            // navigationBarsPadding modifiers used by pushed screens (Settings,
            // Compare, reports rate/confirm) from applying a second copy.
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenSpot = { spotId ->
                        // Recommended card opens that spot's detail card on
                        // the Spots tab (mockup page 12 -> page 4); behaves
                        // like tapping the Spots tab (state kept per tab).
                        AppGraph.pendingSpotDetail.value = spotId
                        nav.navigate(Routes.SPOTS) {
                            popUpTo(nav.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAddReport = { nav.navigate(Routes.REPORTS) },
                )
            }
            composable(Routes.SPOTS) {
                SpotsListScreen(
                    // "Add Location" (mockup page 6) enters the flow at its
                    // location step, so the flow graph starts there.
                    onAddReport = { nav.navigate(Routes.REPORTS_FLOW) },
                )
            }
            composable(Routes.COMPARE) {
                CompareScreen()
            }

            // The type step sits outside the flow graph: the Spots "Add
            // Location" path enters the flow directly at its location step,
            // so the graph starts there (mockup page 5) and the Reports tab
            // pushes into it from here.
            composable(Routes.REPORTS) {
                // A new attempt must not inherit the speed result of an
                // abandoned Spots run — only that path skips this step.
                LaunchedEffect(Unit) { AppGraph.pendingSpeedResult.value = null }
                ReportsTypeScreen(onNext = { nav.navigate(Routes.REPORTS_FLOW) })
            }

            // Reports flow (UI_SPEC §5.4–5.6): nested graph so back returns
            // one step and the flow's state can be scoped to the graph entry.
            navigation(startDestination = Routes.REPORTS_LOCATION, route = Routes.REPORTS_FLOW) {
                composable(Routes.REPORTS_LOCATION) { entry ->
                    val flowVm = reportsFlowViewModel(entry, nav)
                    // §9.3: Home's "Add to a report" preselects the spot its
                    // test was run for. Consumed during composition, not in a
                    // LaunchedEffect, so the location step's GPS preselect
                    // already sees the spot chosen on its first pass and
                    // skips — pending wins over GPS (step 8).
                    remember(entry) {
                        AppGraph.pendingReportSpot.value?.also { spot ->
                            flowVm.selectSpot(spot)
                            AppGraph.pendingReportSpot.value = null
                        }
                    }
                    ReportLocationScreen(
                        vm = flowVm,
                        onNext = { nav.navigate(Routes.REPORTS_RATE) },
                    )
                }
                composable(Routes.REPORTS_RATE) { entry ->
                    val flowVm = reportsFlowViewModel(entry, nav)
                    // The Spots results panel hands its run to this step
                    // (mockup page 6 -> 7): consumed on entry, and a run in
                    // progress is never overwritten.
                    remember(entry) {
                        AppGraph.pendingSpeedResult.value?.also { result ->
                            flowVm.seedSpeed(result)
                            AppGraph.pendingSpeedResult.value = null
                        }
                    }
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
