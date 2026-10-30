package com.football.score.more.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.common.extensions.WebRoute
import com.football.score.more.MoreScreen
import com.football.score.more.SecureWebViewScreen
import kotlinx.serialization.Serializable

@Serializable
object MoreRoute

typealias SettingRoute = MoreRoute


fun NavController.navigateToMore(navOptions: NavOptions) =
    navigate(route = MoreRoute, navOptions)

fun NavGraphBuilder.moreScreen(
    onWebPage: (String, String) -> Unit,
    onVideoDetail: (String) -> Unit,
    onVideosClick: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    composable<MoreRoute> {
        MoreScreen(
            onWebPage = onWebPage,
            onVideoDetail = onVideoDetail,
            onVideosClick = onVideosClick,
            onBack = onBack
        )
    }
}

fun NavGraphBuilder.webScreen(
    onBack: () -> Unit
) {
    composable<WebRoute> {
        SecureWebViewScreen(onBack = onBack)
    }
}