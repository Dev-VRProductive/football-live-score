package com.football.model


import com.google.gson.annotations.SerializedName

data class PlayerTeams(
    @SerializedName("errors")
    val errors: List<Any>,
    @SerializedName("get")
    val `get`: String,
    @SerializedName("paging")
    val paging: Paging,
    @SerializedName("parameters")
    val parameters: Parameters,
    @SerializedName("response")
    val response: List<Response>,
    @SerializedName("results")
    val results: Int
) {
    data class Paging(
        @SerializedName("current")
        val current: Int,
        @SerializedName("total")
        val total: Int
    )

    data class Parameters(
        @SerializedName("player")
        val player: String
    )

    data class Response(
        @SerializedName("seasons")
        val seasons: List<Int>,
        @SerializedName("team")
        val team: Team
    ) {
        data class Team(
            @SerializedName("id")
            val id: Int,
            @SerializedName("logo")
            val logo: String,
            @SerializedName("name")
            val name: String
        )
    }
}