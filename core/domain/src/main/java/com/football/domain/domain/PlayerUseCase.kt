package com.football.domain.domain

import com.football.common.PlayerStats
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.football.common.extensions.execute
import com.football.common.result.Result
import com.football.data.Param
import com.football.data.Param.PAGE
import com.football.data.repository.player.PlayerRepository
import com.football.model.PlayerProfile
import com.football.model.PlayerSeasons
import com.football.model.PlayerSquad
import com.football.model.PlayerStatistics
import com.football.model.PlayerTeams
import com.football.model.TopPlayerStats
import com.football.model.Transfers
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


    fun getProfile(hashMap: HashMap<String, Any>) = flow {
        mapProfile(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<PlayerProfile>>.mapProfile(hashMap: HashMap<String, Any>) {
        val response = playerRepository.getPlayersProfile(hashMap)
        emit(Result.Success(response))
    }

    fun getPlayerStatistics(hashMap: HashMap<String, Any>) = flow {
        mapPlayerStatistics(hashMap)
    }.execute()



    fun getLeaguePlayerStatistics(hashMap: HashMap<String, Any>) = flow {
        mapLeaguePlayerStatistics(hashMap)
    }.execute()

    fun loadPlayerStats(hashMap: HashMap<String, Any>): Flow<PagingData<PlayerStatistics.Response>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { PlayerStatisticsPagingSource(playerRepository, hashMap) }
        ).flow
    }

    private suspend fun FlowCollector<Result.Success<HashMap<Int, List<TopPlayerStats>?>>>.mapLeaguePlayerStatistics(hashMap: HashMap<String, Any>) {
        val response = playerRepository.getPlayerStatistics(hashMap)
        var playerStats = hashMapOf<Int, List<TopPlayerStats>?>()

        PlayerStats.entries.forEach { statType->
            playerStats[statType.displayItem] = response.response?.map {
                when(statType){
                    PlayerStats.TOP_SCORES -> {
                        TopPlayerStats(player = it?.player, team = it?.statistics?.firstOrNull()?.team, itemCount = it?.statistics?.firstOrNull()?.goals?.total)

                    }
                    PlayerStats.ASSISTS -> {
                        TopPlayerStats(player = it?.player, team = it?.statistics?.firstOrNull()?.team, itemCount = it?.statistics?.firstOrNull()?.goals?.assists)

                    }
                    PlayerStats.GOAL_ASSISTS -> {
                        TopPlayerStats(player = it?.player, team = it?.statistics?.firstOrNull()?.team, itemCount = it?.statistics?.firstOrNull()?.goals?.assists)

                    }
                    PlayerStats.TOP_SAVES -> {
                        TopPlayerStats(player = it?.player, team = it?.statistics?.firstOrNull()?.team, itemCount = it?.statistics?.firstOrNull()?.goals?.saves)

                    }
                    PlayerStats.TOP_PASSES -> {
                        TopPlayerStats(player = it?.player, team = it?.statistics?.firstOrNull()?.team, itemCount = it?.statistics?.firstOrNull()?.passes?.total)

                    }
                    PlayerStats.ACCURATE_PASSES -> {
                        TopPlayerStats(player = it?.player, team = it?.statistics?.firstOrNull()?.team, itemCount = it?.statistics?.firstOrNull()?.passes?.accuracy)

                    }
                    PlayerStats.FOUL_COMMITED -> {
                        TopPlayerStats(player = it?.player, team = it?.statistics?.firstOrNull()?.team, itemCount = it?.statistics?.firstOrNull()?.fouls?.committed)

                    }
                    PlayerStats.TOP_TACKLES -> {
                        TopPlayerStats(player = it?.player, team = it?.statistics?.firstOrNull()?.team, itemCount = it?.statistics?.firstOrNull()?.tackles?.total)

                    }
                    PlayerStats.TOP_DRIBBLES_SUCCESS ->{
                        TopPlayerStats(player = it?.player, team = it?.statistics?.firstOrNull()?.team, itemCount = it?.statistics?.firstOrNull()?.dribbles?.success)

                    }
                    PlayerStats.TOP_DUELS_WON -> {
                        TopPlayerStats(player = it?.player, team = it?.statistics?.firstOrNull()?.team, itemCount = it?.statistics?.firstOrNull()?.duels?.total)

                    }
                    PlayerStats.RED_CARDS -> {
                        TopPlayerStats(player = it?.player, team = it?.statistics?.firstOrNull()?.team, itemCount = it?.statistics?.firstOrNull()?.cards?.red)

                    }
                    PlayerStats.YELLOW_CARDS -> {
                        TopPlayerStats(player = it?.player, team = it?.statistics?.firstOrNull()?.team, itemCount = it?.statistics?.firstOrNull()?.cards?.yellow)

                    }
                }
            }
        }
        playerStats.keys.forEach { key ->
            playerStats[key] = playerStats[key]
                ?.filter { it.itemCount != null}  // Remove null or zero itemCount
                ?.sortedByDescending { it.itemCount ?: 0 }  // Sort in descending order
                ?.take(5)  // Take top 5
        }

        emit(Result.Success(playerStats))
    }

    private suspend fun FlowCollector<Result.Success<PlayerStatistics>>.mapPlayerStatistics(hashMap: HashMap<String, Any>) {
        val response = playerRepository.getPlayerStatistics(hashMap)

        emit(Result.Success(response))
    }

    fun getPlayerTransfers(hashMap: HashMap<String, Any>) = flow {
        mapPlayerTransfers(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<Transfers>>.mapPlayerTransfers(hashMap: HashMap<String, Any>) {
        val response = playerRepository.getPlayerTransfers(hashMap)
        emit(Result.Success(response))
    }

    fun getPlayerSquad(hashMap: HashMap<String, Any>) = flow {
        mapPlayerSquad(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<PlayerSquad>>.mapPlayerSquad(hashMap: HashMap<String, Any>) {
        val response = playerRepository.getPlayerSquad(hashMap)
        emit(Result.Success(response))
    }

    fun getPlayerTeams(hashMap: HashMap<String, Any>) = flow {
        mapPlayerTeams(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<PlayerTeams>>.mapPlayerTeams(hashMap: HashMap<String, Any>) {
        val response = playerRepository.getPlayerTeam(hashMap)
        emit(Result.Success(response))
    }

    fun getPlayersForTeams(teamId: List<Int>) : Flow<PagingData<PlayerSquad.Response>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { PlayerTeamPagingSource(playerRepository, teamId) }
        ).flow
    }

    class PlayerTeamPagingSource(
        private val playerRepository: PlayerRepository,
        private val teamsId:List<Int>
    ) : PagingSource<Int, PlayerSquad.Response>() {
        private var currentIndex= -1
        override suspend fun load(params: LoadParams<Int>): LoadResult<Int,PlayerSquad.Response> {
            return try {
                val hashMap =HashMap<String,Any>()
                currentIndex++
                hashMap[Param.TEAM] = teamsId[currentIndex]

                val response = playerRepository.getPlayerSquad(hashMap)
                LoadResult.Page(
                    data = response.response,
                    prevKey = if (currentIndex == 0) null else teamsId[currentIndex - 1],
                    nextKey = if (response.response.isEmpty()==true) null else if (currentIndex >= teamsId.size) null else teamsId[currentIndex + 1]
                )
            } catch (e: Exception) {
                LoadResult.Error(e)
            }
        }

        override fun getRefreshKey(state: PagingState<Int, PlayerSquad.Response>): Int? {
            return state.anchorPosition?.let { position ->
                state.closestPageToPosition(position)?.prevKey?.plus(1)
                    ?: state.closestPageToPosition(position)?.nextKey?.minus(1)
            }
        }

    }
    suspend fun getPlayerTopScores(hashMap: HashMap<String, Any>) =
        playerRepository.getPlayerTopScores(hashMap)

    suspend fun getPlayerTopAssists(hashMap: HashMap<String, Any>) =
        playerRepository.getPlayerTopAssists(hashMap)

    suspend fun getPlayerTopYellowCard(hashMap: HashMap<String, Any>) =
        playerRepository.getPlayerTopYellowCard(hashMap)

    suspend fun getPlayerTopRedCard(hashMap: HashMap<String, Any>) =
        playerRepository.getPlayerTopRedCard(hashMap)

    class PlayerStatisticsPagingSource(
        private val playerRepository: PlayerRepository,
        private val hashMap: HashMap<String, Any>
    ) : PagingSource<Int, PlayerStatistics.Response>() {

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, PlayerStatistics.Response> {
            return try {
                val page = params.key ?: 1
                hashMap[PAGE] = page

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
}
