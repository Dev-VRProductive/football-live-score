package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlayerSeasons(
    @SerialName("response")
    val response: List<Int?>? = listOf()
)