package com.football.model


import com.google.gson.annotations.SerializedName

data class NewsKeywords(
    @SerializedName("keywords")
    val keywords: List<String?> = arrayListOf()
)