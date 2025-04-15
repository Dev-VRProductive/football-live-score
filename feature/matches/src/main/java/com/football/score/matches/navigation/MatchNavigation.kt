package com.football.score.matches.navigation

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
    currentMatchDate: (String) -> Unit
) {
    composable<MatchRoute> {
        MatchesScreen(
            onFixtureClick = onFixtureClick,
            onLeagueClick = onLeagueClick,
            matchDate = matchDate,
            currentMatchDate = currentMatchDate
        )
    }
}


fun NavGraphBuilder.matchDetailScreen(
    onBack: (() -> Unit)? = null,
    onTeam: (TeamNav) -> Unit,
    onFlagClick: ((TeamNav) -> Unit)? = null,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit
) {
    composable<MatchDetailRoute>(
        deepLinks = listOf(
            navDeepLink {
                uriPattern =
                    "format11://fixture?matchId={matchId}&teamId1={teamId1}&teamId2={teamId2}&team1Name={team1Name}&team2Name={team2Name}&team1Logo={team1Logo}&team2Logo={team2Logo}"
            }
        )
    ) { backStackEntry ->
        backStackEntry.toRoute<MatchDetailRoute>()  // From kotlinx.navigation
        MatchDetailScreen(
            onBack = onBack,
            onFlagClick = onFlagClick,
            onPlayerClick = onPlayerClick,
            onFixtureClick = onFixtureClick,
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
    composable<SearchRoute> { backStackEntry ->
        SearchScreen(
            onBack = onBack,
            onLeagueClick = onLeagueClick,
            onTeamClick = onTeamClick,
            onPlayerClick = onPlayerClick,
            onFixtureClick = onFixtureClick
        )
    }

}


