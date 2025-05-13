package com.football.score.teams.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.football.common.extensions.TeamDetailRoute
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.score.teams.ui.detail.TeamDetailScreen


fun NavGraphBuilder.teamDetailScreen(
    onBack: (() -> Unit)? = null,
    onFlagClick: ((String) -> Unit)? = null,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onTeamSearch: (String) -> Unit,
    onTeamClick: (TeamNav) -> Unit
) {
    composable<TeamDetailRoute>(
        deepLinks = listOf(
            navDeepLink {
                uriPattern =
                    "format11://team?teamId={teamId}&teamName={teamName}&logo={logo}"
            }
        )) { backStackEntry ->

        TeamDetailScreen(
            onBack = onBack,
            onFixtureClick = onFixtureClick,
            onPlayerClick = onPlayerClick,
            onLeagueClick = onLeagueClick,
            onTeamSearch = onTeamSearch,
            onTeamClick = onTeamClick
        )
    }

}
