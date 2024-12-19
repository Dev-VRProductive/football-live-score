package com.football.common.extensions

import androidx.navigation.NavController
import androidx.navigation.NavOptions
import com.football.common.navigators.BASE_LEAGUE_DETAILS
import com.football.common.navigators.BASE_MATCHES_DETAILS
import com.football.common.navigators.BASE_PLAYER_DETAILS
import com.football.common.navigators.BASE_TEAM_DETAILS
import com.football.common.navigators.LEAGUE_ROUTE
import com.football.common.navigators.SEARCH
import com.football.model.Fixtures

fun NavController.navigateToPlayerDetail(playerId: String, teamName:String) = navigate("$BASE_PLAYER_DETAILS/$playerId/$teamName")
fun NavController.navigateToPlayerDetail(playerId: String) = navigate("$BASE_PLAYER_DETAILS/$playerId/")
fun NavController.navigateToMatchDetail(groupId: String) = navigate("$BASE_MATCHES_DETAILS/$groupId")
fun NavController.navigateToTeamDetail(groupId: String) = navigate("$BASE_TEAM_DETAILS/$groupId")
fun NavController.navigateToLeagueDetail(leagueId: String) = navigate("$BASE_LEAGUE_DETAILS/$leagueId")
fun NavController.navigateToSearch()= navigate(SEARCH)
fun NavController.onBack(){
    this.navigateUp()
}