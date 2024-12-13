package com.football.score.league.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToMatchDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.onBack
import com.football.common.extensions.toStringOrEmpty
import com.football.common.navigators.BASE_LEAGUE_DETAILS
import com.football.common.navigators.BASE_MATCHES_DETAILS
import com.football.common.navigators.LEAGUE_DETAIL
import com.football.common.navigators.LEAGUE_ROUTE
import com.football.score.league.LeagueScreen
import com.football.score.league.detail.LeagueDetailScreen



fun NavGraphBuilder.leagueScreen(
    navController: NavController
) {
    composable(route = LEAGUE_ROUTE) {
        LeagueScreen(onLeagueClick = navController::navigateToLeagueDetail)
    }
}

fun NavController.navigateToLeague(navOptions: NavOptions) = navigate(LEAGUE_ROUTE, navOptions)




fun NavGraphBuilder.leagueDetailScreen(navController: NavController) {
    composable(route = LEAGUE_DETAIL) { backStackEntry ->
        val itemId = backStackEntry.arguments?.getString("leagueId")
        LeagueDetailScreen(
            leagueId = itemId.toStringOrEmpty(),
            onBack = navController::onBack,
            onPlayerClick = navController::navigateToPlayerDetail,
            onFixtureClick = navController::navigateToMatchDetail
        )
    }

}
