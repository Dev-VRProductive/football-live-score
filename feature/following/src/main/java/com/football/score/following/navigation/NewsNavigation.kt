package com.football.score.following.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.navigateToTeamDetail
import com.football.score.following.FollowingScreen

const val FOLLOWING_ROUTE = "following_route"

fun NavController.navigateToFollowing(navOptions: NavOptions) =
    navigate(FOLLOWING_ROUTE, navOptions)

fun NavGraphBuilder.followingScreen(navController: NavHostController) {
    composable(route = FOLLOWING_ROUTE) {
        FollowingScreen(
            onLeagueClick = navController::navigateToLeagueDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
            onTeamClick = navController::navigateToTeamDetail
        )
    }
}
