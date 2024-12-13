package com.football.model


import com.google.gson.annotations.SerializedName

data class LeagueSeasons(
    @SerializedName("errors")
    val errors: List<Any>,
    @SerializedName("get")
    val `get`: String,
    @SerializedName("paging")
    val paging: Paging,
    @SerializedName("parameters")
    val parameters: List<Any>,
    @SerializedName("response")
    val response: List<Int>,
    @SerializedName("results")
    val results: Int
) {
    data class Paging(
        @SerializedName("current")
        val current: Int,
        @SerializedName("total")
        val total: Int
    )
}