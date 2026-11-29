package com.wifind.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wifind.app.data.model.Transport
import com.wifind.app.device.NetworkMonitor
import com.wifind.app.ui.components.AppHeader
import com.wifind.app.ui.components.BottomNavBar
import com.wifind.app.ui.screens.compare.CompareScreen
import com.wifind.app.ui.screens.home.AllSpotsScreen
import com.wifind.app.ui.screens.home.HomeScreen
import com.wifind.app.ui.screens.rate.RateScreen
import com.wifind.app.ui.screens.rate.RateSuccessScreen
import com.wifind.app.ui.screens.settings.SettingsScreen
import com.wifind.app.ui.screens.spots.SpotsScreen
import com.wifind.app.ui.state.SharedState
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

@Composable
fun WiFindNavGraph() {
    val nav = rememberNavController()
    val currentRoute = nav.currentBackStackEntryAsState().value?.destination?.route
    val onTab = currentRoute in Routes.TABS
    val showBar = currentRoute in Routes.WITH_NAV_BAR

    val context = LocalContext.current
    val transportFlow = remember { NetworkMonitor(context.applicationContext).transportFlow() }
    val transport by transportFlow.collectAsState(initial = Transport.UNKNOWN)

    Scaffold(
        containerColor = WiFindPalette.surface,
        topBar = {
            Column(Modifier.background(WiFindPalette.surface)) {
                if (onTab) {
                    AppHeader(onSettingsClick = { nav.navigate(Routes.SETTINGS) })
                } else {
                    Spacer(Modifier.statusBarsPadding())
                }
                if (transport == Transport.OFFLINE && showBar) OfflineBanner()
            }
        },
        bottomBar = {
            if (showBar) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route -> nav.openTab(route) },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding).clipToBounds(),
            enterTransition = { fadeIn(tween(FADE_MS)) },
            exitTransition = { fadeOut(tween(FADE_MS)) },
            popEnterTransition = { fadeIn(tween(FADE_MS)) },
            popExitTransition = { fadeOut(tween(FADE_MS)) },
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onViewAll = { nav.navigate(Routes.ALL_SPOTS) },
                    onSpotClick = { id -> nav.openSpotOnMap(id) },
                    onGoToSpots = { nav.openTab(Routes.SPOTS) },
                )
            }
            composable(
                Routes.ALL_SPOTS,
                enterTransition = { slideIn() },
                exitTransition = { fadeOut(tween(FADE_MS)) },
                popEnterTransition = { fadeIn(tween(FADE_MS)) },
                popExitTransition = { slideOut() },
            ) {
                AllSpotsScreen(
                    onBack = { nav.popBackStack() },
                    onSpotClick = { id -> nav.openSpotOnMap(id) },
                )
            }
            composable(Routes.SPOTS) {
                SpotsScreen(
                    onAddLocation = { nav.navigate(Routes.RATE) },
                    onCompareSpot = { id -> nav.openCompareFor(id) },
                )
            }
            composable(Routes.COMPARE) {
                CompareScreen()
            }
            composable(
                Routes.RATE,
                enterTransition = { slideIn() },
                exitTransition = { fadeOut(tween(FADE_MS)) },
                popEnterTransition = { fadeIn(tween(FADE_MS)) },
                popExitTransition = { slideOut() },
            ) {
                RateScreen(
                    onBack = { nav.popBackStack() },
                    onSubmitted = { isNew ->
                        nav.navigate(Routes.rateSuccess(isNew)) {
                            popUpTo(Routes.RATE) { inclusive = true }
                        }
                    },
                )
            }
            composable(
                Routes.RATE_SUCCESS,
                arguments = listOf(navArgument("isNew") { type = NavType.BoolType }),
                enterTransition = { fadeIn(tween(SLIDE_MS)) + scaleIn(tween(SLIDE_MS), initialScale = 0.96f) },
                exitTransition = { fadeOut(tween(FADE_MS)) },
            ) { entry ->
                val isNew = entry.arguments?.getBoolean("isNew") ?: false
                RateSuccessScreen(
                    isNewSpot = isNew,
                    onDone = {
                        nav.navigate(Routes.SPOTS) {
                            popUpTo(Routes.SPOTS) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(
                Routes.SETTINGS,
                enterTransition = { slideIn() },
                exitTransition = { fadeOut(tween(FADE_MS)) },
                popEnterTransition = { fadeIn(tween(FADE_MS)) },
                popExitTransition = { slideOut() },
            ) {
                SettingsScreen(onBack = { nav.popBackStack() })
            }
        }
    }
}

private const val FADE_MS = 220
private const val SLIDE_MS = 300

private fun AnimatedContentTransitionScope<NavBackStackEntry>.slideIn(): EnterTransition =
    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(SLIDE_MS)) + fadeIn(tween(SLIDE_MS))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.slideOut(): ExitTransition =
    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(SLIDE_MS)) + fadeOut(tween(SLIDE_MS))

private fun NavHostController.openTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.openSpotOnMap(spotId: String) {
    SharedState.spotsFocusId.value = spotId
    openTab(Routes.SPOTS)
}

private fun NavHostController.openCompareFor(spotId: String) {
    SharedState.compareSpotId.value = spotId
    openTab(Routes.COMPARE)
}

@Composable
private fun OfflineBanner() {
    Text(
        text = "You're offline. Showing saved results.",
        style = WiFindType.cardSubtitle,
        color = WiFindPalette.onNavy,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(WiFindPalette.navyDark)
            .padding(vertical = 6.dp),
    )
}