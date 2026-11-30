package com.wifind.app.ui.navigation

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.device.NetworkMonitor
import com.wifind.app.ui.components.AppHeader
import com.wifind.app.ui.components.BottomNavBar
import com.wifind.app.ui.screens.auth.LandingScreen
import com.wifind.app.ui.screens.auth.NameFormScreen
import com.wifind.app.ui.screens.compare.CompareScreen
import com.wifind.app.ui.screens.home.AllSpotsScreen
import com.wifind.app.ui.screens.home.HomeScreen
import com.wifind.app.ui.screens.profile.AboutScreen
import com.wifind.app.ui.screens.profile.HistoryScreen
import com.wifind.app.ui.screens.profile.ProfileScreen
import com.wifind.app.ui.screens.profile.SettingsInProfileScreen
import com.wifind.app.ui.screens.rate.RateScreen
import com.wifind.app.ui.screens.rate.RateSuccessScreen
import com.wifind.app.ui.screens.spots.SpotsScreen
import com.wifind.app.ui.state.SharedState
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.FirebaseAuthHelper
import com.wifind.app.util.SessionPrefs
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun WiFindNavGraph() {
    val nav = rememberNavController()
    val currentRoute = nav.currentBackStackEntryAsState().value?.destination?.route
    val onTab = currentRoute in Routes.TABS
    val showBar = currentRoute in Routes.WITH_NAV_BAR
    val isAuthScreen = currentRoute in setOf(Routes.LANDING, Routes.NAME_FORM)
    // Set by the Spots screen. Hides the header and bottom bar while the map is full screen.
    var mapFullScreen by remember { mutableStateOf(false) }
    val hideBars = mapFullScreen && currentRoute == Routes.SPOTS

    val context = LocalContext.current
    val transportFlow = remember { NetworkMonitor(context.applicationContext).transportFlow() }
    val transport by transportFlow.collectAsState(initial = Transport.UNKNOWN)

    // Show the landing screen only if the student has not chosen yet.
    // A Google user, or a guest who already tapped "Continue as guest", skips it.
    val startRoute = remember {
        val user = FirebaseAuth.getInstance().currentUser
        val done = user != null && (!user.isAnonymous || SessionPrefs.isGuestChosen(context))
        if (done) Routes.HOME else Routes.LANDING
    }
    // The header and bottom bar change their layout only AFTER the old page has faded out.
    // Doing it earlier made the page jump (and re-layout every frame) while it was still visible.
    var barShown by remember { mutableStateOf(startRoute in Routes.WITH_NAV_BAR) }
    var headerIsTab by remember { mutableStateOf(startRoute in Routes.TABS) }
    var authShown by remember { mutableStateOf(startRoute == Routes.LANDING || startRoute == Routes.NAME_FORM) }
    LaunchedEffect(showBar, onTab, isAuthScreen) {
        delay(FADE_OUT_MS.toLong())
        barShown = showBar
        headerIsTab = onTab
        authShown = isAuthScreen
    }
    // Only the full screen map animates the bars. Route changes are instant (the page is invisible then).
    val barMs = if (currentRoute == Routes.SPOTS) FADE_MS else 0

    val scope = rememberCoroutineScope()
    var signInPending by remember { mutableStateOf(false) }
    var guestPending by remember { mutableStateOf(false) }
    // True while the current user is a guest (anonymous account). Kept in sync with Firebase.
    var isGuest by remember {
        mutableStateOf(FirebaseAuth.getInstance().currentUser?.isAnonymous ?: true)
    }
    DisposableEffect(Unit) {
        val auth = FirebaseAuth.getInstance()
        val listener = FirebaseAuth.IdTokenListener { a ->
            isGuest = a.currentUser?.isAnonymous ?: true
        }
        auth.addIdTokenListener(listener)
        onDispose { auth.removeIdTokenListener(listener) }
    }
    // Name from the Google account, used to pre-fill the name form
    var prefillFirstName by remember { mutableStateOf("") }
    var prefillLastName by remember { mutableStateOf("") }

    // Google Sign-In: launch the consent screen, then link the credential to
    // the current anonymous uid so ratings history is preserved.
    val signInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        signInPending = false
        if (result.resultCode == Activity.RESULT_OK) {
            scope.launch {
                val user = WiFindRepository.completeGoogleSignIn(result.data)
                if (user != null) {
                    SessionPrefs.setGuestChosen(context, false)
                    isGuest = false
                    // Signed in from the landing screen, or from inside the app (Spots or Profile)?
                    val fromLanding = nav.currentDestination?.route == Routes.LANDING
                    val savedName = WiFindRepository.getUserName(user.uid)
                    if (!savedName.isNullOrBlank()) {
                        // Returning user: the name is already saved.
                        // From the landing screen go to Home; otherwise stay on the current screen.
                        if (fromLanding) {
                            nav.navigate(Routes.HOME) {
                                popUpTo(Routes.LANDING) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    } else {
                        // First time: split the Google name into first and last name
                        // and let the student confirm or fix it.
                        val parts = user.displayName.orEmpty().trim()
                            .split(Regex("\\s+")).filter { it.isNotBlank() }
                        prefillFirstName = (if (parts.size > 1) parts.dropLast(1).joinToString(" ")
                        else parts.firstOrNull().orEmpty()).take(15)
                        prefillLastName = (if (parts.size > 1) parts.last() else "").take(14)
                        nav.navigate(Routes.NAME_FORM) {
                            popUpTo(Routes.LANDING) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            }
        }
    }

    // The app can be killed while the name form is open. A Google user without a saved
    // name goes back to the form. If the check fails (offline) we do nothing.
    LaunchedEffect(Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        if (startRoute == Routes.HOME && user != null && !user.isAnonymous) {
            val profile = WiFindRepository.getUserProfile(user.uid)
            if (profile != null && profile.displayName.isBlank()) {
                val parts = user.displayName.orEmpty().trim()
                    .split(Regex("\\s+")).filter { it.isNotBlank() }
                prefillFirstName = (if (parts.size > 1) parts.dropLast(1).joinToString(" ")
                else parts.firstOrNull().orEmpty()).take(15)
                prefillLastName = (if (parts.size > 1) parts.last() else "").take(14)
                nav.navigate(Routes.NAME_FORM) {
                    popUpTo(Routes.HOME) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    // Opens the Google account picker (used by Landing, Spots and Profile)
    val startGoogleSignIn: () -> Unit = {
        val intent = WiFindRepository.googleSignInIntent()
        if (intent != null) {
            signInPending = true
            signInLauncher.launch(intent)
        }
    }

    Scaffold(
        containerColor = WiFindPalette.surface,
        topBar = {
            AnimatedVisibility(
                visible = !authShown && !hideBars,
                enter = expandVertically(tween(barMs)) + fadeIn(tween(barMs)),
                exit = shrinkVertically(tween(barMs)) + fadeOut(tween(barMs)),
            ) {
                Column(Modifier.background(WiFindPalette.surface)) {
                    if (headerIsTab) {
                        AppHeader()
                    } else {
                        Spacer(Modifier.statusBarsPadding())
                    }
                    if (transport == Transport.OFFLINE && barShown) OfflineBanner()
                }
            }
        },
        bottomBar = {
            // Slides only for the full screen map; for route changes it switches while the page is hidden
            AnimatedVisibility(
                visible = barShown && !authShown && !hideBars,
                enter = slideInVertically(tween(barMs)) { it } + fadeIn(tween(barMs)),
                exit = slideOutVertically(tween(barMs)) { it } + fadeOut(tween(barMs)),
            ) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route -> nav.openTab(route) },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = startRoute,
            modifier = Modifier.padding(padding).clipToBounds(),
            // Fade-through: the old page fades out fast, then the new page fades in (no overlap)
            enterTransition = { fadeIn(tween(FADE_MS, delayMillis = FADE_OUT_MS)) },
            exitTransition = { fadeOut(tween(FADE_OUT_MS)) },
            popEnterTransition = { fadeIn(tween(FADE_MS, delayMillis = FADE_OUT_MS)) },
            popExitTransition = { fadeOut(tween(FADE_OUT_MS)) },
        ) {
            // Auth flow
            composable(Routes.LANDING) {
                LandingScreen(
                    onGoogleSignIn = startGoogleSignIn,
                    googleSignInPending = signInPending,
                    guestPending = guestPending,
                    onGuest = {
                        // Guest = anonymous Firebase account. Can browse, cannot rate.
                        guestPending = true
                        scope.launch {
                            val ok = WiFindRepository.continueAsGuest()
                            guestPending = false
                            if (ok) {
                                SessionPrefs.setGuestChosen(context, true)
                                nav.navigate(Routes.HOME) {
                                    popUpTo(Routes.LANDING) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    },
                )
            }
            composable(Routes.NAME_FORM) {
                NameFormScreen(
                    initialFirstName = prefillFirstName,
                    initialLastName = prefillLastName,
                    onSave = { firstName, lastName ->
                        // Saved as first + last name, and "First Last" as the display name
                        scope.launch {
                            val uid = FirebaseAuthHelper.currentUid()
                            if (!uid.isNullOrBlank()) {
                                WiFindRepository.saveUserName(uid, firstName, lastName)
                            }
                        }
                        nav.navigate(Routes.HOME) {
                            popUpTo(Routes.NAME_FORM) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onBack = {
                        // Cancel: sign out so the student can choose again on the landing screen
                        scope.launch { WiFindRepository.signOut() }
                        nav.navigate(Routes.LANDING) {
                            popUpTo(Routes.NAME_FORM) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }

            // Main tabs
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
                    isGuest = isGuest,
                    onSignIn = startGoogleSignIn,
                    onFullScreenChange = { mapFullScreen = it },
                )
            }
            composable(Routes.COMPARE) {
                CompareScreen()
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onHistoryClick = { nav.navigate(Routes.HISTORY) },
                    onPermissionsClick = { nav.navigate(Routes.SETTINGS_IN_PROFILE) },
                    onAboutClick = { nav.navigate(Routes.ABOUT) },
                    isGuest = isGuest,
                    onSignIn = startGoogleSignIn,
                    onLogoutClick = {
                        // Sign out first, then go to the landing screen and clear the whole back stack
                        scope.launch {
                            WiFindRepository.signOut()
                            SessionPrefs.setGuestChosen(context, false)
                            nav.navigate(Routes.LANDING) {
                                popUpTo(nav.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }
            composable(
                Routes.HISTORY,
                enterTransition = { slideIn() },
                popExitTransition = { slideOut() },
            ) {
                HistoryScreen(onBack = { nav.popBackStack() })
            }
            composable(
                Routes.SETTINGS_IN_PROFILE,
                enterTransition = { slideIn() },
                popExitTransition = { slideOut() },
            ) {
                SettingsInProfileScreen(onBack = { nav.popBackStack() })
            }
            composable(
                Routes.ABOUT,
                enterTransition = { slideIn() },
                popExitTransition = { slideOut() },
            ) {
                AboutScreen(onBack = { nav.popBackStack() })
            }
            composable(
                Routes.RATE,
                enterTransition = { slideIn() },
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
                enterTransition = { fadeIn(tween(SLIDE_MS, delayMillis = FADE_OUT_MS)) + scaleIn(tween(SLIDE_MS, delayMillis = FADE_OUT_MS), initialScale = 0.96f) },
            ) { entry ->
                val isNew = entry.arguments?.getBoolean("isNew") ?: false
                RateSuccessScreen(
                    isNewSpot = isNew,
                    onDone = {
                        // Redirect to Spots tab showing "Test my connection" card
                        nav.navigate(Routes.SPOTS) {
                            popUpTo(Routes.SPOTS) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                )
            }
        }
    }
}

private const val FADE_MS = 220
private const val FADE_OUT_MS = 90
private const val SLIDE_MS = 300
private const val SLIDE_DIVISOR = 14

private fun AnimatedContentTransitionScope<NavBackStackEntry>.slideIn(): EnterTransition =
    // Small nudge + fade (after the old page is gone), not a full-width slide that overlaps the old page
    fadeIn(tween(FADE_MS, delayMillis = FADE_OUT_MS)) +
        slideInHorizontally(tween(FADE_MS, delayMillis = FADE_OUT_MS)) { it / SLIDE_DIVISOR }

private fun AnimatedContentTransitionScope<NavBackStackEntry>.slideOut(): ExitTransition =
    fadeOut(tween(FADE_OUT_MS)) + slideOutHorizontally(tween(FADE_OUT_MS)) { it / SLIDE_DIVISOR }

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