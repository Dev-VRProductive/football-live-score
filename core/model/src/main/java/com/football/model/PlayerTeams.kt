package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlayerTeams(
    @SerialName("response")
    val response: List<Response> = arrayListOf()
) {
    @Serializable
    data class Response(
        @SerialName("seasons")
        val seasons: List<Int> = arrayListOf(),
        @SerialName("team")
        val team: Team? = Team()
    )
}