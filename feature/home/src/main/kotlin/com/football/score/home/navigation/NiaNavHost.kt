package com.football.score.home.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import com.football.common.navigators.MATCHES_ROUTE
import com.football.score.home.ui.NiaAppState
import com.football.score.league.navigation.leagueScreen
import com.football.score.matches.navigation.matchesScreen
import com.football.score.more.navigation.moreScreen
import com.football.score.following.navigation.followingScreen
import com.football.score.league.navigation.leagueDetailScreen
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
    startDestination: String = MATCHES_ROUTE,
    mainController: NavController,matchViewModel: MatchViewModel
) {
    val navController = appState.navController
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        followingScreen(navController)
        matchesScreen(appState.navController, matchViewModel = matchViewModel)
        leagueScreen(appState.navController)
        searchScreen(appState.navController)

        moreScreen()
        matchDetailScreen(navController)
        teamDetailScreen(navController)
        playerDetailScreen(navController)
        leagueDetailScreen(navController)
    }
}

