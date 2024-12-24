package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Injuries(
    @SerializedName("response") val response: List<Response?>? = listOf()
) {
    @Serializable
    data class Response(
        @SerializedName("fixture") val fixture: Fixture? = Fixture(),
        @SerializedName("league") val league: League? = League(),
        @SerializedName("player") val player: Player? = Player(),
        @SerializedName("team") val team: Team? = Team()
    ) {
        @Serializable
        data class Fixture(
            @SerializedName("date") val date: String? = "",
            @SerializedName("id") val id: Int? = 0,
            @SerializedName("timestamp") val timestamp: Int? = 0,
            @SerializedName("timezone") val timezone: String? = ""
        )

        @Serializable
        data class Team(
            @SerializedName("id") val id: Int? = 0,
            @SerializedName("logo") val logo: String? = "",
            @SerializedName("name") val name: String? = ""
        )
    }
}