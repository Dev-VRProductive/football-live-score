package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class FixtureEvents(
    @SerializedName("response")
    val response: List<Response> = listOf(),
) {
    @Serializable
    data class Response(
        @SerializedName("assist")
        val assist: Assist?,
        @SerializedName("comments")
        val comments: String?,
        @SerializedName("detail")
        val detail: String?,
        @SerializedName("player")
        val player: Player?,
        @SerializedName("team")
        val team: Team?,
        @SerializedName("time")
        val time: Time?,
        @SerializedName("type")
        val type: String?
    ) {
        @Serializable
        data class Assist(
            @SerializedName("id")
            val id: Int?,
            @SerializedName("name")
            val name: String?
        )
        @Serializable
        data class Player(
            @SerializedName("id")
            val id: Int?,
            @SerializedName("name")
            val name: String?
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
        @Serializable
        data class Time(
            @SerializedName("elapsed")
            val elapsed: Long?,
            @SerializedName("extra")
            val extra: Int?
        )
    }
}