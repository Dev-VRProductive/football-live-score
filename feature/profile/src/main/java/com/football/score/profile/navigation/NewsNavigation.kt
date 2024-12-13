
package com.football.score.profile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable

const val NEWS_ROUTE = "news_route"

fun NavController.navigateToNews(navOptions: NavOptions) = navigate(NEWS_ROUTE, navOptions)

fun NavGraphBuilder.newsScreen(
) {
    composable(route = NEWS_ROUTE) {
    }
}
