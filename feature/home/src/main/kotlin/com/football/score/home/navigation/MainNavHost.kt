package com.football.score.home.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.football.common.navigators.HOME
import com.football.common.navigators.TEAM_ONBOARDING
import com.football.score.home.ui.NiaApp
import com.football.score.home.ui.NiaAppState


@Composable
fun MainNiaNavHost(
    appState: NiaAppState,
    onShowSnackbar: suspend (String, String?) -> Boolean,
    modifier: Modifier = Modifier,
    startDestination: String = TEAM_ONBOARDING,
    mainController: NavController
) {
    val navController = appState.navController
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(HOME) {
            NiaApp(
                networkMonitor = appState.networkMonitor,
                windowSizeClass = appState.windowSizeClass,
                navController = navController
            )

        }
        teamOnboarding(navController)
        leagueOnboarding(navController)
        playerOnboarding(navController)



    }
}