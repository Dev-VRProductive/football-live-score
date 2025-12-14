package com.football.score.videos.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.football.common.extensions.VideoDetailRoute
import com.football.score.videos.ui.ReelScreen
import com.football.score.videos.ui.YouTubePlayerEnhanced

fun NavGraphBuilder.videoDetailScreen(
    onBack: (() -> Unit)? = null,

    ) {
    composable<VideoDetailRoute> { backStackEntry ->

        ReelScreen(onBack = onBack)
    }

}
