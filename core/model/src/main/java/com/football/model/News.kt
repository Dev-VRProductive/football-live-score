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
        val author: String?, // Aayushman Vishwanathan
        @SerialName("category")
        val category: String?, // sports
        @SerialName("country")
        val country: String?, // us
        @SerialName("description")
        val description: String?, // Retired Indian cricketer Ravichandran Ashwin-led Dindigul Dragons (DD) have been shockingly accused of ball tampering by Siechem Madurai Panthers (SMP) following their Tamil Nadu Premier League (TNPL)
        @SerialName("image")
        val image: String?, // https://staticc.sportskeeda.com/editor/2025/06/2d103-17500760377226-1920.jpg
        @SerialName("language")
        val language: String?, // en
        @SerialName("published_at")
        val publishedAt: String?, // 2025-06-16T13:00:18+00:00
        @SerialName("source")
        val source: String?, // Sportskeeda
        @SerialName("title")
        val title: String?, // Ravichandran Ashwin and co. shockingly accused of ball tampering after SMP vs DD TNPL 2025 match
        @SerialName("content")
        val content: String?,
        @SerialName("url")
        val url: String?, // https://www.sportskeeda.com/cricket/news-ravichandran-ashwin-co-shockingly-accused-ball-tampering-smp-vs-dd-tnpl-2025-match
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