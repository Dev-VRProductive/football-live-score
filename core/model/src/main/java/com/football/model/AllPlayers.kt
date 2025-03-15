package com.football.model


import com.google.gson.annotations.SerializedName

data class AllPlayers(
    @SerializedName("response")
    val response: List<Response> = arrayListOf(),
    @SerializedName("results")
    val results: Int? // 250
) {

    data class Response(
        @SerializedName("player")
        val player: Player?
    ) {

    }
}