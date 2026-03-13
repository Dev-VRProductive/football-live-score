package com.football.domain.domain

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.football.common.MatchItem
import com.football.common.MatchStats
import com.football.common.extensions.callApiEveryMinute
import com.football.common.extensions.execute
import com.football.common.extensions.shouldShowLineupTab
import com.football.common.extensions.stringToIntArraySafe
import com.football.common.extensions.toDateFormat
import com.football.common.extensions.toIntOrZero
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toTimeFormat
import com.football.common.result.Result
import com.football.domain.repository.DataStoreRepository
import com.football.domain.repository.FavoriteRepository
import com.football.domain.repository.MatchRepository
import com.football.model.AdItem
import com.football.model.AdUnit
import com.football.model.FixtureDetail
import com.football.model.FixtureDetail.Response.Lineup.StartXI
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.FixtureQuery
import com.football.model.Fixtures
import com.football.model.H2HQuery
import com.football.model.HideAll
import com.football.model.LeagueDateResponse
import com.football.model.LeagueResponse
import com.football.model.ListItem
import com.football.model.MatchUiModel
import com.football.model.OddsQuery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import timber.log.Timber
import com.football.domain.repository.PollRepository
import com.football.model.PollStats
import com.football.model.DateHeader
import java.util.LinkedHashMap
import javax.inject.Inject

