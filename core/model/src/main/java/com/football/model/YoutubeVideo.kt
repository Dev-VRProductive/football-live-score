package com.football.model

import kotlinx.serialization.Serializable

@Serializable
data class YoutubeVideo(
    val videoId: String,
    val title: String,
    val thumbnailUrl: String,
    val publishedAt: String,
    val channelTitle: String
)
