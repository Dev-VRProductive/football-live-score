package com.football.score.player.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.football.common.extensions.PlayerDetailRoute
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.score.player.ui.detail.PlayerDetailScreen


fun NavGraphBuilder.playerDetailScreen(navController: NavController) {
    composable<PlayerDetailRoute> { backStackEntry ->
        PlayerDetailScreen(
            onBack = navController::onBack,
            onPlayerClick = navController::navigateToPlayerDetail,
            onLeagueClick = navController::navigateToLeagueDetail
        )
    }

}


fun NavController.onBack() {
    this.navigateUp()
}