package com.football.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SuggestedTeams(
    @SerialName("teams")
    val teams: List<Team?> = arrayListOf()
) {
}

@Serializable
data class SuggestedPlayers(
    @SerialName("players")
    val players: List<Player?> = arrayListOf()
) {
}