package com.football.domain.domain

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.football.common.extensions.execute
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.data.Param
import com.football.data.repository.datastore.DataStoreRepository
import com.football.data.repository.player.PlayerRepository
import com.football.data.repository.team.TeamRepository
import com.football.model.PlayerStatistics
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.Transfers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class TeamUseCase @Inject constructor(private val teamRepository: TeamRepository,private var dataStoreRepository: DataStoreRepository) {

    fun getTeams(hashMap: HashMap<String, Any>) = flow {
        mapResponse(hashMap)
    }.execute()

    fun getTeamsById(hashMap: HashMap<String, Any>): Flow<Result<Teams>> = flow {
        emit(Result.Loading())
        try {
            // Attempt to get leagues from DataStore
            val cachedLeagues = dataStoreRepository.getTeamInfo(teamId = hashMap[Param.ID].toStringOrEmpty())
            // Check if cached leagues are available
            cachedLeagues.firstOrNull()?.let {
                emit(Result.Success(it))
                return@flow
            }

            // Fetch leagues from network
            val networkLeagues =
                teamRepository.getTeams(hashMap) // Assuming this returns Flow<Result<Leagues>>
            dataStoreRepository.saveTeamInfo(networkLeagues)
            emit(Result.Success(networkLeagues))

        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    private suspend fun FlowCollector<Result.Success<Teams>>.mapResponse(hashMap: HashMap<String, Any>) {
        val response = teamRepository.getTeams(hashMap)
        emit(Result.Success(response))
    }


    fun getTeamStats(hashMap: HashMap<String, Any>) = flow {
        mapStatsResponse(hashMap)
    }.execute()


    private suspend fun FlowCollector<Result.Success<TeamStats>>.mapStatsResponse(hashMap: HashMap<String, Any>) {
        val response = teamRepository.getTeamStatistics(hashMap)
        emit(Result.Success(response))
    }

    suspend fun getTeamCoach(teamId: Int) = teamRepository.getTeamCoachs(teamId)

    fun getTeamTransfers(hashMap: HashMap<String, Any>) = flow {
        mapTeamTransferResponse(hashMap)
    }.execute()

    class TeamMatchesPagingSource(
        private val playerRepository: PlayerRepository,
        private val hashMap: HashMap<String, Any>
    ) : PagingSource<Int, PlayerStatistics.Response>() {

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, PlayerStatistics.Response> {
            return try {
                val page = params.key ?: 1
                hashMap["page"] = page

                val response = playerRepository.getPlayerStatistics(hashMap)
                LoadResult.Page(
                    data = response.response as List<PlayerStatistics.Response>,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (response.response?.isEmpty() == true) null else page + 1
                )
            } catch (e: Exception) {
                LoadResult.Error(e)
            }
        }

        override fun getRefreshKey(state: PagingState<Int, PlayerStatistics.Response>): Int? {
            return state.anchorPosition?.let { position ->
                state.closestPageToPosition(position)?.prevKey?.plus(1)
                    ?: state.closestPageToPosition(position)?.nextKey?.minus(1)
            }
        }

    }

    private suspend fun FlowCollector<Result.Success<Transfers>>.mapTeamTransferResponse(hashMap: HashMap<String, Any>) {
        val response = teamRepository.getTeamTransfers(hashMap)
        emit(Result.Success(response))
    }

    fun getTeamSquads(hashMap: HashMap<String, Any>) = flow {
        emit(Result.Loading())
        try {
            // Attempt to get leagues from DataStore
            val cachedLeagues = dataStoreRepository.getTeamSquadInfo(teamId = hashMap[Param.TEAM].toStringOrEmpty())
            // Check if cached leagues are available
            cachedLeagues.firstOrNull()?.let {
                emit(Result.Success(it))
                return@flow
            }

            // Fetch leagues from network
            val networkLeagues =
                teamRepository.getSquads(hashMap) // Assuming this returns Flow<Result<Leagues>>
            dataStoreRepository.saveTeamSquadInfo(networkLeagues)
            emit(Result.Success(networkLeagues))

        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }



}