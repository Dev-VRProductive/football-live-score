package com.football.score.matches.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.common.extensions.MatchDetailRoute
import com.football.common.extensions.SearchRoute
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToMatchDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.navigateToTeamDetail
import com.football.common.extensions.onBack
import com.football.score.matches.ui.detail.MatchDetailScreen
import com.football.score.matches.ui.list.MatchesScreen
import com.football.score.matches.ui.search.SearchScreen
import kotlinx.serialization.Serializable


fun NavController.navigateToMatches(navOptions: NavOptions) = navigate(MatchRoute, navOptions)
@Serializable
object MatchRoute
fun NavGraphBuilder.matchesScreen(navController: NavController) {
    composable<MatchRoute> {
        MatchesScreen(
            onFixtureClick = navController::navigateToMatchDetail,
            onLeagueClick = navController::navigateToLeagueDetail,
        )
    }
}


fun NavGraphBuilder.matchDetailScreen(navController: NavController) {
    composable<MatchDetailRoute> { backStackEntry ->
        MatchDetailScreen(
            onBack = navController::onBack,
            onFlagClick = navController::navigateToTeamDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
            onFixtureClick = navController::navigateToMatchDetail,
            onTeam = navController::navigateToTeamDetail
        )

    }

}


fun NavGraphBuilder.searchScreen(navController: NavController) {
    composable<SearchRoute> { backStackEntry ->
        SearchScreen(
            onBack = navController::onBack,
            onLeagueClick = navController::navigateToLeagueDetail,
            onTeamClick = navController::navigateToTeamDetail,
            onPlayerClick = navController::navigateToPlayerDetail
        )
    }

}


