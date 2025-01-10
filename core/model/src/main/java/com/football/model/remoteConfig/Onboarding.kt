package com.football.model.remoteConfig


import com.google.gson.annotations.SerializedName

data class Onboarding(
    @SerializedName("league_minimum_selection")
    val leagueMinimumSelection: Int?, // 5
    @SerializedName("player_minimum_selection")
    val playerMinimumSelection: Int?, // 5
    @SerializedName("suggested_league_countries")
    val suggestedLeagueCountries: List<String?>?,
    @SerializedName("team_minimum_selection")
    val teamMinimumSelection: Int? // 5
)