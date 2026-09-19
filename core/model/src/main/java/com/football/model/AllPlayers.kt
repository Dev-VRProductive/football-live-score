package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AllPlayers(
    @SerialName("response")
    val response: List<Response> = arrayListOf(),
    @SerialName("results")
    val results: Int? // 250
) {

    @Serializable
    data class Response(
        @SerialName("player")
        val player: Player?
    ) {

    }
}