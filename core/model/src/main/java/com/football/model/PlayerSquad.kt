package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlayerSquad(
    @SerialName("response")
    val response: List<Response> = listOf(),
    var timeStamp: Long = 0
) {
    @Serializable
    data class Response(
        @SerialName("players")
        val players: List<Player?>? = listOf(),
        @SerialName("team")
        val team: Team? = Team()
    )
}