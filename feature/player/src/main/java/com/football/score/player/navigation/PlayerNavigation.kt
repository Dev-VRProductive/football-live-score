package com.football.score.player.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.football.common.extensions.PlayerDetailRoute
import com.football.model.League
import com.football.model.navigation.PlayerNav
import com.football.score.player.ui.detail.PlayerDetailScreen


fun NavGraphBuilder.playerDetailScreen(
    onBack: (() -> Unit)? = null,
    onPlayerClick: ((PlayerNav) -> Unit),
    onLeagueClick: (League) -> Unit
) {
    composable<PlayerDetailRoute> { backStackEntry ->
        PlayerDetailScreen(
            onBack = onBack,
            onPlayerClick = onPlayerClick,
            onLeagueClick = onLeagueClick
        )
    }

}

