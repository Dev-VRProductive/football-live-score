package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class LeagueSeasons(
    @SerialName("errors")
    val errors: List<JsonElement>,
    @SerialName("get")
    val `get`: String,
    @SerialName("paging")
    val paging: Paging,
    @SerialName("parameters")
    val parameters: List<JsonElement>,
    @SerialName("response")
    val response: List<Int>,
    @SerialName("results")
    val results: Int
) {
    @Serializable
    data class Paging(
        @SerialName("current")
        val current: Int,
        @SerialName("total")
        val total: Int
    )
}