package com.football.model


import com.google.gson.annotations.SerializedName

data class News(
    @SerializedName("data")
    val `data`: List<Data?> = arrayListOf(),
    @SerializedName("pagination")
    val pagination: Pagination?
) {
    data class Data(
        @SerializedName("author")
        val author: String?, // Aayushman Vishwanathan
        @SerializedName("category")
        val category: String?, // sports
        @SerializedName("country")
        val country: String?, // us
        @SerializedName("description")
        val description: String?, // Retired Indian cricketer Ravichandran Ashwin-led Dindigul Dragons (DD) have been shockingly accused of ball tampering by Siechem Madurai Panthers (SMP) following their Tamil Nadu Premier League (TNPL)
        @SerializedName("image")
        val image: String?, // https://staticc.sportskeeda.com/editor/2025/06/2d103-17500760377226-1920.jpg
        @SerializedName("language")
        val language: String?, // en
        @SerializedName("published_at")
        val publishedAt: String?, // 2025-06-16T13:00:18+00:00
        @SerializedName("source")
        val source: String?, // Sportskeeda
        @SerializedName("title")
        val title: String?, // Ravichandran Ashwin and co. shockingly accused of ball tampering after SMP vs DD TNPL 2025 match
        @SerializedName("url")
        val url: String? // https://www.sportskeeda.com/cricket/news-ravichandran-ashwin-co-shockingly-accused-ball-tampering-smp-vs-dd-tnpl-2025-match
    )

    data class Pagination(
        @SerializedName("count")
        val count: Int?, // 100
        @SerializedName("limit")
        val limit: Int?, // 100
        @SerializedName("offset")
        val offset: Int?, // 0
        @SerializedName("total")
        val total: Int? // 4704
    )
}