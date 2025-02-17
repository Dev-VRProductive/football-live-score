package com.football.score.favorites.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.model.League
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.score.favorites.FavoritesScreen
import kotlinx.serialization.Serializable


@Serializable
object FavoriteRoute

fun NavController.navigateToFavorite(navOptions: NavOptions) =
    navigate(route = FavoriteRoute, navOptions)

fun NavGraphBuilder.favoriteScreen(
    onLeagueClick: (League) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onTeamClick: (TeamNav) -> Unit
) {
    composable<FavoriteRoute> {
        FavoritesScreen(
            onLeagueClick = onLeagueClick,
            onPlayerClick = onPlayerClick,
            onTeamClick = onTeamClick
        )
    }
}
