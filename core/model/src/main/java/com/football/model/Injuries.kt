package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Injuries(
    @SerialName("response") val response: List<Response?>? = listOf()
) {
    @Serializable
    data class Response(
        @SerialName("fixture") val fixture: Fixture? = Fixture(),
        @SerialName("league") val league: League? = League(),
        @SerialName("player") val player: Player? = Player(),
        @SerialName("team") val team: Team? = Team()
    ) {
        @Serializable
        data class Fixture(
            @SerialName("date") val date: String? = "",
            @SerialName("id") val id: Int? = 0,
            @SerialName("timestamp") val timestamp: Int? = 0,
            @SerialName("timezone") val timezone: String? = ""
        )
    }
}