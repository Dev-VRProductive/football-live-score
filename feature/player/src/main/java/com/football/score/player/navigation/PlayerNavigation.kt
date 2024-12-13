package com.football.score.player.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToMatchDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.toStringOrEmpty
import com.football.common.navigators.BASE_MATCHES_DETAILS
import com.football.common.navigators.BASE_PLAYER_DETAILS
import com.football.common.navigators.TEAM_PLAYER
import com.football.score.player.ui.detail.PlayerDetailScreen


fun NavGraphBuilder.playerDetailScreen(navController: NavController) {
    composable(route = TEAM_PLAYER) { backStackEntry ->
        val itemId = backStackEntry.arguments?.getString("playerId")
        val teamName = backStackEntry.arguments?.getString("teamName")
        PlayerDetailScreen(
            playerId = itemId.toStringOrEmpty(),
            teamName = teamName.toStringOrEmpty(),
            onBack = navController::onBack,
            onFixtureClick = navController::navigateToMatchDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
            onLeagueClick = navController::navigateToLeagueDetail
        )
    }

}


fun NavController.onBack() {
    this.navigateUp()
}