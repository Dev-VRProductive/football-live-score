package com.football.model.remoteConfig


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Onboarding(
    @SerialName("league_minimum_selection")
    val leagueMinimumSelection: Int?, // 5
    @SerialName("player_minimum_selection")
    val playerMinimumSelection: Int?, // 5
    @SerialName("suggested_league_countries")
    val suggestedLeagueCountries: List<String?>?,
    @SerialName("team_minimum_selection")
    val teamMinimumSelection: Int? // 5
)