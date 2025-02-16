package com.football.score.more.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.common.extensions.WebRoute
import com.football.common.extensions.navigateToWebPage
import com.football.common.extensions.onBack
import com.football.score.more.SecureWebViewScreen
import com.football.score.more.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable object SettingRoute


fun NavController.navigateToMore(navOptions: NavOptions) = navigate(route = SettingRoute, navOptions)

fun NavGraphBuilder.moreScreen(navController: NavController) {
    composable<SettingRoute> {
        SettingsScreen(onWebPage = navController::navigateToWebPage)
    }
}

fun NavGraphBuilder.webScreen(
    navController: NavController
) {
    composable<WebRoute> {
        SecureWebViewScreen(onBack = navController::onBack)
    }
}