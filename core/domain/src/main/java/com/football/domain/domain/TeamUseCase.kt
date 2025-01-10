package com.football.domain.domain

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.football.common.extensions.execute
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.data.Param
import com.football.data.repository.datastore.DataStoreRepository
import com.football.data.repository.following.FollowingRepository
import com.football.data.repository.team.TeamRepository
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.Transfers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import java.time.Year
import java.util.Locale
import javax.inject.Inject

class TeamUseCase @Inject constructor(private val teamRepository: TeamRepository,private var dataStoreRepository: DataStoreRepository,private val followingRepository: FollowingRepository) {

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


    fun getCurrentTeams(countries:List<String>) : Flow<PagingData<Teams.Response>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { TeamLeaguesPagingSource(teamRepository,countries) }
        ).flow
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
    class TeamLeaguesPagingSource(
        private val teamRepository: TeamRepository,
        private val leaguesId:List<String>
    ) : PagingSource<String, Teams.Response>() {
        private var currentIndex= -1
        override suspend fun load(params: LoadParams<String>): LoadResult<String, Teams.Response> {
            return try {
                val hashMap =HashMap<String,Any>()
                currentIndex++
                hashMap[Param.COUNTRY] = leaguesId[currentIndex]

                val response = teamRepository.getTeams(hashMap)
                LoadResult.Page(
                    data = response.response as List<Teams.Response>,
                    prevKey = if (currentIndex == 0) null else leaguesId[currentIndex - 1],
                    nextKey = if (response.response.isEmpty()) null else if (currentIndex>=leaguesId.size) null else leaguesId[currentIndex + 1]
                )
            } catch (e: Exception) {
                LoadResult.Error(e)
            }
        }

        override fun getRefreshKey(state: PagingState<String, Teams.Response>): String? {
            return null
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