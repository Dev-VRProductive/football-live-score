package com.football.score.news.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.common.extensions.NewsDetailRoute
import com.football.score.news.ui.detail.NewsDetailScreen
import kotlinx.serialization.Serializable
import com.football.score.news.ui.list.NewsRoute as NewsScreenComposable

fun NavController.navigateToNews(navOptions: NavOptions) = navigate(NewsRoute, navOptions)

@Serializable
object NewsRoute

fun NavGraphBuilder.newsScreen(
    onNewsClick: (String) -> Unit
) {
    composable<NewsRoute> {
        NewsScreenComposable(
            navigateToNews = onNewsClick
        )
    }
}

fun NavGraphBuilder.newsDetailScreen(
    onBack: () -> Unit
) {
    // Matches the slide+fade language already used by MatchDetailRoute/TeamDetailRoute/etc.
    // (see feature/matches/.../navigation/MatchNavigation.kt) — this route previously had no
    // transition at all, so opening a news article felt like an abrupt cut next to every other
    // detail screen in the app.
    composable<NewsDetailRoute>(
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
    ) {
        NewsDetailScreen(onBack = onBack)
    }
}