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
    ) {
        @Serializable
        data class Player(
            @SerializedName("age")
            val age: Int? = 0,
            @SerializedName("id")
            val id: Int? = 0,
            @SerializedName("name")
            val name: String? = "",
            @SerializedName("number")
            val number: Int? = 0,
            @SerializedName("photo")
            val photo: String? = "",
            @SerializedName("position")
            val position: String? = ""
        )
        @Serializable
        data class Team(
            @SerializedName("id")
            val id: Int? = 0,
            @SerializedName("logo")
            val logo: String? = "",
            @SerializedName("name")
            val name: String? = ""
        )
    }
}