package com.football.data.repository.video

import com.football.model.YoutubeVideo
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class VideoRepositoryImpl @Inject constructor(
    private val networkDataSource: NiaNetworkDataSource
) : VideoRepository {

    override fun getVideos(type: String, id: String, query: String?, isShorts: Boolean?): Flow<List<YoutubeVideo>> = flow {
        // Emit the fetched list
        try {
            val response = networkDataSource.getYouTubeVideos(type, id, query, isShorts)
            emit(response)
        } catch (e: Exception) {
            // Emitting empty list on error for simplicity, or handle via Result class
            emit(emptyList())
        }
    }

    override fun getVideoHub(): Flow<Map<String, List<YoutubeVideo>>> = flow {
        try {
            val response = networkDataSource.getYouTubeVideoHub()
            emit(response)
        } catch (e: Exception) {
            emit(emptyMap())
        }
    }
}
