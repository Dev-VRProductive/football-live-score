package com.football.model


import com.google.gson.annotations.SerializedName

data class PlayerTeams(
    @SerializedName("response")
    val response: List<Response> = arrayListOf()
) {
    data class Response(
        @SerializedName("seasons")
        val seasons: List<Int> = arrayListOf(),
        @SerializedName("team")
        val team: Team? = Team()
    ) {
        data class Team(
            @SerializedName("id")
            val id: Int? = 0,
            @SerializedName("logo")
            val logo: String? = "",
            @SerializedName("name")
            val name: String? = null
        )
    }
}