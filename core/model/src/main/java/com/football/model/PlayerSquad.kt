package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class PlayerSquad(
    @SerializedName("response")
    val response: List<Response?>? = listOf(),
) {
    @Serializable
    data class Response(
        @SerializedName("players")
        val players: List<Player?>? = listOf(),
        @SerializedName("team")
        val team: Team? = Team()
    )
}