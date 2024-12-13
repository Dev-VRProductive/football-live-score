package com.football.score.more.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.score.more.MoreScreen

const val MORE_ROUTE = "more_route"

fun NavController.navigateToMore(navOptions: NavOptions) = navigate(MORE_ROUTE, navOptions)

fun NavGraphBuilder.moreScreen(
) {
    composable(route = MORE_ROUTE) {
        MoreScreen()
    }
}