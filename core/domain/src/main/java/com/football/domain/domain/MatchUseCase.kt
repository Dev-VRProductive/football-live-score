package com.football.domain.domain

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.football.common.MatchStats
import com.football.common.extensions.callApiEveryMinute
import com.football.common.extensions.execute
import com.football.common.extensions.shouldShowEventsTab
import com.football.common.extensions.shouldShowLineupTab
import com.football.common.extensions.shouldShowPredictionsTab
import com.football.common.extensions.stringToIntArraySafe
import com.football.common.extensions.toDateFormat
import com.football.common.extensions.toIntOrZero
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.data.Param
import com.football.data.repository.datastore.DataStoreRepository
import com.football.data.repository.following.FavoriteRepository
import com.football.data.repository.match.MatchRepository
import com.football.data.util.MatchItem
import com.football.data.util.sumIfExist
import com.football.model.AdItem
import com.football.model.FixtureDetail
import com.football.model.FixtureDetail.Response.Lineup.StartXI
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.HideAll
import com.football.model.LeagueDateResponse
import com.football.model.LeagueResponse
import com.football.model.ListItem
import com.football.score.database.model.AdUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.transform
import timber.log.Timber
import javax.inject.Inject

class MatchUseCase @Inject constructor(
    private val matchRepository: MatchRepository,
    private val favoriteRepository: FavoriteRepository,
    private val dataStoreRepository: DataStoreRepository
) {


    private var team1Id: Int = 0

    private val matchStatsSum = hashMapOf<String, Pair<Int, ArrayList<Int>>>()

    fun getTeam1Id() = team1Id
    fun getMatchStatSum(stats: List<FixtureDetail.Response.Statistic?>?): HashMap<Int, Pair<Int, ArrayList<Int>>> {
        if (stats?.isNotEmpty() == true) {
            stats.map {
                it?.statistics?.map { stat ->
                    stat?.type?.let { stateType ->
                        stat.value?.let { stateValue ->
                            val value = stateValue.replace("%", "").replace(".", "").toInt()
                            matchStatsSum[stateType] = Pair(
                                sumIfExist(
                                    matchStatsSum.map { sum -> sum.key to sum.value.first }.toMap(),
                                    stateType,
                                    value
                                ), matchStatsSum[stateType]?.second ?: arrayListOf()
                            )
                            matchStatsSum[stateType]?.second?.add(value)

                        }

                    }
                }
            }

        }
        return remapStats(matchStatsSum)
    }

    private fun remapStats(map: HashMap<String, Pair<Int, ArrayList<Int>>>): HashMap<Int, Pair<Int, ArrayList<Int>>> {

        val temp: java.util.LinkedHashMap<Int, Pair<Int, ArrayList<Int>>> = linkedMapOf()
        MatchStats.entries.forEach { matchStats ->
            if (map.contains(matchStats.key)) {
                temp.put(
                    matchStats.displayResource,
                    Pair(
                        map[matchStats.key]?.first ?: 0,
                        map[matchStats.key]?.second ?: arrayListOf()
                    )
                )
            }

        }
        return temp
    }


    fun getFixtures(hashMap: HashMap<String, Any>) = getHomeMatches(hashMap)
    fun getLeagueFixtures(hashMap: HashMap<String, Any>) = getLeaguesMatches(hashMap)


    fun getMatches(hashMap: HashMap<String, Any>): Flow<PagingData<ListItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { MatchesPagingSource(matchRepository, hashMap) }
        ).flow
    }

    fun getTabsToBeActive(match: FixtureDetail.Response?): List<MatchItem> {
        val tabs = arrayListOf<MatchItem>()
        if (match?.fixture?.status?.short?.shouldShowPredictionsTab() == true) {
            tabs.add(MatchItem.PREDICTIONS)
        }
        if (match?.fixture?.status?.short?.shouldShowEventsTab() == true) {
            tabs.add(MatchItem.EVENTS)
        }
        if (match?.fixture?.status?.short?.shouldShowLineupTab(match.lineups) == true && !match.lineups.isNullOrEmpty() && !match.lineups?.get(
                0
            )?.formation.isNullOrBlank()
        ) {
            tabs.add(MatchItem.LINEUP)
        }
        tabs.add(MatchItem.TABLE)
        if (match?.statistics?.isNotEmpty() == true) {
            tabs.add(MatchItem.STATS)
        }
        tabs.add(MatchItem.H2H)

        return tabs
    }

    fun getHomeMatches(hashMap: HashMap<String, Any>): Flow<Result<List<ListItem>>> = channelFlow {
        try {
            send(Result.Loading())


            val listItems = mutableListOf<ListItem>()
            val fixtures = matchRepository.getFixtures(hashMap).response

            if (hashMap.contains(Param.ID) || hashMap.contains(Param.TEAM) || hashMap.contains(Param.SEASON)) {
                team1Id = fixtures.firstOrNull()?.teams?.home?.id ?: 0
                listItems.addAll(fixtures)
            } else if (hashMap.contains(Param.LEAGUE)) {
                fixtures.groupBy { it.fixture?.date?.toDateFormat() }
                    .forEach { (date, leagueFixtures) ->
                        listItems.add(
                            LeagueDateResponse(
                                date = date,
                                leagueFixtures = leagueFixtures
                            )
                        )
                    }
                listItems.addAll(fixtures)
            } else {
                val favouriteLeaguesList =
                    favoriteRepository.getAllLeagues().firstOrNull() ?: emptyList()
                val favouriteTeamList =
                    favoriteRepository.getAllTeams().firstOrNull() ?: emptyList()
                val favouriteLeagueIds = favouriteLeaguesList.map { it.id }.toSet()
                val favouriteTeamIds = favouriteTeamList.map { it.id }.toSet()
                fixtures.groupBy { it.league }
                    .toList()
                    .sortedWith(compareByDescending { (league, leagueFixtures) ->
                        val isFavouriteLeague = league?.id in favouriteLeagueIds
                        val hasFavouriteTeam = leagueFixtures.any { fixture ->
                            fixture.teams?.home?.id in favouriteTeamIds || fixture.teams?.away?.id in favouriteTeamIds
                        }

                        // Compose a priority: e.g., favorite league = 2, favorite team = 1
                        (if (hasFavouriteTeam) 2 else 0) + (if (isFavouriteLeague) 1 else 0)
                    })
                    .forEach { (league, leagueFixtures) ->
                        listItems.add(
                            LeagueResponse(
                                league = league,
                                leagueFixtures = leagueFixtures
                            )
                        )
                    }
            }

            if (listItems.size > 6 && !isSingleMatch(hashMap)) {
                listItems.add(4, HideAll(-1))
            }

            matchRepository.getListingAdUnit()
                .transform { adUnit ->
                    adUnit?.secondaryValue?.stringToIntArraySafe()?.forEach { position ->
                        if (listItems.size > position) {
                            listItems.add(position, AdItem(-1))
                        }
                    }
                    emit(Result.Success(listItems)) // Emit the final list
                }
                .collect { send(it) }

        } catch (e: Exception) {
            Timber.e(e)
            send(Result.Error(e))
        }
    }.flowOn(Dispatchers.IO).catch {
        Timber.e(it)
        emit(Result.Error(it))
    }

    fun getLeaguesMatches(hashMap: HashMap<String, Any>): Flow<Result<List<ListItem>>> =
        channelFlow {
            try {
                val listItems = mutableListOf<ListItem>()
                val fixtures = matchRepository.getFixtures(hashMap).response.sortedByDescending {
                    it.fixture?.timestamp ?: 0
                }


                if (hashMap.contains(Param.ID) || hashMap.contains(Param.TEAM) || hashMap.contains(
                        Param.SEASON
                    )
                ) {
                    team1Id = fixtures.firstOrNull()?.teams?.home?.id ?: 0
                    listItems.addAll(fixtures)
                } else if (hashMap.contains(Param.LEAGUE)) {
                    fixtures.groupBy { it.fixture?.date?.toDateFormat() }
                        .forEach { (date, leagueFixtures) ->
                            listItems.add(
                                LeagueDateResponse(
                                    date = date,
                                    leagueFixtures = leagueFixtures
                                )
                            )
                        }
                    listItems.addAll(fixtures)
                } else {
                    fixtures.groupBy { it.league }
                        .forEach { (league, leagueFixtures) ->
                            listItems.add(
                                LeagueResponse(
                                    league = league,
                                    leagueFixtures = leagueFixtures
                                )
                            )
                        }
                }

                if (listItems.size > 6 && !isSingleMatch(hashMap)) {
                    listItems.add(4, HideAll(-1))
                }

                matchRepository.getListingAdUnit()
                    .transform { adUnit ->
                        adUnit?.secondaryValue?.stringToIntArraySafe()?.forEach { position ->
                            if (listItems.size > position) {
                                listItems.add(position, AdItem(-1))
                            }
                        }
                        emit(Result.Success(listItems)) // Emit the final list
                    }
                    .collect { send(it) }

            } catch (e: Exception) {
                Timber.e(e)
                send(Result.Error(e))
            }
        }.flowOn(Dispatchers.IO).catch {
            Timber.e(it)
            emit(Result.Error(it))
        }


    fun getSearchMatches(hashMap: HashMap<String, Any>): Flow<Result<List<ListItem>>> =
        channelFlow {
            try {
                val listItems = arrayListOf<ListItem>()
                matchRepository.getFixtures(hashMap).response.apply {
                    listItems.addAll(this)
                    send(Result.Success(listItems))
                }

            } catch (e: Exception) {
                Timber.e(e)
                send(Result.Error(e))
            }
        }.flowOn(Dispatchers.IO).catch {
            Timber.e(it)

            emit(Result.Error(it))

        }


    private fun isSingleMatch(
        hashMap: HashMap<String, Any>
    ) =
        hashMap.contains(Param.ID) || hashMap.contains(Param.TEAMS) || hashMap.contains(Param.SEASON)

    fun getFixtureDetailOnce(hashMap: HashMap<String, Any>) = flow {
        mapFixtureDetailOnce(hashMap)
    }.execute()


    class MatchesPagingSource(
        private val playerRepository: MatchRepository,
        private val hashMap: HashMap<String, Any>
    ) : PagingSource<Int, ListItem>() {

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ListItem> {
            val year = 2026
            return try {
                val page = params.key ?: year
                hashMap[Param.SEASON] = page

                val response = playerRepository.getFixtures(hashMap)
                val updatedList =
                    response.response.sortedByDescending { it.fixture?.timestamp ?: 0L }

                LoadResult.Page(
                    data = updatedList as List<ListItem>,
                    prevKey = if (page == year) null else page - 1,
                    nextKey = if (!updatedList.isNotEmpty() && page != year && page<2020) null else page - 1
                )
            } catch (e: Exception) {
                LoadResult.Error(e)
            }
        }

        override fun getRefreshKey(state: PagingState<Int, ListItem>): Int? {
            return state.anchorPosition?.let { position ->
                state.closestPageToPosition(position)?.prevKey?.minus(1)
                    ?: state.closestPageToPosition(position)?.nextKey?.plus(1)
            }
        }

    }

    //
    fun getFixtureDetail(hashMap: HashMap<String, Any>) = callApiEveryMinute {
        mapFixtureDetail(hashMap)
    }

    private suspend fun FlowCollector<Result.Success<FixtureDetail.Response>>.mapFixtureDetailOnce(
        hashMap: HashMap<String, Any>
    ) {
        matchRepository.getFixtureDetail(hashMap).response?.firstOrNull()?.apply {
            team1Id = this.teams?.home?.id ?: 0
            var totalRows = 0
            this.lineups?.forEach { lineup ->
                totalRows += lineup?.formation?.split("-")?.size ?: 0
                val player = players?.firstOrNull { player ->
                    player?.team?.id == lineup?.team?.id
                }
                lineup?.startXI = mapLineupPlayers(lineup?.startXI, player?.players, player?.team)
                lineup?.substitutes =
                    mapSubsPlayers(lineup?.substitutes, player?.players, player?.team)

            }

            this.events?.forEach { event ->
                val player = players?.firstOrNull { player ->
                    player?.team?.id == event?.team?.id
                }
                event?.player = event.player.apply {
                    this?.photo =
                        player?.players?.firstOrNull { it?.player?.id == this.id }?.player?.photo
                }

            }
            this.events= this.events?.reversed()
            this.totalGroundRow = totalRows
            emit(Result.Success(this))
        }
    }

    private suspend fun mapFixtureDetail(
        hashMap: HashMap<String, Any>
    ): Result<FixtureDetail.Response> {
        val response = matchRepository.getFixtureDetail(hashMap).response?.firstOrNull()

        // If response is null, emit an error
        if (response == null) {
            return Result.Error(Exception("No fixture details found"))
        }
        var totalRows = 0

        // Map and transform data
        response.apply {
            team1Id = this.teams?.home?.id ?: 0
            this.lineups?.forEach { lineup ->
                totalRows += lineup?.formation?.split("-")?.size ?: 0
                val player = players?.firstOrNull { player ->
                    player?.team?.id == lineup?.team?.id
                }
                lineup?.startXI = mapLineupPlayers(lineup?.startXI, player?.players, player?.team)
                lineup?.substitutes =
                    mapSubsPlayers(lineup?.substitutes, player?.players, player?.team)
            }

            this.events?.forEach { event ->
                val player = players?.firstOrNull { player ->
                    player?.team?.id == event?.team?.id
                }
                val photo = player?.players?.map { it?.player?.photo }

                Timber.d("Photo: ${photo.toStringOrEmpty()}")
                event?.player = event.player.apply {
                    this?.photo =
                        player?.players?.firstOrNull { it?.player?.id == this.id }?.player?.photo
                }

            }
            this.events= this.events?.reversed()
            this.totalGroundRow = totalRows
        }

        // Emit the transformed response
        return Result.Success(response)
    }

    private fun mapLineupPlayers(
        startXI: List<StartXI?>?,
        players: List<FixtureDetail.Response.MatchPlayer.PlayerItem?>?,
        team: FixtureDetail.Response.MatchPlayer.Team?
    ): List<StartXI?>? {
        if (startXI == null || players == null) {
            Timber.d("mapFixtureDetail Missing data: startXI or players is null")
            return startXI
        }
        return startXI.map { lineupPlayer ->
            lineupPlayer?.let { lineup ->
                // Find matching player by ID
                val matchingPlayer = players.firstOrNull { player ->
                    player?.player?.id == lineup.player?.id
                }

                // Map player details
                val rating = matchingPlayer?.statistics?.firstOrNull()?.games?.rating
                val goals = matchingPlayer?.statistics?.firstOrNull()?.goals?.total
                val dribbles = matchingPlayer?.statistics?.firstOrNull()?.dribbles?.success
                val age = matchingPlayer?.player?.age
                val captain = matchingPlayer?.statistics?.firstOrNull()?.games?.captain
                lineup.player = lineup.player?.copy(
                    photo = matchingPlayer?.player?.photo,
                    rating = rating ?: "N/A",
                    name = matchingPlayer?.player?.name.toStringOrEmpty(),
                    goals = goals,
                    age = age.toIntOrZero(),
                    defended = dribbles,
                    country = team?.logo,
                    isCaptain = captain == true
                )
            }
            lineupPlayer
        }
    }


    private fun mapSubsPlayers(
        startXI: List<FixtureDetail.Response.Lineup.Substitute?>?,
        players: List<FixtureDetail.Response.MatchPlayer.PlayerItem?>?,
        team: FixtureDetail.Response.MatchPlayer.Team?
    ): List<FixtureDetail.Response.Lineup.Substitute?>? {
        if (startXI == null || players == null) {
            Timber.d("mapFixtureDetail Missing data: startXI or players is null")
            return startXI
        }
        return startXI.map { lineupPlayer ->
            lineupPlayer?.let { lineup ->
                // Find matching player by ID
                val matchingPlayer = players.firstOrNull { player ->
                    player?.player?.id == lineup.player?.id
                }

                // Map player details
                lineup.player = lineup.player?.copy(
                    photo = matchingPlayer?.player?.photo,
                    name = matchingPlayer?.player?.name.toStringOrEmpty(),
                    team = team?.logo.toStringOrEmpty()
                )
            }
            lineupPlayer
        }
    }


    fun getHead2Head(hashMap: HashMap<String, Any>) = flow {
        mapHead2Head(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<FixtureH2H>>.mapHead2Head(hashMap: HashMap<String, Any>) {
        val response = matchRepository.getHeadToHead(hashMap)
        val totalMatches = response.response.size
        val totalHomeWins =
            response.response.filter { (it.teams?.home?.id == team1Id && it.teams?.home?.winner == true) || (it.teams?.away?.id == team1Id && it.teams?.away?.winner == true) }.size
        val totalAwayWins =
            response.response.filter { (it.teams?.home?.id == team1Id && it.teams?.home?.winner == false) || (it.teams?.away?.id == team1Id && it.teams?.away?.winner == false) }.size
        val totalHomeDraw =
            response.response.filter { it.teams?.home?.winner == null && it.fixture?.status?.short == "FT" }.size

        response.header.header = FixtureH2H.Header(

            totalMatches = totalMatches,
            totalAwayWins = totalAwayWins,
            totalHomeWins = totalHomeWins,
            totalDraws = totalHomeDraw
        )
        response.response = response.response.sortedByDescending { it.fixture?.timestamp ?: 0 }
        emit(Result.Success(response))
    }

    suspend fun getH2hUnit(): Flow<AdUnit?> {
        return matchRepository.getH2hUnit()
    }

    suspend fun getListingAdUnit(): Flow<AdUnit?> {
        return matchRepository.getListingAdUnit()
    }

    suspend fun getDetailAdUnit(): Flow<AdUnit?> {
        return matchRepository.getDetailAdUnit()
    }

    fun getPredictions(fixtureId: String) = flow {
        mapFixturePredictions(fixtureId)
    }.execute()


    suspend fun isNotificationEventTriggered() = dataStoreRepository.isNotificationEventTriggered()
    suspend fun notificationEventTriggered() = dataStoreRepository.notificationEventTriggered()
    private suspend fun FlowCollector<Result.Success<FixturePredictions>>.mapFixturePredictions(
        fixtureId: String
    ) {
        val response = matchRepository.getPredictions(fixtureId)
        emit(Result.Success(response))
    }


}