package com.football.domain.repository

import com.football.model.AdUnit
import com.football.model.YoutubeVideo
import kotlinx.coroutines.flow.Flow

interface VideoRepository {
    /**
     * Fetches YouTube videos from the cached backend endpoint.
     * @param type e.g., "match", "league", "team", "player", or "trending"
     * @param id e.g., "123" or "global"
     * @param query e.g. "Latest Highlights"
     */
    fun getVideos(
        type: String,
        id: String,
        query: String? = null,
        isShorts: Boolean? = null
    ): Flow<List<YoutubeVideo>>

    /**
     * Fetches categorized YouTube videos for the Video Hub.
     */
    fun getVideoHub(): Flow<Map<String, List<YoutubeVideo>>>

    /**
     * Retrieves the Shorts AdUnit configuration.
     */
    fun getShortsAdUnit(): Flow<AdUnit?>
}
