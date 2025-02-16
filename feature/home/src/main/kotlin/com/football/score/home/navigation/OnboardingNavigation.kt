package com.football.score.home.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.football.common.navigators.HOME
import com.football.common.navigators.ONBOARDING
import com.football.score.home.ui.onboarding.OnboardingScreen


fun NavGraphBuilder.onBoardingScreen(
    navController: NavController
) {
    composable(route = ONBOARDING) {
        OnboardingScreen(navController::navigateToHome)
    }
}
fun NavController.navigateToHome() = navigate(HOME)