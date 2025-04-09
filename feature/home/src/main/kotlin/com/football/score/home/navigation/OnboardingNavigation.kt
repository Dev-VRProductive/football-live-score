package com.football.score.home.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.football.common.navigators.HOME
import com.football.common.navigators.ONBOARDING
import com.football.common.navigators.WELCOME
import com.football.score.home.ui.onboarding.OnboardingScreen
import com.football.score.home.ui.onboarding.WelcomeScreen


fun NavGraphBuilder.onBoardingScreen(
    onNavigateToHome: () -> Unit,
) {
    composable(route = ONBOARDING) {
        OnboardingScreen(onNavigateToHome)
    }
}

fun NavGraphBuilder.onWelcomeScreen(
    navigateToOnboarding: () -> Unit,
    navigateToTerms: (String, String) -> Unit
) {
    composable(route = WELCOME) {
        WelcomeScreen(navigateToOnboarding, navigateToTerms)
    }
}

fun NavController.navigateToHome() = navigate(HOME) {
    popUpTo(ONBOARDING) { inclusive = true }

}

fun NavController.navigateToOnboarding() = navigate(ONBOARDING) {
    popUpTo(WELCOME) { inclusive = true }
}