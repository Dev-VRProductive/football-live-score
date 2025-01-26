package com.football.common.extensions

import androidx.navigation.NavController
import com.football.model.FixtureDetail
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.Team
import com.football.model.navigation.PlayerNav
import kotlinx.serialization.Serializable

@Serializable
data class LeagueDetailRoute(val leagueId: String, val name: String, val logo: String)

@Serializable
data class PlayerDetailRoute(
    val playerId: String,
    val teamName: String,
    val playerName: String,
    val playerImage: String,
    val colorCode: Long? = null
)
@Serializable
data class SearchRoute(val type: String)

@Serializable
data class MatchDetailRoute(
    val matchId: String,
    val team1Name: String,
    val team2Name: String,
    val team2Logo: String,
    val team1Logo: String,
)

@Serializable
data class TeamDetailRoute(val teamId: String, val teamName: String, val logo: String)

fun NavController.navigateToPlayerDetail(player: PlayerNav) {
    navigate(
        route = PlayerDetailRoute(
            playerId = player?.id.toStringOrEmpty(),
            teamName = player.teamName.toStringOrEmpty(),
            playerImage = player?.logo.toStringOrEmpty(),
            playerName = player.name.toStringOrEmpty(),
            colorCode = player.colorCode
        )
    )
}


fun NavController.navigateToMatchDetail(
    match: Fixtures.Response, ) {
    navigate(
        MatchDetailRoute(
            matchId = match.fixture?.id.toStringOrEmpty(),
            team1Name = match.teams?.home?.name.toStringOrEmpty(),
            team2Name = match.teams?.away?.name.toStringOrEmpty(),
            team1Logo = match.teams?.home?.logo.toStringOrEmpty(),
            team2Logo = match.teams?.away?.logo.toStringOrEmpty(),
        )
    )

}

fun NavController.navigateToTeamDetail(team: Team?) {
    navigate(
        route = TeamDetailRoute(
            teamId = team?.id.toStringOrEmpty(),
            teamName = team?.name.toStringOrEmpty(),
            logo = team?.logo.toStringOrEmpty()
        )
    )
}

fun NavController.navigateToTeamDetail(team: FixtureDetail.Response.Teams.Away?) {
    navigate(
        route = TeamDetailRoute(
            teamId = team?.id.toStringOrEmpty(),
            teamName = team?.name.toStringOrEmpty(),
            logo = team?.logo.toStringOrEmpty()
        )
    )
}

fun NavController.navigateToLeagueDetail(league: League) {
    navigate(
        route = LeagueDetailRoute(
            leagueId = league.id.toStringOrEmpty(),
            name = league.name.toStringOrEmpty(),
            logo = league.logo.toStringOrEmpty()
        ), navOptions = null
    )
}

fun NavController.navigateToSearch(type: String) = navigate(SearchRoute(type = type))
fun NavController.onBack() {
    this.navigateUp()
}