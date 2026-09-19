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
import com.football.domain.repository.PollRepository
import com.football.model.AdItem
import com.football.model.AdUnit
import com.football.model.DateHeader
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
import com.football.model.PollStats
import com.football.model.SyncItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.Collections.emptyList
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

    suspend fun syncAdUnits() {
        try {
            matchRepository.syncAdUnits()
        } catch (e: Exception) {
            Timber.e(e, "Failed to sync AdUnits from Centralized API $e")

        }
    }

    suspend fun processSyncMetadata(sync: List<SyncItem>) {
        sync.forEach { syncItem ->
            val key = "SYNC-${syncItem.identifier}"
            val lastSaved = dataStoreRepository.getString(key).firstOrNull()?.toLongOrNull() ?: 0L

            if (syncItem.lastUpdatedTime > lastSaved) {
                Timber.tag("Sync")
                    .d("New update found for ${syncItem.identifier}: ${syncItem.lastUpdatedTime} > $lastSaved")
                if (syncItem.identifier == "ads") {
                    syncAdUnits()
                }
                // Save the new timestamp
                dataStoreRepository.setValue(key, syncItem.lastUpdatedTime.toString())
            }
        }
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
                        tempValuesMap.getOrPut(type) { IntArray(stats.size) }[index] = value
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


            val (listItems, team1) = withContext(Dispatchers.Default) {
                val items = mutableListOf<ListItem>()
                var t1 = 0
                val fixturesResp = matchRepository.getFixtures(query)
                val fixtures = fixturesResp.response

                // Process sync metadata
                processSyncMetadata(fixturesResp.sync)

                if (query.id != null || query.teamId != null || query.season != null) {
                    t1 = fixtures.firstOrNull()?.teams?.home?.id ?: 0
                    items.addAll(fixtures)
                } else if (query.leagueId != null) {
                    fixtures.groupBy { it.fixture?.date?.toDateFormat() }
                        .forEach { (date, leagueFixtures) ->
                            items.add(
                                LeagueDateResponse(
                                    date = date,
                                    leagueFixtures = leagueFixtures
                                )
                            )
                        }
                    items.addAll(fixtures)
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
                            (if (hasFavouriteTeam) 2 else 0) + (if (isFavouriteLeague) 1 else 0)
                        })
                        .forEach { (league, leagueFixtures) ->
                            items.add(
                                LeagueResponse(
                                    league = league,
                                    leagueFixtures = leagueFixtures
                                )
                            )
                        }
                }

                if (items.size > 6 && !isSingleMatch(query)) {
                    val hiddenCount = items.size - 4
                    items.add(4, HideAll(hiddenCount))
                }
                Pair(items, t1)
            }
            team1Id = team1

            val adUnit = matchRepository.getListingAdUnit().firstOrNull()
            val currentList = ArrayList(listItems)
            adUnit?.secondaryValue?.stringToIntArraySafe()?.forEach { position ->
                if (currentList.size > position) {
                    currentList.add(position, AdItem(1))
                }
            }
            send(Result.Success(currentList))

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
                val (baseItems, tId) = withContext(Dispatchers.Default) {
                    // Sort chronologically (oldest to newest)
                    val fixturesResp = matchRepository.getFixtures(query)
                    val fixtures = fixturesResp.response.sortedBy {
                        it.fixture?.timestamp ?: 0
                    }

                    val items = mutableListOf<ListItem>()
                    var currentT1Id = 0

                    if (query.id != null || query.teamId != null) {
                        currentT1Id = fixtures.firstOrNull()?.teams?.home?.id ?: 0
                        items.addAll(fixtures.map { it.toMatchUiModel() })
                    } else if (query.leagueId != null || query.season != null) {
                        // Group by date and insert DateHeaders
                        fixtures.groupBy { it.fixture?.date?.toDateFormat() }
                            .forEach { (date, leagueFixtures) ->
                                date?.let { items.add(DateHeader(it)) }
                                items.addAll(leagueFixtures.map { it.toMatchUiModel() })
                            }
                    } else {
                        fixtures.groupBy { it.league }
                            .forEach { (league, leagueFixtures) ->
                                items.add(
                                    LeagueResponse(
                                        league = league,
                                        leagueFixtures = leagueFixtures
                                    )
                                )
                            }
                    }

                    if (items.size > 6 && !isSingleMatch(query)) {
                        val hiddenCount = items.size - 4
                        items.add(4, HideAll(hiddenCount))
                    }
                    Pair(items, currentT1Id)
                }
                team1Id = tId

                val adUnit = matchRepository.getListingAdUnit().firstOrNull()
                val listItems = ArrayList(baseItems)
                adUnit?.secondaryValue?.stringToIntArraySafe()?.forEach { position ->
                    if (listItems.size > position) {
                        listItems.add(position, AdItem(1))
                    }
                }
                send(Result.Success(listItems))

            } catch (e: Exception) {
                Timber.e(e)
                send(Result.Error(e))
            }
        }

    private fun normalizeRoundName(raw: String): String {
        val r = raw.lowercase()
        return when {
            (r == "final" || r == "finals" || r == "grand final") -> "Final"
            r.contains("semi") -> "Semi-finals"
            r.contains("quarter") -> "Quarter-finals"
            r.contains("16") || r.contains("1/8") || r.contains("eighth") -> "Round of 16"
            r.contains("32") || r.contains("1/16") || r.contains("sixteenth") -> "Round of 32"
            r.contains("64") -> "Round of 64"
            else -> raw
        }
    }

    private fun getRoundWeight(roundName: String): Int {
        val r = roundName.lowercase()
        return when {
            r == "final" -> 100
            r.contains("semi") -> 80
            r.contains("quarter") -> 60
            r.contains("16") || r.contains("1/8") -> 40
            r.contains("32") || r.contains("1/16") -> 20
            r.contains("64") -> 10
            else -> 0
        }
    }

    fun getKnockoutBracketFixtures(query: FixtureQuery): Flow<Result<List<Pair<String, List<Pair<MatchUiModel?, Int?>>>>>> =
        channelFlow {
            try {
                send(Result.Loading())
                val finalRoundsLayout = withContext(Dispatchers.Default) {
                    val fixturesResp = matchRepository.getFixtures(query)
                    val fixtures = fixturesResp.response.map { it.toMatchUiModel() }

                    val validKeywords = listOf(
                        "Final", "Semi", "Quarter", "Round of",
                        "1/8", "1/16", "32nd", "64th", "Round 16", "Round 32",
                        "Eighth", "Sixteenth"
                    )
                    val excludedKeywords = listOf(
                        "3rd Place", "5th Place", "7th Place", "Relegation",
                        "Group", "Regular Season", "Matchday"
                    )

                    val knockoutFixtures = fixtures.filter { match ->
                        val round = match.originalData.league?.round.orEmpty()
                        val isExcluded =
                            excludedKeywords.any { round.contains(it, ignoreCase = true) }
                        val isIncluded = validKeywords.any { round.contains(it, ignoreCase = true) }
                        !isExcluded && isIncluded
                    }

                    // Group by NORMALIZED round name
                    val groupedByNormalizedRound =
                        knockoutFixtures.groupBy { normalizeRoundName(it.originalData.league?.round.orEmpty()) }

                    if (groupedByNormalizedRound.isEmpty()) {
                        return@withContext emptyList<Pair<String, List<Pair<MatchUiModel?, Int?>>>>()
                    }

                    // Sort rounds by weight to ensure proper progression (R32 -> R16 -> QF -> SF -> Final)
                    val existingRounds =
                        groupedByNormalizedRound.keys.toList().sortedBy { roundName ->
                            getRoundWeight(roundName)
                        }

                    val orderedRoundsMap =
                        mutableMapOf<String, List<Pair<com.football.model.MatchUiModel?, Int?>>>()

                    // Start from the Final round
                    val finalRoundName = existingRounds.last()
                    val finalMatches = groupedByNormalizedRound[finalRoundName] ?: emptyList()
                    var nextRoundMatches: List<Pair<com.football.model.MatchUiModel?, Int?>> =
                        finalMatches.map { it to null }
                    orderedRoundsMap[finalRoundName] = nextRoundMatches

                    // Step backwards through previous rounds and build the tree
                    for (i in existingRounds.size - 2 downTo 0) {
                        val currentRoundName = existingRounds[i]
                        val availableMatches =
                            groupedByNormalizedRound[currentRoundName]?.toMutableList()
                                ?: mutableListOf()
                        val currentRoundStructure =
                            mutableListOf<Pair<com.football.model.MatchUiModel?, Int?>>()

                        // Each match in the next round MUST have exactly two parent slots in this round to maintain vertical symmetry
                        for ((nextIndex, nrMatchPair) in nextRoundMatches.withIndex()) {
                            val nrMatch =
                                nrMatchPair.first
                                    ?: continue // If next round match is null, skip (shouldn't happen in a valid tree)

                            // Find home-side parent
                            val homeId = nrMatch.homeTeamId.takeIf { it != 0 }
                                ?: nrMatch.originalData.teams?.home?.id
                            val homeMatch = if (homeId != null) {
                                availableMatches.find { m ->
                                    val mHome =
                                        m.homeTeamId.takeIf { it != 0 }
                                            ?: m.originalData.teams?.home?.id
                                    val mAway =
                                        m.awayTeamId.takeIf { it != 0 }
                                            ?: m.originalData.teams?.away?.id
                                    mHome == homeId || mAway == homeId
                                }
                            } else null

                            if (homeMatch != null) {
                                currentRoundStructure.add(homeMatch to nextIndex)
                                availableMatches.remove(homeMatch)
                            } else {
                                // Empty slot for side that had a bye or missing data
                                currentRoundStructure.add(null to nextIndex)
                            }

                            // Find away-side parent
                            val awayId = nrMatch.awayTeamId.takeIf { it != 0 }
                                ?: nrMatch.originalData.teams?.away?.id
                            val awayMatch = if (awayId != null) {
                                availableMatches.find { m ->
                                    val mHome =
                                        m.homeTeamId.takeIf { it != 0 }
                                            ?: m.originalData.teams?.home?.id
                                    val mAway =
                                        m.awayTeamId.takeIf { it != 0 }
                                            ?: m.originalData.teams?.away?.id
                                    mHome == awayId || mAway == awayId
                                }
                            } else null

                            if (awayMatch != null) {
                                currentRoundStructure.add(awayMatch to nextIndex)
                                availableMatches.remove(awayMatch)
                            } else {
                                // Empty slot
                                currentRoundStructure.add(null to nextIndex)
                            }
                        }

                        // Any available matches that didn't lead to the next round are leftovers
                        // (e.g. they belong to a branch that isn't fully in the data set)
                        availableMatches.forEach {
                            currentRoundStructure.add(it to null)
                        }

                        orderedRoundsMap[currentRoundName] = currentRoundStructure
                        nextRoundMatches = currentRoundStructure
                    }

                    val roundsLayout = existingRounds.map { roundName ->
                        roundName to (orderedRoundsMap[roundName] ?: emptyList())
                    }.toMutableList()

                    // Append Winner Stage
                    val lastRoundMatches = roundsLayout.lastOrNull()?.second ?: emptyList()
                    val finalMatch = lastRoundMatches.firstOrNull()?.first
                    if (finalMatch != null) {
                        val isFinished = finalMatch.statusShort in listOf("FT", "AET", "PEN")
                        val hasWinner = finalMatch.homeWinner || finalMatch.awayWinner
                        if (isFinished && hasWinner) {
                            val winnerName =
                                if (finalMatch.homeWinner) finalMatch.homeTeamName else finalMatch.awayTeamName
                            val winnerLogo =
                                if (finalMatch.homeWinner) finalMatch.homeTeamLogo else finalMatch.awayTeamLogo
                            val winnerId =
                                if (finalMatch.homeWinner) finalMatch.homeTeamId else finalMatch.awayTeamId

                            val winnerDummyMatch = MatchUiModel(
                                id = -1,
                                date = "",
                                status = "",
                                statusShort = "Winner",
                                time = "",
                                homeTeamName = winnerName,
                                homeTeamLogo = winnerLogo,
                                homeTeamScore = "",
                                homeTeamId = winnerId,
                                homeWinner = true,
                                awayTeamName = "",
                                awayTeamLogo = "",
                                awayTeamScore = "",
                                awayTeamId = 0,
                                awayWinner = false,
                                leagueName = "",
                                leagueLogo = "",
                                originalData = finalMatch.originalData
                            )

                            // Update Final match to draw a connector line to the Winner node (index 0)
                            val modifiedFinals = roundsLayout.last().second.toMutableList()
                            if (modifiedFinals.isNotEmpty()) {
                                modifiedFinals[0] = modifiedFinals[0].first to 0
                            }
                            roundsLayout[roundsLayout.size - 1] =
                                roundsLayout.last().first to modifiedFinals

                            roundsLayout.add("Winner" to listOf(winnerDummyMatch to null))
                        }
                    }
                    roundsLayout
                }

                if (finalRoundsLayout.isEmpty()) {
                    send(Result.Success(emptyList()))
                    return@channelFlow
                }

                send(Result.Success(finalRoundsLayout))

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
            val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
            return try {
                val page = params.key ?: query.season ?: currentYear
                val newQuery = query.copy(season = page)

                val response = playerRepository.getFixtures(newQuery)
                val updatedList =
                    response.response.sortedByDescending { it.fixture?.timestamp ?: 0L }

                LoadResult.Page(
                    data = updatedList as List<ListItem>,
                    prevKey = if (page == currentYear) null else page - 1,
                    nextKey = if (!updatedList.isNotEmpty() && page != currentYear && page < 2020) null else page - 1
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

    suspend fun getRewardedAdUnit(): Flow<AdUnit?> {
        return matchRepository.getRewardedAdUnit()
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