package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class FixtureStats(
    @SerialName("response")
    val response: List<Response> = listOf()
) {
    @Serializable
    data class Response(
        @SerialName("statistics")
        val statistics: List<Statistic> = listOf(),
        @SerialName("team")
        val team: Team?
    ) {
        @Serializable
        data class Statistic(
            @SerialName("type")
            val type: String?,
            @SerialName("value")
            val value: String?
        )


        @Serializable
        data class Team(
            @SerialName("id")
            val id: Int?,
            @SerialName("logo")
            val logo: String?,
            @SerialName("name")
            val name: String?
        )
    }
}