package com.football.score.favorites.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.navigateToTeamDetail
import com.football.score.favorites.FavoritesScreen
import kotlinx.serialization.Serializable


@Serializable object FavoriteRoute
fun NavController.navigateToFavorite(navOptions: NavOptions) =
    navigate(route = FavoriteRoute, navOptions)

fun NavGraphBuilder.favoriteScreen(navController: NavHostController) {
    composable<FavoriteRoute> {
        FavoritesScreen(
            onLeagueClick = navController::navigateToLeagueDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
            onTeamClick = navController::navigateToTeamDetail
        )
    }
}
