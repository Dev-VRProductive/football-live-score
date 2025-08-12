package com.football.score.news.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.score.news.ui.list.NewsScreen
import kotlinx.serialization.Serializable

fun NavController.navigateToNews(navOptions: NavOptions) = navigate(NewsRoute, navOptions)

@Serializable
object NewsRoute

fun NavGraphBuilder.newsScreen(
    navigateToTerms: (String, String) -> Unit
) {
    composable<NewsRoute> {
        NewsScreen(
            navigateToNews = navigateToTerms
        )
    }
}