package com.football.score.player.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.football.common.extensions.PlayerDetailRoute
import com.football.model.League
import com.football.model.navigation.PlayerNav
import com.football.score.player.ui.detail.PlayerDetailScreen


fun NavGraphBuilder.playerDetailScreen(
    onBack: (() -> Unit)? = null,
    onPlayerClick: ((PlayerNav) -> Unit),
    onLeagueClick: (League) -> Unit
) {
    composable<PlayerDetailRoute>(
        deepLinks = listOf(navDeepLink {
            uriPattern =
                "format11://player?playerId={playerId}&teamName={teamName}&playerName={playerName}&playerImage={playerImage}"
        }),
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 4 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 4 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) { backStackEntry ->
        PlayerDetailScreen(
            onBack = onBack,
            onPlayerClick = onPlayerClick,
            onLeagueClick = onLeagueClick
        )
    }

}

