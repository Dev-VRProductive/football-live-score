package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable


@Serializable
data class FixtureStats(
    @SerializedName("response")
    val response: List<Response> = listOf()
) {
    @Serializable
    data class Response(
        @SerializedName("statistics")
        val statistics: List<Statistic> = listOf(),
        @SerializedName("team")
        val team: Team?
    ) {
        @Serializable
        data class Statistic(
            @SerializedName("type")
            val type: String?,
            @SerializedName("value")
            val value: String?
        )


        @Serializable
        data class Team(
            @SerializedName("id")
            val id: Int?,
            @SerializedName("logo")
            val logo: String?,
            @SerializedName("name")
            val name: String?
        )
    }
}