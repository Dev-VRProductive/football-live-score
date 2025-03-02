package com.football.model

import com.google.gson.annotations.SerializedName

data class SuggestedTeams(
    @SerializedName("teams")
    val teams: List<Team?> = arrayListOf()
) {
}

data class SuggestedPlayers(
    @SerializedName("players")
    val players: List<Player?> = arrayListOf()
) {
}