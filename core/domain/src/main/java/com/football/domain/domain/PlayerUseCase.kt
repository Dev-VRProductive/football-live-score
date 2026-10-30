package com.football.domain.domain

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.football.common.PlayerStats
import com.football.common.extensions.execute
import com.football.common.result.Result
import com.football.domain.repository.PlayerRepository
import com.football.model.PlayerProfile
import com.football.model.PlayerQuery
import com.football.model.PlayerSeasons
import com.football.model.PlayerSquad
import com.football.model.PlayerStatistics
import com.football.model.SuggestedPlayers
import com.football.model.TopPlayerStats
import com.football.model.TransferQuery
import com.football.model.Transfers
import com.football.model.TrophyQuery
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class PlayerUseCase @Inject constructor(private val playerRepository: PlayerRepository) {

    fun getPlayerSeason(player: String) = flow {
        mapPlayerSeason(player)
    }.execute()


    private suspend fun FlowCollector<Result.Success<PlayerSeasons>>.mapPlayerSeason(player: String) {
        val response = playerRepository.getPlayerSeason(player)
        emit(Result.Success(response))
    }


    fun getProfile(query: PlayerQuery) = flow {
        mapProfile(query)
    }.execute()

    private suspend fun FlowCollector<Result.Success<PlayerProfile>>.mapProfile(query: PlayerQuery) {
        val response = playerRepository.getPlayersProfile(query)
        emit(Result.Success(response))
    }

    fun getPlayerStatistics(query: PlayerQuery) = flow {
        mapPlayerStatistics(query)
    }.execute()


    fun getLeaguePlayerStatistics(query: PlayerQuery) = flow {
        mapLeaguePlayerStatistics(query)
    }.execute()

    fun loadPlayerStats(query: PlayerQuery): Flow<PagingData<PlayerStatistics.Response>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { PlayerStatisticsPagingSource(playerRepository, query) }
        ).flow
    }

    private suspend fun FlowCollector<Result.Success<HashMap<Int, List<TopPlayerStats>?>>>.mapLeaguePlayerStatistics(
        query: PlayerQuery
    ) {
        val response = playerRepository.getPlayerStatistics(query)
        var playerStats = hashMapOf<Int, List<TopPlayerStats>?>()

        PlayerStats.entries.forEach { statType ->
            playerStats[statType.displayItem] = response.response?.map {
                when (statType) {
                    PlayerStats.TOP_SCORES -> {
                        TopPlayerStats(
                            player = it?.player,
                            team = it?.statistics?.firstOrNull()?.team,
                            itemCount = it?.statistics?.firstOrNull()?.goals?.total
                        )

                    }

                    PlayerStats.ASSISTS -> {
                        TopPlayerStats(
                            player = it?.player,
                            team = it?.statistics?.firstOrNull()?.team,
                            itemCount = it?.statistics?.firstOrNull()?.goals?.assists
                        )

                    }

                    PlayerStats.GOAL_ASSISTS -> {
                        TopPlayerStats(
                            player = it?.player,
                            team = it?.statistics?.firstOrNull()?.team,
                            itemCount = it?.statistics?.firstOrNull()?.goals?.assists
                        )

                    }

                    PlayerStats.TOP_SAVES -> {
                        TopPlayerStats(
                            player = it?.player,
                            team = it?.statistics?.firstOrNull()?.team,
                            itemCount = it?.statistics?.firstOrNull()?.goals?.saves
                        )

                    }

                    PlayerStats.TOP_PASSES -> {
                        TopPlayerStats(
                            player = it?.player,
                            team = it?.statistics?.firstOrNull()?.team,
                            itemCount = it?.statistics?.firstOrNull()?.passes?.total
                        )

                    }

                    PlayerStats.ACCURATE_PASSES -> {
                        TopPlayerStats(
                            player = it?.player,
                            team = it?.statistics?.firstOrNull()?.team,
                            itemCount = it?.statistics?.firstOrNull()?.passes?.accuracy
                        )

                    }

                    PlayerStats.FOUL_COMMITED -> {
                        TopPlayerStats(
                            player = it?.player,
                            team = it?.statistics?.firstOrNull()?.team,
                            itemCount = it?.statistics?.firstOrNull()?.fouls?.committed
                        )

                    }

                    PlayerStats.TOP_TACKLES -> {
                        TopPlayerStats(
                            player = it?.player,
                            team = it?.statistics?.firstOrNull()?.team,
                            itemCount = it?.statistics?.firstOrNull()?.tackles?.total
                        )

                    }

                    PlayerStats.TOP_DRIBBLES_SUCCESS -> {
                        TopPlayerStats(
                            player = it?.player,
                            team = it?.statistics?.firstOrNull()?.team,
                            itemCount = it?.statistics?.firstOrNull()?.dribbles?.success
                        )

                    }

                    PlayerStats.TOP_DUELS_WON -> {
                        TopPlayerStats(
                            player = it?.player,
                            team = it?.statistics?.firstOrNull()?.team,
                            itemCount = it?.statistics?.firstOrNull()?.duels?.total
                        )

                    }

                    PlayerStats.RED_CARDS -> {
                        TopPlayerStats(
                            player = it?.player,
                            team = it?.statistics?.firstOrNull()?.team,
                            itemCount = it?.statistics?.firstOrNull()?.cards?.red
                        )

                    }

                    PlayerStats.YELLOW_CARDS -> {
                        TopPlayerStats(
                            player = it?.player,
                            team = it?.statistics?.firstOrNull()?.team,
                            itemCount = it?.statistics?.firstOrNull()?.cards?.yellow
                        )

                    }
                }
            }
        }
        playerStats.keys.forEach { key ->
            playerStats[key] = playerStats[key]
                ?.filter { it.itemCount != null }  // Remove null or zero itemCount
                ?.sortedByDescending { it.itemCount ?: 0 }  // Sort in descending order
                ?.take(5)  // Take top 5
        }

        emit(Result.Success(playerStats))
    }

    private suspend fun FlowCollector<Result.Success<PlayerStatistics>>.mapPlayerStatistics(query: PlayerQuery) {
        val response = playerRepository.getPlayerStatistics(query)

        emit(Result.Success(response))
    }

    fun getPlayerTransfers(query: TransferQuery) = flow {
        mapPlayerTransfers(query)
    }.execute()

    private suspend fun FlowCollector<Result.Success<Transfers>>.mapPlayerTransfers(query: TransferQuery) {
        val response = playerRepository.getPlayerTransfers(query)
        emit(Result.Success(response))
    }

    fun getPlayerSquad(query: PlayerQuery) = flow {
        mapPlayerSquad(query)
    }.execute()

    private suspend fun FlowCollector<Result.Success<PlayerSquad>>.mapPlayerSquad(query: PlayerQuery) {
        val response = playerRepository.getPlayerSquad(query)
        emit(Result.Success(response))
    }

    fun getTrophies(player: String) = flow {
        mapTrophies(player)
    }.execute()

    private suspend fun FlowCollector<Result.Success<com.football.model.Trophies>>.mapTrophies(
        player: String
    ) {
        val response = playerRepository.getTrophies(TrophyQuery(player = player.toIntOrNull()))
        emit(Result.Success(response))
    }

    fun getSuggestedPlayers() = flow {
        mapSuggestedPlayers()
    }.execute()

    private suspend fun FlowCollector<Result<SuggestedPlayers>>.mapSuggestedPlayers() {
        try {
            val response = playerRepository.getSuggestedPlayers()
            emit(response)
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    suspend fun getListingAdUnit() = playerRepository.getDetailAdUnit()

    fun getAvailablePlayerSeasons(): List<Int> {
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        return (currentYear downTo 2012).toList()
    }

    fun getPlayerProfileStats(playerId: Int, season: Int): Flow<Result<PlayerStatistics.Response?>> = flow {
        emit(Result.Loading())
        getPlayerStatistics(PlayerQuery(id = playerId, season = season)).collect { result ->
            when (result) {
                is Result.Success -> {
                    val item = result.data.response?.firstOrNull()
                    if (item != null) {
                        emit(Result.Success(item))
                    } else {
                        emit(Result.Error(Exception("Player stats not found")))
                    }
                }
                is Result.Error -> emit(Result.Error(result.exception))
                is Result.Loading -> emit(Result.Loading())
            }
        }
    }


    class PlayerStatisticsPagingSource(
        private val playerRepository: PlayerRepository,
        private val query: PlayerQuery
    ) : PagingSource<Int, PlayerStatistics.Response>() {

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, PlayerStatistics.Response> {
            return try {
                val page = params.key ?: 1
                val newQuery = query.copy(page = page)

                val response = playerRepository.getPlayerStatistics(newQuery)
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
}
