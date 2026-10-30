package com.football.score.app.ui

import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.util.trace
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.navOptions
import com.football.data.util.NetworkMonitor
import com.football.score.app.navigation.TopLevelDestination
import com.football.score.favorites.navigation.navigateToFavorite
import com.football.score.league.navigation.navigateToLeague
import com.football.score.matches.navigation.navigateToMatches
import com.football.score.more.navigation.navigateToMore
import com.football.score.news.navigation.navigateToNews
import com.football.score.video.navigation.navigateToVideoHub
import com.football.ui.TrackDisposableJank
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Composable
fun rememberNiaAppState(
    windowSizeClass: WindowSizeClass,
    networkMonitor: NetworkMonitor,
    navController: NavHostController,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    isDarkTheme: Boolean
): NiaAppState {

    NavigationTrackingSideEffect(navController)
    return remember(
        navController,
        coroutineScope,
        windowSizeClass,
        networkMonitor,
    ) {
        NiaAppState(
            navController,
            coroutineScope,
            windowSizeClass,
            networkMonitor,
            isDarkTheme = isDarkTheme
        )
    }
}

@Stable
class NiaAppState(
    val navController: NavHostController,
    val coroutineScope: CoroutineScope,
    val windowSizeClass: WindowSizeClass,
    val networkMonitor: NetworkMonitor,
    val isDarkTheme: Boolean
) {
    private val previousDestination = mutableStateOf<NavDestination?>(null)

    val currentDestination: NavDestination?
        @Composable get() {
            // Collect the currentBackStackEntryFlow as a state
            val currentEntry = navController.currentBackStackEntryFlow
                .collectAsStateWithLifecycle(initialValue = null)

            // Fallback to previousDestination if currentEntry is null
            return currentEntry.value?.destination.also { destination ->
                if (destination != null) {
                    previousDestination.value = destination
                }
            } ?: previousDestination.value
        }


    val currentTopLevelDestination: TopLevelDestination?
        @Composable get() {
            return TopLevelDestination.entries.firstOrNull { topLevelDestination ->
                currentDestination?.hasRoute(route = topLevelDestination.baseRoute) == true
            }
        }


    val shouldShowBottomBar: Boolean
        get() = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact

    val isOffline = networkMonitor.isOnline
        .map(Boolean::not)
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    /**
     * Map of top level destinations to be used in the TopBar, BottomBar and NavRail. The key is the
     * route.
     */
    val topLevelDestinations: List<TopLevelDestination> = TopLevelDestination.entries


    /**
     * UI logic for navigating to a top level destination in the app. Top level destinations have
     * only one copy of the destination of the back stack, and save and restore state whenever you
     * navigate to and from it.
     *
     * @param topLevelDestination: The destination the app needs to navigate to.
     */
    fun navigateToTopLevelDestination(topLevelDestination: TopLevelDestination) {
        trace("Navigation: ${topLevelDestination.name}") {
            val topLevelNavOptions = navOptions {
                // Pop up to the start destination of the graph to
                // avoid building up a large stack of destinations
                // on the back stack as users select items
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                // Avoid multiple copies of the same destination when
                // reselecting the same item
                launchSingleTop = true
                // Restore state when reselecting a previously selected item
                restoreState = true
            }

            when (topLevelDestination) {
                TopLevelDestination.MATCHES -> navController.navigateToMatches(topLevelNavOptions)
                TopLevelDestination.NEWS -> navController.navigateToNews(topLevelNavOptions)
                TopLevelDestination.LEAGUES -> navController.navigateToLeague(topLevelNavOptions)
                TopLevelDestination.FAVORITE -> navController.navigateToFavorite(topLevelNavOptions)
                TopLevelDestination.MORE -> navController.navigateToMore(topLevelNavOptions)
            }
        }

    }

    fun navigateToMore() {
        navController.navigateToMore(navOptions {
            launchSingleTop = true
        })
    }

    @Deprecated("Renamed to navigateToMore", ReplaceWith("navigateToMore()"))
    fun navigateToSettings() = navigateToMore()

    fun navigateToNews() {
        navController.navigateToNews(navOptions {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        })
    }

    fun popupBackStack(topLevelDestination: TopLevelDestination) {
        // By class, not qualifiedName: R8 renames route classes in release builds.
        navController.popBackStack(topLevelDestination.baseRoute, inclusive = false)
    }

}

/**
 * Stores information about navigation events to be used with JankStats
 */
@Composable
private fun NavigationTrackingSideEffect(navController: NavHostController) {
    TrackDisposableJank(navController) { metricsHolder ->
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            metricsHolder.state?.putState("Navigation", destination.route.toString())
        }

        navController.addOnDestinationChangedListener(listener)

        onDispose {
            navController.removeOnDestinationChangedListener(listener)
        }
    }
}
