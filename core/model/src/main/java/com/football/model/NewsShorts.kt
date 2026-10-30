package com.football.model

enum class NewsViewMode {
    FEED,
    SHORTS
}

sealed interface NewsShortsItem {
    data class Article(val data: News.Data) : NewsShortsItem
    data class Ad(
        val adUnit: AdUnit,
        val id: String = java.util.UUID.randomUUID().toString()
    ) : NewsShortsItem
}
