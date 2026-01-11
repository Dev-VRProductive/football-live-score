package com.football.score.news.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.common.extensions.NewsDetailRoute
import com.football.common.extensions.navigateToNewsDetail
import com.football.score.news.ui.detail.NewsDetailScreen
import com.football.score.news.ui.list.NewsScreen
import kotlinx.serialization.Serializable

fun NavController.navigateToNews(navOptions: NavOptions) = navigate(NewsRoute, navOptions)

@Serializable
object NewsRoute

fun NavGraphBuilder.newsScreen(
    onNewsClick: (String) -> Unit
) {
    composable<NewsRoute> {
        NewsScreen(
            navigateToNews = onNewsClick
        )
    }
}

fun NavGraphBuilder.newsDetailScreen(
    onBack: () -> Unit
) {
    composable<NewsDetailRoute> {
        NewsDetailScreen(onBack = onBack)
    }
}