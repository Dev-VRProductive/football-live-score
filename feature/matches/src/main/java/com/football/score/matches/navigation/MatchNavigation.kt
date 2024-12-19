package com.football.score.matches.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.common.extensions.fromJson
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToMatchDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.navigateToTeamDetail
import com.football.common.extensions.onBack
import com.football.common.navigators.*
import com.football.common.navigators.MATCHES_ROUTE
import com.football.model.Fixtures
import com.football.score.matches.ui.detail.MatchDetailScreen
import com.football.score.matches.ui.list.MatchesScreen
import com.football.score.matches.ui.search.SearchScreen


fun NavController.navigateToMatches(navOptions: NavOptions) = navigate(MATCHES_ROUTE, navOptions)

fun NavGraphBuilder.matchesScreen(navController: NavController) {
    composable(route = MATCHES_ROUTE) {
        MatchesScreen(onFixtureClick = navController::navigateToMatchDetail, onLeagueClick = navController::navigateToLeagueDetail)
    }
}



fun NavGraphBuilder.matchDetailScreen(navController: NavController){
    composable(route = MATCH_DETAIL) { backStackEntry->
        backStackEntry.arguments?.getString("groupId")?.let { fixtureId ->
            MatchDetailScreen(fixture =  fixtureId, onBack = navController::onBack, onFlagClick = navController::navigateToTeamDetail, onPlayerClick = navController::navigateToPlayerDetail, onFixtureClick = navController::navigateToMatchDetail)
        }
    }

}

fun NavGraphBuilder.searchScreen(navController: NavController){
    composable(route = SEARCH) { backStackEntry->
        SearchScreen(onBack = navController::onBack, onLeagueClick = navController::navigateToLeagueDetail, onTeamClick = navController::navigateToTeamDetail, onPlayerClick = navController::navigateToPlayerDetail)
    }

}


