package com.football.domain.domain

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.football.common.extensions.execute
import com.football.common.result.Result
import com.football.domain.repository.TeamRepository
import com.football.model.PlayerQuery
import com.football.model.PlayerSquad
import com.football.model.SuggestedTeams
import com.football.model.Team
import com.football.model.TeamQuery
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.TransferQuery
import com.football.model.Transfers
import com.football.model.TrophyQuery
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class TeamUseCase @Inject constructor(
    private val teamRepository: TeamRepository,
) {

    fun getTeams(query: TeamQuery) = flow {
        mapResponse(query)
    }.execute()

    fun getTrophies(teamId: String) = flow {
        mapTrophies(teamId)
    }.execute()

    private suspend fun FlowCollector<Result.Success<com.football.model.Trophies>>.mapTrophies(
        teamId: String
    ) {
        val response = teamRepository.getTrophies(
            TrophyQuery(
                team = teamId.toIntOrNull()
            )
        )
        emit(Result.Success(response))
    }

    fun getTeamsByCountry(country: String) = flow {
        mapResponse(TeamQuery(country = country))
    }.execute()

    fun searchTeams(query: String) = flow {
        mapResponse(TeamQuery(search = query))
    }.execute()

    fun getTeamsById(query: TeamQuery): Flow<Result<Teams>> = flow {
        emit(Result.Loading())
        try {
            // Attempt to get leagues from DataStore
            val networkLeagues =
                teamRepository.getTeams(query)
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

    private suspend fun FlowCollector<Result.Success<Teams>>.mapResponse(query: TeamQuery) {
        val response = teamRepository.getTeams(query)
        emit(Result.Success(response))
    }


    fun getTeamStats(query: TeamQuery) = flow {
        mapStatsResponse(query)
    }.execute()


    private suspend fun FlowCollector<Result.Success<TeamStats>>.mapStatsResponse(query: TeamQuery) {
        val response = teamRepository.getTeamStatistics(query)
        emit(Result.Success(response))
    }

    suspend fun getTeamCoach(teamId: Int) = teamRepository.getTeamCoachs(teamId)

    fun getTeamTransfers(query: TransferQuery) = flow {
        mapTeamTransferResponse(query)
    }.execute()

    class TeamLeaguesPagingSource(
        private val teamRepository: TeamRepository,
        private val searchQuery: String
    ) : PagingSource<Int, Teams.Response>() {
        private var currentIndex = -1
        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Teams.Response> {
            return try {
                currentIndex++
                val page = params.key ?: 1

                val query = TeamQuery(
                    search = if (searchQuery.isNotEmpty()) searchQuery else null,
                    page = page
                )

                val response = teamRepository.getTeams(query)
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
        query: TransferQuery
    ) {
        val response = teamRepository.getTeamTransfers(query)
        // Construct PlayerQuery from TransferQuery (assuming team ID is matching)
        // TransferQuery has 'team' (Int). PlayerQuery has 'team' (String).
        val playerQuery = PlayerQuery(teamId = query.team)

        val squad = teamRepository.getSquads(playerQuery)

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

    fun formatPlayerIdsConcat(players: List<com.football.model.Player?>?, maxItems: Int = 20): String {
        val playerIds = players?.take(maxItems)?.filterNotNull()?.map { it.id?.toString() ?: "" }
        return playerIds?.joinToString("-") ?: ""
    }

    fun mergeSuggestedTeams(bootstrapTeams: List<Team>, networkTeams: List<Team>): List<Team> {
        return (bootstrapTeams + networkTeams).distinctBy { it.id }
    }
}