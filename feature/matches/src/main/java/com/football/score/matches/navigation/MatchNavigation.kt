package com.football.score.matches.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToMatchDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.navigateToTeamDetail
import com.football.common.extensions.onBack
import com.football.common.extensions.toStringOrEmpty
import com.football.common.navigators.MATCHES_ROUTE
import com.football.common.navigators.MATCH_DETAIL
import com.football.common.navigators.SEARCH
import com.football.model.navigation.MatchNav
import com.football.score.matches.ui.detail.MatchDetailScreen
import com.football.score.matches.ui.list.MatchViewModel
import com.football.score.matches.ui.list.MatchesScreen
import com.football.score.matches.ui.search.SearchScreen


fun NavController.navigateToMatches(navOptions: NavOptions) = navigate(MATCHES_ROUTE, navOptions)

fun NavGraphBuilder.matchesScreen(navController: NavController,matchViewModel: MatchViewModel) {
    composable(route = MATCHES_ROUTE) {
        MatchesScreen(
            onFixtureClick = navController::navigateToMatchDetail,
            onLeagueClick = navController::navigateToLeagueDetail,
            matchViewModel = matchViewModel
        )
    }
}


fun NavGraphBuilder.matchDetailScreen(navController: NavController) {
    composable(route = MATCH_DETAIL) { backStackEntry ->
        val matchId = backStackEntry.arguments?.getString("matchId").toStringOrEmpty()
        val team1Name = backStackEntry.arguments?.getString("team1Name").toStringOrEmpty()
        val team1Logo = backStackEntry.arguments?.getString("team1Logo").toStringOrEmpty()
        val team2Name = backStackEntry.arguments?.getString("team2Name").toStringOrEmpty()
        val team2Logo = backStackEntry.arguments?.getString("team2Logo").toStringOrEmpty()
        val matchNav =
            MatchNav(matchId, team1Name, team1Logo, team2Name, team2Logo)
        MatchDetailScreen(
            fixture = matchNav,
            onBack = navController::onBack,
            onFlagClick = navController::navigateToTeamDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
            onFixtureClick = navController::navigateToMatchDetail,
            onTeam = navController::navigateToTeamDetail
        )

    }

}

fun NavGraphBuilder.searchScreen(navController: NavController) {
    composable(route = SEARCH) { backStackEntry ->
        backStackEntry.arguments?.getString("type")?.let { type ->
            SearchScreen(
                onBack = navController::onBack,
                type = type,
                onLeagueClick = navController::navigateToLeagueDetail,
                onTeamClick = navController::navigateToTeamDetail,
                onPlayerClick = navController::navigateToPlayerDetail
            )
        }
    }

}


