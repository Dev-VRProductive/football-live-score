package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class News(
    @SerialName("data")
    val `data`: List<Data?> = arrayListOf(),
    @SerialName("pagination")
    val pagination: Pagination?
) {

    @Serializable
    data class Data(
        @SerialName("author")
        val author: String? = null,
        @SerialName("category")
        val category: String? = null,
        @SerialName("country")
        val country: String? = null,
        @SerialName("description")
        val description: String? = null,
        @SerialName("image")
        val image: String? = null,
        @SerialName("language")
        val language: String? = null,
        @SerialName("published_at")
        val publishedAt: String? = null,
        @SerialName("source")
        val source: String? = null,
        @SerialName("title")
        val title: String? = null,
        @SerialName("content")
        val content: String? = null,
        @SerialName("url")
        val url: String? = null,
        @SerialName("id")
        val id: String? = null
    )

    @Serializable
    data class Pagination(
        @SerialName("count")
        val count: Int?, // 100
        @SerialName("limit")
        val limit: Int?, // 100
        @SerialName("offset")
        val offset: Int?, // 0
        @SerialName("total")
        val total: Int? // 4704
    )
}