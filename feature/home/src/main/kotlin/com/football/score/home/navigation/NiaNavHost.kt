package com.football.score.home.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.football.score.home.ui.NiaAppState
import com.football.score.league.navigation.leagueScreen
import com.football.score.matches.navigation.matchesScreen
import com.football.score.more.navigation.moreScreen
import com.football.score.favorites.navigation.favoriteScreen
import com.football.score.league.navigation.leagueDetailScreen
import com.football.score.matches.navigation.MatchRoute
import com.football.score.matches.navigation.matchDetailScreen
import com.football.score.matches.navigation.searchScreen
import com.football.score.matches.ui.list.MatchViewModel
import com.football.score.player.navigation.playerDetailScreen
import com.football.score.teams.navigation.teamDetailScreen

@Composable
fun NiaNavHost(
    appState: NiaAppState,
    onShowSnackbar: suspend (String, String?) -> Boolean,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = appState.navController,
        startDestination = MatchRoute,
        modifier = modifier,
    ) {
        favoriteScreen(appState.navController)
        matchesScreen(appState.navController)
        leagueScreen(appState.navController)
        searchScreen(appState.navController)

        moreScreen()
        matchDetailScreen(appState.navController)
        teamDetailScreen(appState.navController)
        playerDetailScreen(appState.navController)
        leagueDetailScreen(appState.navController)
    }
}

