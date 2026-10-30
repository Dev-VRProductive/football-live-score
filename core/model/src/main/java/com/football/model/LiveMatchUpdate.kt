package com.football.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LiveMatchUpdate(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("status")
    val status: Status? = null,
    @SerialName("goals")
    val goals: Goals? = null,
    @SerialName("score")
    val score: Score? = null
) {
    @Serializable
    data class Status(
        @SerialName("elapsed")
        val elapsed: Int? = null,
        @Serializable(with = StringOrIntSerializer::class)
        @SerialName("extra")
        val extra: String? = null,
        @SerialName("long")
        val long: String? = null,
        @SerialName("short")
        val short: String? = null
    )

    @Serializable
    data class Goals(
        @SerialName("away")
        val away: Int? = null,
        @SerialName("home")
        val home: Int? = null
    )

    @Serializable
    data class Score(
        @SerialName("extratime")
        val extratime: ScoreItem? = null,
        @SerialName("fulltime")
        val fulltime: ScoreItem? = null,
        @SerialName("halftime")
        val halftime: ScoreItem? = null,
        @SerialName("penalty")
        val penalty: ScoreItem? = null
    ) {
        @Serializable
        data class ScoreItem(
            @SerialName("away")
            val away: Int? = null,
            @SerialName("home")
            val home: Int? = null
        )
    }
}
