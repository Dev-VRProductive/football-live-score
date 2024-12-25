package com.football.score.player.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.toStringOrEmpty
import com.football.common.navigators.TEAM_PLAYER
import com.football.score.player.ui.detail.PlayerDetailScreen


fun NavGraphBuilder.playerDetailScreen(navController: NavController) {
    composable(route = TEAM_PLAYER) { backStackEntry ->
        val itemId = backStackEntry.arguments?.getString("playerId")
        val teamName = backStackEntry.arguments?.getString("teamName")
        val playerName = backStackEntry.arguments?.getString("playerName")
        val playerImage = backStackEntry.arguments?.getString("playerImage")
        val player = com.football.model.navigation.PlayerNav(
            id = itemId.toStringOrEmpty(),
            name = playerName.toStringOrEmpty(),
            teamName = teamName.toStringOrEmpty(),
            logo = playerImage.toStringOrEmpty()
        )
        PlayerDetailScreen(
            playerNav = player,
            onBack = navController::onBack,
            onPlayerClick = navController::navigateToPlayerDetail,
            onLeagueClick = navController::navigateToLeagueDetail
        )
    }

}


fun NavController.onBack() {
    this.navigateUp()
}