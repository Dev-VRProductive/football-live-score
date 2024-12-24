package com.football.model


import com.google.gson.annotations.SerializedName

data class PlayerSeasons(
    @SerializedName("response")
    val response: List<Int?>? = listOf()
)