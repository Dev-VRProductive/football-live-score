package com.football.score.more.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.common.extensions.WebRoute
import com.football.score.more.SecureWebViewScreen
import com.football.score.more.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable
object SettingRoute


fun NavController.navigateToMore(navOptions: NavOptions) =
    navigate(route = SettingRoute, navOptions)

fun NavGraphBuilder.moreScreen(
    onWebPage: (String, String) -> Unit,
    onVideoDetail: (String) -> Unit,
    onBack: () -> Unit = {}
) {
    composable<SettingRoute> {
        SettingsScreen(onWebPage = onWebPage, onVideoDetail = onVideoDetail, onBack = onBack)
    }
}

fun NavGraphBuilder.webScreen(
    onBack: () -> Unit
) {
    composable<WebRoute> {
        SecureWebViewScreen(onBack = onBack)
    }
}