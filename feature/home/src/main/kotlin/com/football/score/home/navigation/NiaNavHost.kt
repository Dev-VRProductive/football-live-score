package com.football.score.home.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToMatchDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.navigateToSearch
import com.football.common.extensions.navigateToTeamDetail
import com.football.common.extensions.navigateToWebPage
import com.football.common.extensions.onBack
import com.football.score.favorites.navigation.favoriteScreen
import com.football.score.home.ui.NiaAppState
import com.football.score.league.navigation.leagueDetailScreen
import com.football.score.league.navigation.leagueScreen
import com.football.score.matches.navigation.MatchRoute
import com.football.score.matches.navigation.matchDetailScreen
import com.football.score.matches.navigation.matchesScreen
import com.football.score.matches.navigation.searchScreen
import com.football.score.more.navigation.moreScreen
import com.football.score.player.navigation.playerDetailScreen
import com.football.score.teams.navigation.teamDetailScreen

@Composable
fun NiaNavHost(
    appState: NiaAppState,
    onShowSnackbar: suspend (String, String?) -> Boolean,
    mainNavHostController: NavHostController,
    modifier: Modifier = Modifier,
    matchDateChange: String,
    currentMatchDate: (String) -> Unit
) {
    val navController = appState.navController
    NavHost(
        navController = navController,
        startDestination = MatchRoute,
        modifier = modifier,
    ) {

        favoriteScreen(
            onLeagueClick = navController::navigateToLeagueDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
            onTeamClick = navController::navigateToTeamDetail
        )
        matchesScreen(
            onFixtureClick = navController::navigateToMatchDetail,
            onLeagueClick = navController::navigateToLeagueDetail,
            matchDate = matchDateChange,
            currentMatchDate = currentMatchDate
        )
        leagueScreen(navController::navigateToLeagueDetail)
        searchScreen(
            onBack = navController::onBack,
            onLeagueClick = navController::navigateToLeagueDetail,
            onTeamClick = navController::navigateToTeamDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
            onFixtureClick = navController::navigateToMatchDetail
        )
        moreScreen(onWebPage = mainNavHostController::navigateToWebPage)
        matchDetailScreen(
            onBack = navController::onBack,
            onFlagClick = navController::navigateToTeamDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
            onFixtureClick = navController::navigateToMatchDetail,
            onTeam = navController::navigateToTeamDetail
        )
        teamDetailScreen(
            onBack = navController::onBack,
            onFixtureClick = navController::navigateToMatchDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
            onLeagueClick = navController::navigateToLeagueDetail,
            onTeamSearch = navController::navigateToSearch,
            onTeamClick = navController::navigateToTeamDetail
        )
        playerDetailScreen(
            onBack = navController::onBack,
            onPlayerClick = navController::navigateToPlayerDetail,
            onLeagueClick = navController::navigateToLeagueDetail
        )
        leagueDetailScreen(
            onBack = navController::onBack,
            onPlayerClick = navController::navigateToPlayerDetail,
            onFixtureClick = navController::navigateToMatchDetail,
            onTeamClick = navController::navigateToTeamDetail
        )

    }
}

