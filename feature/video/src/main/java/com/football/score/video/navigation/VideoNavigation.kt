package com.football.score.video.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.football.common.extensions.VideoDetailRoute
import com.football.score.video.ui.VideoDetailScreen
import com.football.score.video.ui.VideoHubScreen
import kotlinx.serialization.Serializable

@Serializable
object VideoHubRoute

fun NavController.navigateToVideoHub(navOptions: androidx.navigation.NavOptions? = null) =
    navigate(route = VideoHubRoute, navOptions)

fun NavGraphBuilder.videoHubScreen(
    onVideoClick: (String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    composable<VideoHubRoute> {
        VideoHubScreen(onVideoClick = onVideoClick, onBack = onBack)
    }
}

fun NavGraphBuilder.videoDetailScreen(
    onBack: () -> Unit
) {
    composable<VideoDetailRoute>(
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
        val route = backStackEntry.toRoute<VideoDetailRoute>()
        VideoDetailScreen(
            videoId = route.videoId,
            onBack = onBack
        )
    }
}
