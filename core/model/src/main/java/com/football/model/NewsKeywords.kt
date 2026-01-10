package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewsKeywords(
    @SerialName("keywords")
    val keywords: List<String?> = arrayListOf()
)