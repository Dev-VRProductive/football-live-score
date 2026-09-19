package com.football.score.matches.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.football.common.extensions.MatchDetailRoute
import com.football.common.extensions.SearchRoute
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.score.matches.ui.detail.MatchDetailScreen
import com.football.score.matches.ui.list.MatchesScreen
import com.football.score.matches.ui.search.SearchScreen
import kotlinx.serialization.Serializable


fun NavController.navigateToMatches(navOptions: NavOptions) = navigate(MatchRoute, navOptions)

@Serializable
object MatchRoute

fun NavGraphBuilder.matchesScreen(
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    matchDate: String? = null,
    currentMatchDate: (String) -> Unit,
    onVideoClick: (String) -> Unit = {},
    onOverflowState: (
        sortByTime: Boolean,
        onToggleSortByTime: () -> Unit,
        onCollapseAllLeagues: () -> Unit,
        onExpandAllLeagues: () -> Unit
    ) -> Unit = { _, _, _, _ -> }
) {
    composable<MatchRoute> {
        MatchesScreen(
            onFixtureClick = onFixtureClick,
            onLeagueClick = onLeagueClick,
            matchDate = matchDate,
            currentMatchDate = currentMatchDate,
            onVideoClick = onVideoClick,
            onOverflowState = onOverflowState
        )
    }
}


fun NavGraphBuilder.matchDetailScreen(
    onBack: (() -> Unit)? = null,
    onTeam: (TeamNav) -> Unit,
    onFlagClick: ((TeamNav) -> Unit)? = null,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onVideoClick: (String) -> Unit = {},
    matchHighlightsSlot: (@Composable (homeTeam: String, awayTeam: String) -> Unit)? = null
) {
    composable<MatchDetailRoute>(
        deepLinks = listOf(
            navDeepLink {
                uriPattern =
                    "format11://fixture?matchId={matchId}&teamId1={teamId1}&teamId2={teamId2}&team1Name={team1Name}&team2Name={team2Name}&team1Logo={team1Logo}&team2Logo={team2Logo}"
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
        backStackEntry.toRoute<MatchDetailRoute>()  // From kotlinx.navigation
        MatchDetailScreen(
            onBack = onBack,
            onFlagClick = onFlagClick,
            onPlayerClick = onPlayerClick,
            onFixtureClick = onFixtureClick,
            onVideoClick = onVideoClick,
            matchHighlightsSlot = matchHighlightsSlot,
            onTeam = onTeam,
            // You can pass `args` to the screen if needed
        )
    }
}


fun NavGraphBuilder.searchScreen(
    onLeagueClick: (League) -> Unit,
    onTeamClick: (TeamNav?) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onBack: () -> Unit
) {
    composable<SearchRoute>(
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
        SearchScreen(
            onBack = onBack,
            onLeagueClick = onLeagueClick,
            onTeamClick = onTeamClick,
            onPlayerClick = onPlayerClick,
            onFixtureClick = onFixtureClick
        )
    }

}


