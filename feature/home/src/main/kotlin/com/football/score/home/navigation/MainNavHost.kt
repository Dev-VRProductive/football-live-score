package com.football.score.home.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.football.common.navigators.HOME
import com.football.score.home.ui.NiaApp
import com.football.score.home.ui.NiaAppState


@Composable
fun MainNiaNavHost(
    isDarkMode: Boolean,
    appState: NiaAppState,
    onShowSnackbar: suspend (String, String?) -> Boolean,
    modifier: Modifier = Modifier,
    startDestination: String = HOME,
    mainController: NavController,
) {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = modifier,
        ) {

            composable(HOME) {
                NiaApp(appState = appState, isDarkMode = isDarkMode)
            }
            teamOnboarding(navController)
            leagueOnboarding(navController)
            playerOnboarding(navController)




    }
}