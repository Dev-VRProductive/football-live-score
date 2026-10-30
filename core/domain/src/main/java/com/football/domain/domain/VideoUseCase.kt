package com.football.domain.domain

import com.football.domain.repository.VideoRepository
import com.football.model.AdUnit
import com.football.model.YoutubeVideo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class VideoUseCase @Inject constructor(
    private val videoRepository: VideoRepository
) {
    fun getVideos(
        type: String,
        id: String,
        query: String? = null,
        isShorts: Boolean? = null
    ): Flow<List<YoutubeVideo>> = videoRepository.getVideos(type, id, query, isShorts)

    fun getVideoHub(): Flow<Map<String, List<YoutubeVideo>>> =
        videoRepository.getVideoHub()

    fun getShortsAdUnit(): Flow<AdUnit?> =
        videoRepository.getShortsAdUnit()
}
