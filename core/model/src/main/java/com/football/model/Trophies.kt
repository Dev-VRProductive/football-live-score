package com.football.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Trophies(
    @SerialName("response")
    val response: List<Response?>? = listOf()
) {
    @Serializable
    data class Response(
        @SerialName("country")
        val country: String? = "",
        @SerialName("league")
        val league: String? = "",
        @SerialName("place")
        val place: String? = "",
        @SerialName("season")
        val season: String? = ""
    )
}
