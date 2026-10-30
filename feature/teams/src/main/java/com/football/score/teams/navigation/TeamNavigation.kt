package com.football.score.teams.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.football.common.extensions.CompareTeamRoute
import com.football.common.extensions.SelectTeamForCompareRoute
import com.football.common.extensions.TeamDetailRoute
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.score.teams.ui.compare.TeamCompareScreen
import com.football.score.teams.ui.compare.TeamCompareViewModel
import com.football.score.teams.ui.compare.TeamSelectScreen
import com.football.score.teams.ui.detail.TeamDetailScreen

fun NavGraphBuilder.teamDetailScreen(
    onBack: (() -> Unit)? = null,
    onFlagClick: ((String) -> Unit)? = null,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onTeamSearch: (String) -> Unit,
    onTeamClick: (TeamNav) -> Unit,
    onCompareClick: ((teamId: String, teamName: String, logo: String) -> Unit)? = null
) {
    composable<TeamDetailRoute>(
        deepLinks = listOf(
            navDeepLink {
                uriPattern =
                    "format11://team?teamId={teamId}&teamName={teamName}&logo={logo}"
            }
        ),
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 4 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 4 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) { backStackEntry ->

        TeamDetailScreen(
            onBack = onBack,
            onFixtureClick = onFixtureClick,
            onPlayerClick = onPlayerClick,
            onLeagueClick = onLeagueClick,
            onTeamSearch = onTeamSearch,
            onTeamClick = onTeamClick,
            onCompareClick = onCompareClick
        )
    }
}

fun NavGraphBuilder.teamCompareScreen(
    onBack: () -> Unit,
    onSelectTeamClick: (slot: Int, leagueId: Int, currentTeamId: String) -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit
) {
    composable<CompareTeamRoute>(
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 4 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 4 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) { backStackEntry ->
        val viewModel: TeamCompareViewModel = hiltViewModel()

        val selectedTeamId by backStackEntry.savedStateHandle
            .getStateFlow("selected_team_id", "")
            .collectAsStateWithLifecycle()

        LaunchedEffect(selectedTeamId) {
            if (selectedTeamId.isNotEmpty()) {
                val slot = backStackEntry.savedStateHandle.get<Int>("selected_team_slot") ?: 2
                val name = backStackEntry.savedStateHandle.get<String>("selected_team_name").orEmpty()
                val logo = backStackEntry.savedStateHandle.get<String>("selected_team_logo").orEmpty()
                viewModel.setTeam(slot, selectedTeamId, name, logo)
                backStackEntry.savedStateHandle["selected_team_id"] = ""
            }
        }

        TeamCompareScreen(
            onBack = onBack,
            onSelectTeamClick = onSelectTeamClick,
            onFixtureClick = onFixtureClick,
            viewModel = viewModel
        )
    }
}

fun NavGraphBuilder.teamSelectScreen(
    onBack: () -> Unit,
    onTeamSelected: (slot: Int, teamId: String, teamName: String, teamLogo: String) -> Unit
) {
    composable<SelectTeamForCompareRoute>(
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 4 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 4 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        TeamSelectScreen(
            onBack = onBack,
            onTeamSelected = onTeamSelected
        )
    }
}