class MatchUseCase @Inject constructor(
    private val matchRepository: MatchRepository,
    private val favoriteRepository: FavoriteRepository,
    private val dataStoreRepository: DataStoreRepository,
    private val pollRepository: PollRepository
) {


    fun getPollVote(fixtureId: Int) = pollRepository.getVote(fixtureId)

    suspend fun savePollVote(fixtureId: Int, vote: String) {
        pollRepository.saveVote(fixtureId, vote)
    }

    suspend fun getGlobalPollStats(fixtureId: Int): PollStats {
        return pollRepository.getGlobalStats(fixtureId)
    }


    private var team1Id: Int = 0

    fun getTeam1Id() = team1Id

    fun getMatchStatSum(stats: List<FixtureDetail.Response.Statistic?>?): HashMap<Int, Pair<Int, ArrayList<Int>>> {
        val localStatsMap = hashMapOf<String, Pair<Int, ArrayList<Int>>>()

        if (stats != null && stats.isNotEmpty()) {
            val tempValuesMap = hashMapOf<String, IntArray>()

            stats.forEachIndexed { index, teamStats ->
                teamStats?.statistics?.forEach { stat ->
                    val type = stat?.type
                    val valueStr = stat?.value
                    if (type != null && valueStr != null) {
                        val value = valueStr.replace("%", "").replace(".", "").toIntOrNull() ?: 0

                        if (!tempValuesMap.containsKey(type)) {
                            tempValuesMap[type] = IntArray(stats.size)
                        }
                        tempValuesMap[type]!![index] = value
                    }
                }
            }

            tempValuesMap.forEach { (type, values) ->
                val list = ArrayList<Int>()
                for (v in values) list.add(v)
                localStatsMap[type] = Pair(values.sum(), list)
            }
        }
        return remapStats(localStatsMap)
    }

    private fun remapStats(map: HashMap<String, Pair<Int, ArrayList<Int>>>): HashMap<Int, Pair<Int, ArrayList<Int>>> {

        val temp: LinkedHashMap<Int, Pair<Int, ArrayList<Int>>> = linkedMapOf()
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


    fun getFixtures(query: FixtureQuery) = getHomeMatches(query)
    fun getLeagueFixtures(query: FixtureQuery) = getLeaguesMatches(query)


    fun getMatches(query: FixtureQuery): Flow<PagingData<ListItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { MatchesPagingSource(matchRepository, query) }
        ).flow
    }

    fun getTabsToBeActive(match: FixtureDetail.Response?): List<MatchItem> {
        val tabs = arrayListOf<MatchItem>()
        val status = match?.fixture?.status?.short.toStringOrEmpty()

        if (status == "NS" || status == "TBD") {
            tabs.add(MatchItem.PREVIEW)
        } else if (status in listOf("FT", "AET", "PEN", "ABD", "AWD", "WO")) {
            tabs.add(MatchItem.SUMMARY)
        } else if (status in listOf("1H", "HT", "2H", "ET", "P", "BT", "LIVE", "INT")) {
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
        if (match?.players?.isNotEmpty() == true) {
            tabs.add(MatchItem.PLAYERS)
        }
        //tabs.add(MatchItem.ODDS)
        tabs.add(MatchItem.H2H)

        return tabs
    }

    fun getHomeMatches(query: FixtureQuery): Flow<Result<List<ListItem>>> = channelFlow {
        try {
            send(Result.Loading())


            val listItems = mutableListOf<ListItem>()
            val fixtures = matchRepository.getFixtures(query).response

            if (query.id != null || query.teamId != null || query.season != null) {
                team1Id = fixtures.firstOrNull()?.teams?.home?.id ?: 0
                listItems.addAll(fixtures)
            } else if (query.leagueId != null) {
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

            if (listItems.size > 6 && !isSingleMatch(query)) {
                val hiddenCount = listItems.size - 4
                listItems.add(4, HideAll(hiddenCount))
            }

            matchRepository.getListingAdUnit().collect { adUnit ->
                val currentList = ArrayList(listItems)
                adUnit?.secondaryValue?.stringToIntArraySafe()?.forEach { position ->
                    if (currentList.size > position) {
                        currentList.add(position, AdItem(1))
                    }
                }
                send(Result.Success(currentList))
            }

        } catch (e: Exception) {
            Timber.e(e)
            send(Result.Error(e))
        }
    }.flowOn(Dispatchers.IO).catch {
        Timber.e(it)
        emit(Result.Error(it))
    }

    fun getLeaguesMatches(query: FixtureQuery): Flow<Result<List<ListItem>>> =
        channelFlow {
            try {
                // Sort chronologically (oldest to newest)
                val fixtures = matchRepository.getFixtures(query).response.sortedBy {
                    it.fixture?.timestamp ?: 0
                }

                val baseItems = mutableListOf<ListItem>()

                if (query.id != null || query.teamId != null) {
                    team1Id = fixtures.firstOrNull()?.teams?.home?.id ?: 0
                    baseItems.addAll(fixtures.map { it.toMatchUiModel() })
                } else if (query.leagueId != null || query.season != null) {
                    // Group by date and insert DateHeaders
                    fixtures.groupBy { it.fixture?.date?.toDateFormat() }
                        .forEach { (date, leagueFixtures) ->
                            date?.let { baseItems.add(DateHeader(it)) }
                            baseItems.addAll(leagueFixtures.map { it.toMatchUiModel() })
                        }
                } else {
                    fixtures.groupBy { it.league }
                        .forEach { (league, leagueFixtures) ->
                            baseItems.add(
                                LeagueResponse(
                                    league = league,
                                    leagueFixtures = leagueFixtures
                                )
                            )
                        }
                }

                if (baseItems.size > 6 && !isSingleMatch(query)) {
                    val hiddenCount = baseItems.size - 4
                    baseItems.add(4, HideAll(hiddenCount))
                }

                matchRepository.getListingAdUnit().collect { adUnit ->
                    val listItems = ArrayList(baseItems)
                    adUnit?.secondaryValue?.stringToIntArraySafe()?.forEach { position ->
                        if (listItems.size > position) {
                            listItems.add(position, AdItem(1))
                        }
                    }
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


    fun getSearchMatches(query: FixtureQuery): Flow<Result<List<ListItem>>> =
        channelFlow {
            try {
                val listItems = arrayListOf<ListItem>()
                matchRepository.getFixtures(query).response.apply {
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
        query: FixtureQuery
    ) =
        query.id != null || query.teamId != null || query.season != null

    fun getFixtureDetailOnce(query: FixtureQuery) = flow {
        mapFixtureDetailOnce(query)
    }.execute()


    class MatchesPagingSource(
        private val playerRepository: MatchRepository,
        private val query: FixtureQuery
    ) : PagingSource<Int, ListItem>() {

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ListItem> {
            val year = 2026
            return try {
                val page = params.key ?: year
                val newQuery = query.copy(season = page)

                val response = playerRepository.getFixtures(newQuery)
                val updatedList =
                    response.response.sortedByDescending { it.fixture?.timestamp ?: 0L }

                LoadResult.Page(
                    data = updatedList as List<ListItem>,
                    prevKey = if (page == year) null else page - 1,
                    nextKey = if (!updatedList.isNotEmpty() && page != year && page < 2020) null else page - 1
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
    fun getFixtureDetail(query: FixtureQuery) = callApiEveryMinute {
        mapFixtureDetail(query)
    }

    private suspend fun FlowCollector<Result.Success<FixtureDetail.Response>>.mapFixtureDetailOnce(
        query: FixtureQuery
    ) {
        matchRepository.getFixtureDetail(query).response?.firstOrNull()?.apply {
            team1Id = this.teams?.home?.id ?: 0
            var totalRows = 0
            this.lineups?.forEach { lineup ->
                totalRows += lineup?.formation?.split("-")?.size ?: 0
                val player = players?.firstOrNull { player ->
                    player?.team?.id == lineup?.team?.id
                }
                lineup?.startXI = mapLineupPlayers(lineup.startXI, player?.players, player?.team)
                lineup?.substitutes =
                    mapSubsPlayers(lineup.substitutes, player?.players, player?.team)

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
            this.events = this.events?.reversed()
            this.totalGroundRow = totalRows
            emit(Result.Success(this))
        }
    }

    private suspend fun mapFixtureDetail(
        query: FixtureQuery
    ): Result<FixtureDetail.Response> {
        val response = matchRepository.getFixtureDetail(query).response?.firstOrNull()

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
                lineup?.startXI = mapLineupPlayers(lineup.startXI, player?.players, player?.team)
                lineup?.substitutes =
                    mapSubsPlayers(lineup.substitutes, player?.players, player?.team)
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
            this.events = this.events?.reversed()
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


    fun getHead2Head(query: H2HQuery) = flow {
        mapHead2Head(query)
    }.execute()

    private suspend fun FlowCollector<Result.Success<FixtureH2H>>.mapHead2Head(query: H2HQuery) {
        val response = matchRepository.getHeadToHead(query)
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

    fun getOdds(query: OddsQuery) = flow {
        mapOdds(query)
    }.execute()

    private suspend fun FlowCollector<Result.Success<com.football.model.Odds>>.mapOdds(
        query: OddsQuery
    ) {
        val response = matchRepository.getOdds(query)
        emit(Result.Success(response))
    }

    fun getOddsLive(query: OddsQuery) = flow {
        mapOddsLive(query)
    }.execute()

    private suspend fun FlowCollector<Result.Success<com.football.model.Odds>>.mapOddsLive(
        query: OddsQuery
    ) {
        val response = matchRepository.getOddsLive(query)
        emit(Result.Success(response))
    }

    fun getInjuries(query: FixtureQuery) = flow {
        mapInjuries(query)
    }.execute()

    private suspend fun FlowCollector<Result.Success<com.football.model.Injuries>>.mapInjuries(
        query: FixtureQuery
    ) {
        val response = matchRepository.getInjuries(query)
        emit(Result.Success(response))
    }


    private fun Fixtures.Response.toMatchUiModel(): MatchUiModel {
        return MatchUiModel(
            id = fixture?.id ?: 0,
            date = fixture?.date.toStringOrEmpty(),
            status = fixture?.status?.long.toStringOrEmpty(),
            statusShort = fixture?.status?.short.toStringOrEmpty(),
            time = fixture?.date?.toTimeFormat().toStringOrEmpty(),
            homeTeamName = teams?.home?.name.toStringOrEmpty(),
            homeTeamLogo = teams?.home?.logo.toStringOrEmpty(),
            homeTeamScore = goals?.home?.toString() ?: "",
            homeTeamId = teams?.home?.id ?: 0,
            homeWinner = teams?.home?.winner == true,
            awayTeamName = teams?.away?.name.toStringOrEmpty(),
            awayTeamLogo = teams?.away?.logo.toStringOrEmpty(),
            awayTeamScore = goals?.away?.toString() ?: "",
            awayTeamId = teams?.away?.id ?: 0,
            awayWinner = teams?.away?.winner == true,
            leagueName = league?.name.toStringOrEmpty(),
            leagueLogo = league?.logo.toStringOrEmpty(),
            originalData = this
        )
    }
}