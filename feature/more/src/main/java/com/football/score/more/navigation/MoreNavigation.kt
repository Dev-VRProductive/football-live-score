package com.football.score.more.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.football.score.more.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable object SettingRoute


fun NavController.navigateToMore(navOptions: NavOptions) = navigate(route = SettingRoute, navOptions)

fun NavGraphBuilder.moreScreen(
) {
    composable<SettingRoute> {
        SettingsScreen()
    }
}