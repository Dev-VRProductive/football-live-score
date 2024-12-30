package com.football.score.teams.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToMatchDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.navigateToSearch
import com.football.common.extensions.navigateToTeamDetail
import com.football.common.extensions.toStringOrEmpty
import com.football.common.navigators.*
import com.football.score.teams.ui.detail.TeamDetailScreen


fun NavGraphBuilder.teamDetailScreen(navController: NavController) {
    composable(route = TEAM_DETAIL) { backStackEntry ->
        val teamId =backStackEntry.arguments?.getString("teamId").toStringOrEmpty()
        val teamName = backStackEntry.arguments?.getString("teamName").toStringOrEmpty()
        val logo = backStackEntry.arguments?.getString("logo").toStringOrEmpty()

        TeamDetailScreen(
            teamId = teamId.toStringOrEmpty(),
            name = teamName.toStringOrEmpty(),
            logo = logo.toStringOrEmpty(),
            onBack = navController::onBack,
            onFixtureClick = navController::navigateToMatchDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
                    onLeagueClick = navController::navigateToLeagueDetail,
            onTeamSearch = navController::navigateToSearch,
            onTeamClick = navController::navigateToTeamDetail
        )
    }

}


fun NavController.onBack() {
    this.navigateUp()
}