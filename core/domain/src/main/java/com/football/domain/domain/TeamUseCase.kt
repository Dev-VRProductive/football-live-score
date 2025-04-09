package com.football.domain.domain

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.football.common.extensions.execute
import com.football.common.result.Result
import com.football.data.Param
import com.football.data.Param.PAGE
import com.football.data.repository.team.TeamRepository
import com.football.model.PlayerSquad
import com.football.model.SuggestedTeams
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.Transfers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class TeamUseCase @Inject constructor(
    private val teamRepository: TeamRepository,
) {

    fun getTeams(hashMap: HashMap<String, Any>) = flow {
        mapResponse(hashMap)
    }.execute()

    fun getCountryTeams(searchQuery: String, country: String?) = flow {
        val params: HashMap<String, Any> = hashMapOf()

        if (searchQuery.trim().isNotEmpty() && searchQuery.length > 3) {
            params[Param.SEARCH] = searchQuery // Add search query if not empty
        } else {
            params[Param.COUNTRY] = country ?: "Brazil"
        }
        mapResponse(params)
    }.execute()

    fun getTeamsById(hashMap: HashMap<String, Any>): Flow<Result<Teams>> = flow {
        emit(Result.Loading())
        try {
            // Attempt to get leagues from DataStore
            val networkLeagues =
                teamRepository.getTeams(hashMap)
            emit(Result.Success(networkLeagues))
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }


    fun getCurrentTeams(
        searchQuery: String
    ): Flow<PagingData<Teams.Response>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                TeamLeaguesPagingSource(
                    teamRepository,
                    searchQuery
                )
            }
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
        private val searchQuery: String
    ) : PagingSource<Int, Teams.Response>() {
        private var currentIndex = -1
        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Teams.Response> {
            return try {
                val hashMap = HashMap<String, Any>()
                currentIndex++
                val page = params.key ?: 1

                if (searchQuery.isNotEmpty()) {
                    hashMap[Param.SEARCH] = searchQuery
                }
                hashMap[PAGE] = page
                val response = teamRepository.getTeams(hashMap)
                LoadResult.Page(
                    data = response.response as List<Teams.Response>,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (response.response.isEmpty() == true) null else page + 1
                )
            } catch (e: Exception) {
                LoadResult.Error(e)
            }
        }

        override fun getRefreshKey(state: PagingState<Int, Teams.Response>): Int? {
            return state.anchorPosition?.let { position ->
                state.closestPageToPosition(position)?.prevKey?.plus(1)
                    ?: state.closestPageToPosition(position)?.nextKey?.minus(1)
            }
        }

    }

    private suspend fun FlowCollector<Result.Success<Pair<Transfers, PlayerSquad>>>.mapTeamTransferResponse(
        hashMap: HashMap<String, Any>
    ) {
        val response = teamRepository.getTeamTransfers(hashMap)
        val squad = teamRepository.getSquads(hashMap)

        response.response?.map { transfers ->
            val player = squad.response.map { player ->
                player?.players?.firstOrNull { it?.id == transfers?.player?.id }
            }.firstOrNull()
            transfers?.player?.apply {
                photo = player?.photo
                number = player?.number
            }
            transfers
        }
        response.response = response.response?.reversed()
        emit(Result.Success(Pair(response, squad)))
    }


    fun getSuggestedTeams() = flow {
        mapSuggestedTeamsResponse()
    }.execute()

    private suspend fun FlowCollector<Result.Success<SuggestedTeams>>.mapSuggestedTeamsResponse() {
        val response = teamRepository.getSuggestedTeams()
        emit(Result.Success(response))
    }

    suspend fun getDetailAdUnit() = teamRepository.getDetailAdUnit()


}