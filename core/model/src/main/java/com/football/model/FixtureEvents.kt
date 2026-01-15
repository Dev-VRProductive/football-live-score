package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FixtureEvents(
    @SerialName("response")
    val response: List<Response> = listOf(),
) {
    @Serializable
    data class Response(
        @SerialName("assist")
        val assist: Assist?,
        @SerialName("comments")
        val comments: String?,
        @SerialName("detail")
        val detail: String?,
        @SerialName("player")
        val player: Player?,
        @SerialName("team")
        val team: Team?,
        @SerialName("time")
        val time: Time?,
        @SerialName("type")
        val type: String?
    ) {
        @Serializable
        data class Assist(
            @SerialName("id")
            val id: Int?,
            @SerialName("name")
            val name: String?
        )

        @Serializable
        data class Time(
            @SerialName("elapsed")
            val elapsed: Long?,
            @Serializable(with = StringOrIntSerializer::class)
            @SerialName("extra")
            val extra: String?
        )
    }
}