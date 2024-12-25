package com.football.common.extensions

import android.net.Uri
import androidx.navigation.NavController
import com.football.common.navigators.BASE_LEAGUE_DETAILS
import com.football.common.navigators.BASE_MATCHES_DETAILS
import com.football.common.navigators.BASE_PLAYER_DETAILS
import com.football.common.navigators.BASE_SEARCH
import com.football.common.navigators.BASE_TEAM_DETAILS
import com.football.model.FixtureDetail
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.Team
import com.football.model.navigation.PlayerNav

fun NavController.navigateToPlayerDetail(player: PlayerNav) {
    val playerName = Uri.encode(player.name)
    val playerLogo = Uri.encode(player.logo)
    val playerId = Uri.encode(player.id)
    val teamName = Uri.encode(player.teamName)
    navigate("$BASE_PLAYER_DETAILS/${playerId}/${playerName}/$teamName/$playerLogo")
}

fun NavController.navigateToPlayerDetail(playerId: String) =
    navigate("$BASE_PLAYER_DETAILS/$playerId/")



fun NavController.navigateToMatchDetail(
    match: Fixtures.Response,
){
    val team1Name = Uri.encode(match.teams?.away?.name)
    val team1Logo = Uri.encode(match.teams?.away?.logo)
    val team2Name = Uri.encode(match.teams?.home?.name)
    val team2Logo = Uri.encode(match.teams?.home?.logo)
    navigate("$BASE_MATCHES_DETAILS/${match.fixture?.id}/${team1Name}/$team1Logo/$team2Name/$team2Logo")
}

fun NavController.navigateToTeamDetail(team: Team?) {
    val teamName = Uri.encode(team?.name)
    val teamLogo = Uri.encode(team?.logo)
    navigate("$BASE_TEAM_DETAILS/${team?.id}/${teamName}/${teamLogo}")
}

fun NavController.navigateToTeamDetail(team: FixtureDetail.Response.Teams.Away?) {
    val teamName = Uri.encode(team?.name)
    val teamLogo = Uri.encode(team?.logo)
    navigate("$BASE_TEAM_DETAILS/${team?.id}/${teamName}/${teamLogo}")
}

fun NavController.navigateToLeagueDetail(league: League) {
    val name = Uri.encode(league?.name)
    val logo = Uri.encode(league?.logo)
    navigate("$BASE_LEAGUE_DETAILS/${league.id}/$name/$logo")

}

fun NavController.navigateToSearch(type: String) = navigate("$BASE_SEARCH/$type")
fun NavController.onBack() {
    this.navigateUp()
}