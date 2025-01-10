package com.football.score.home.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.football.common.navigators.HOME
import com.football.common.navigators.LEAGUE_ONBOARDING
import com.football.common.navigators.PLAYER_ONBOARDING
import com.football.common.navigators.TEAM_ONBOARDING
import com.football.score.home.ui.onboarding.OnboardingLeagueScreen
import com.football.score.home.ui.onboarding.OnboardingPlayerScreen
import com.football.score.home.ui.onboarding.OnboardingTeamScreen



fun NavGraphBuilder.leagueOnboarding(
    navController: NavController
) {
    composable(route = LEAGUE_ONBOARDING) {
        OnboardingLeagueScreen (onNext = navController::navigateToPlayerOnboarding)
    }
}

fun NavGraphBuilder.teamOnboarding(
    navController: NavController
) {
    composable(route = TEAM_ONBOARDING) {
        OnboardingTeamScreen(onNext = navController::navigateToLeagueOnboarding)
    }
}

fun NavGraphBuilder.playerOnboarding(
    navController: NavController
) {
    composable(route = PLAYER_ONBOARDING) {
        OnboardingPlayerScreen (onNext = navController::navigateToHome)
    }
}

fun NavController.navigateToPlayerOnboarding() = navigate(PLAYER_ONBOARDING)
fun NavController.navigateToLeagueOnboarding() = navigate(LEAGUE_ONBOARDING)
fun NavController.navigateToHome() = navigate(HOME)