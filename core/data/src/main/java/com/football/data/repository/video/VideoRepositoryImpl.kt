package com.football.data.repository.video

import com.football.datastore.keys.PreferencesKeys
import com.football.model.AdUnit
import com.football.model.YoutubeVideo
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.score.database.FootKickDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class VideoRepositoryImpl @Inject constructor(
    private val networkDataSource: NiaNetworkDataSource,
    private val footKickDatabase: FootKickDatabase
) : VideoRepository {

    override fun getVideos(
        type: String,
        id: String,
        query: String?,
        isShorts: Boolean?
    ): Flow<List<YoutubeVideo>> = flow {
        // Emit the fetched list
        try {
            val response = networkDataSource.getYouTubeVideos(type, id, query, isShorts)
            emit(response)
        } catch (e: Exception) {
            // Emitting empty list on error for simplicity, or handle via Result class
            emit(emptyList())
        }
    }.flowOn(Dispatchers.IO)

    override fun getVideoHub(): Flow<Map<String, List<YoutubeVideo>>> = flow {
        try {
            val response = networkDataSource.getYouTubeVideoHub()
            emit(response)
        } catch (e: Exception) {
            emit(emptyMap())
        }
    }.flowOn(Dispatchers.IO)

    override fun getShortsAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.SHORTS_AD_UNIT)
            .map { it?.toDomain() }
            .flowOn(Dispatchers.IO)
    }
}

private fun com.football.score.database.model.AdUnit.toDomain() = AdUnit(
    adUnit = adUnit,
    key = key,
    adType = adType,
    refreshRate = refreshRate,
    secondaryValue = secondaryValue,
    mediators = mediators?.map { m ->
        com.football.model.AdMediator(
            id = m.id ?: "",
            unitId = m.unit_id,
            role = m.role,
            priority = m.priority,
            isBidding = m.is_bidding
        )
    } ?: emptyList()
)
