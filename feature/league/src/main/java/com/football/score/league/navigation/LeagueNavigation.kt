package com.football.score.league.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.common.extensions.LeagueDetailRoute
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToMatchDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.navigateToTeamDetail
import com.football.common.extensions.onBack
import com.football.score.league.LeagueScreen
import com.football.score.league.detail.LeagueDetailScreen
import kotlinx.serialization.Serializable


@Serializable object LeagueRoute

fun NavGraphBuilder.leagueScreen(
    navController: NavController) {
    composable<LeagueRoute>{
        LeagueScreen(onLeagueClick = navController::navigateToLeagueDetail)
    }
}

fun NavController.navigateToLeague(navOptions: NavOptions) = navigate(route = LeagueRoute, navOptions)




fun NavGraphBuilder.leagueDetailScreen(navController: NavController) {
    composable<LeagueDetailRoute> { backStackEntry ->
        LeagueDetailScreen(
            onBack = navController::onBack,
            onPlayerClick = navController::navigateToPlayerDetail,
            onFixtureClick = navController::navigateToMatchDetail,
            onTeamClick = navController::navigateToTeamDetail
        )
    }

}
