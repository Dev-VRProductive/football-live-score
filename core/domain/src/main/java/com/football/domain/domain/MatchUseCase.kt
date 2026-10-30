package com.football.domain.domain

import com.football.common.MatchItem
import com.football.common.MatchStats
import com.football.common.extensions.liveMatches
import com.football.common.extensions.liveMatchesShortTags
import com.football.common.extensions.shouldShowEventsTab
import com.football.common.extensions.MatchDetailRoute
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
import com.football.model.League
import com.football.model.LeagueDateResponse
import com.football.model.LeagueHeader
import com.football.model.LeagueResponse
import com.football.model.ListItem
import com.football.model.MatchUiModel
import com.football.model.OddsQuery
import com.football.model.PollStats
import com.football.model.SyncItem
import com.football.model.countRedCards
import com.football.model.extractLatestEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.first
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


    fun getFixtures(query: FixtureQuery, onlyFavorites: Boolean = true, forceRefresh: Boolean = false) =
        getHomeMatches(query, onlyFavorites, forceRefresh)
    fun getLeagueFixtures(query: FixtureQuery) = getLeaguesMatches(query)

    fun getLiveMatchCount(
        date: String,
        timezone: String,
        onlyFavorites: Boolean = true
    ): Flow<Int> = channelFlow {
        getFixtures(
            FixtureQuery(date = date, timezone = timezone, status = liveMatches()),
            onlyFavorites = onlyFavorites
        ).collect { result ->
            if (result is Result.Success<*>) {
                val list = result.data as? List<*> ?: emptyList<Any>()
                val count = list
                    .filterIsInstance<LeagueResponse>()
                    .sumOf { it.leagueFixtures?.size ?: 0 }
                send(count)
            }
        }
    }

    fun flattenFixtureList(data: List<ListItem>): List<ListItem> {
        val result = mutableListOf<ListItem>()
        data.forEach { item ->
            if (item is LeagueResponse) {
                val header = LeagueHeader(
                    league = item.league,
                    matchCount = item.leagueFixtures?.size ?: 0
                )
                result.add(header)
                item.leagueFixtures?.forEach { f ->
                    result.add(f.toMatchUiModel())
                }
            } else if (item is Fixtures.Response) {
                result.add(item.toMatchUiModel())
            } else {
                result.add(item)
            }
        }
        return result
    }


    /**
     * A team's fixtures for its current season in one call: this calendar year's season, or last
     * year's while this year's has none yet (European seasons are named after the year they start).
     */
    suspend fun getTeamSeasonFixtures(teamId: Int, timezone: String, year: Int): List<Fixtures.Response> {
        for (season in listOf(year, year - 1)) {
            val fixtures = matchRepository.getFixtures(FixtureQuery(teamId = teamId, season = season, timezone = timezone)).response
            if (fixtures.isNotEmpty()) return fixtures
        }
        return emptyList()
    }

    /** The last match played in a competition's season: for a finished cup, its final. */
    suspend fun getLastFixture(leagueId: Int, season: Int): Fixtures.Response? =
        matchRepository.getFixtures(FixtureQuery(leagueId = leagueId, season = season, last = 1)).response.firstOrNull()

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

    fun getHomeMatches(
        query: FixtureQuery,
        onlyFavorites: Boolean = true,
        forceRefresh: Boolean = false
    ): Flow<Result<List<ListItem>>> = channelFlow {
        try {
            send(Result.Loading())


            val (listItems, team1) = withContext(Dispatchers.Default) {
                val items = mutableListOf<ListItem>()
                var t1 = 0
                val fixturesResp = matchRepository.getFixtures(query, forceRefresh)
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
                    val favouriteLeagueIds = favouriteLeaguesList.mapNotNull { it.id }.toSet()
                    val favouriteTeamIds = favouriteTeamList.mapNotNull { it.id }.toSet()
                    val hasFavorites = favouriteLeagueIds.isNotEmpty() || favouriteTeamIds.isNotEmpty()
                    val liveTags = liveMatchesShortTags()
                    val matchingFixtures = if (hasFavorites && onlyFavorites) {
                        fixtures.filter { fixture ->
                            (fixture.league?.id in favouriteLeagueIds) ||
                                (fixture.teams?.home?.id in favouriteTeamIds) ||
                                (fixture.teams?.away?.id in favouriteTeamIds)
                        }
                    } else {
                        fixtures
                    }

                    matchingFixtures.groupBy { it.league }
                        .toList()
                        .sortedWith(
                            compareByDescending<Pair<League?, List<Fixtures.Response>>> { (league, leagueFixtures) ->
                                val hasLiveMatch = leagueFixtures.any { fixture ->
                                    fixture.fixture?.status?.short.orEmpty().uppercase() in liveTags
                                }
                                val isFavouriteLeague = league?.id in favouriteLeagueIds
                                val hasFavouriteTeam = leagueFixtures.any { fixture ->
                                    fixture.teams?.home?.id in favouriteTeamIds || fixture.teams?.away?.id in favouriteTeamIds
                                }
                                // Prioritize leagues with active live matches (including HT/paused), followed by favorite teams and leagues
                                (if (hasLiveMatch) 4 else 0) + (if (hasFavouriteTeam) 2 else 0) + (if (isFavouriteLeague) 1 else 0)
                            }.thenBy { (_, leagueFixtures) ->
                                leagueFixtures.minOfOrNull { it.fixture?.timestamp ?: Long.MAX_VALUE } ?: Long.MAX_VALUE
                            }.thenBy { (league, _) ->
                                val idx = favouriteLeaguesList.indexOfFirst { it.id == league?.id }
                                if (idx >= 0) idx else Int.MAX_VALUE
                            }
                        )
                        .forEach { (league, leagueFixtures) ->
                            val sortedLeagueFixtures = leagueFixtures.sortedWith(
                                compareByDescending<Fixtures.Response> { fixture ->
                                    fixture.fixture?.status?.short.orEmpty().uppercase() in liveTags
                                }.thenBy { fixture ->
                                    fixture.fixture?.timestamp ?: 0
                                }
                            )
                            items.add(
                                LeagueResponse(
                                    league = league,
                                    leagueFixtures = sortedLeagueFixtures
                                )
                            )
                        }
                }

                if (items.size > 6 && !isSingleMatch(query) && !onlyFavorites) {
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

    fun observeLiveMatch(fixtureId: Long): Flow<com.football.model.LiveMatchUpdate> =
        matchRepository.observeLiveMatch(fixtureId)

    fun applyLiveUpdate(
        current: FixtureDetail.Response,
        update: com.football.model.LiveMatchUpdate
    ): FixtureDetail.Response {
        val updateGoals = update.goals
        val updatedGoals = if (updateGoals != null) {
            current.goals?.copy(
                home = updateGoals.home ?: current.goals?.home,
                away = updateGoals.away ?: current.goals?.away
            ) ?: FixtureDetail.Response.Goals(
                home = updateGoals.home,
                away = updateGoals.away
            )
        } else {
            current.goals
        }

        val updateStatus = update.status
        val updatedStatus = if (updateStatus != null) {
            current.fixture?.status?.copy(
                elapsed = updateStatus.elapsed ?: current.fixture?.status?.elapsed,
                extra = updateStatus.extra ?: current.fixture?.status?.extra,
                long = updateStatus.long ?: current.fixture?.status?.long,
                short = updateStatus.short ?: current.fixture?.status?.short
            ) ?: FixtureDetail.Response.Fixture.Status(
                elapsed = updateStatus.elapsed,
                extra = updateStatus.extra,
                long = updateStatus.long,
                short = updateStatus.short
            )
        } else {
            current.fixture?.status
        }

        val updatedFixture = current.fixture?.copy(status = updatedStatus)

        val updateScore = update.score
        val updatedScore = if (updateScore != null) {
            val ht = updateScore.halftime
            val ft = updateScore.fulltime
            val et = updateScore.extratime
            val pen = updateScore.penalty

            current.score?.copy(
                halftime = ht?.let {
                    FixtureDetail.Response.Score.Halftime(
                        home = it.home ?: current.score?.halftime?.home,
                        away = it.away ?: current.score?.halftime?.away
                    )
                } ?: current.score?.halftime,
                fulltime = ft?.let {
                    FixtureDetail.Response.Score.Halftime(
                        home = it.home ?: current.score?.fulltime?.home,
                        away = it.away ?: current.score?.fulltime?.away
                    )
                } ?: current.score?.fulltime,
                extratime = et?.let {
                    FixtureDetail.Response.Score.Halftime(
                        home = it.home ?: current.score?.extratime?.home,
                        away = it.away ?: current.score?.extratime?.away
                    )
                } ?: current.score?.extratime,
                penalty = pen?.let {
                    FixtureDetail.Response.Score.Halftime(
                        home = it.home ?: current.score?.penalty?.home,
                        away = it.away ?: current.score?.penalty?.away
                    )
                } ?: current.score?.penalty
            ) ?: FixtureDetail.Response.Score(
                halftime = ht?.let {
                    FixtureDetail.Response.Score.Halftime(home = it.home, away = it.away)
                },
                fulltime = ft?.let {
                    FixtureDetail.Response.Score.Halftime(home = it.home, away = it.away)
                },
                extratime = et?.let {
                    FixtureDetail.Response.Score.Halftime(home = it.home, away = it.away)
                },
                penalty = pen?.let {
                    FixtureDetail.Response.Score.Halftime(home = it.home, away = it.away)
                }
            )
        } else {
            current.score
        }

        return current.copy(
            goals = updatedGoals,
            fixture = updatedFixture,
            score = updatedScore
        )
    }

    fun getFixtureDetail(query: FixtureQuery) = callApiEveryMinute {
        mapFixtureDetail(query)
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

    suspend fun getInterstitialAdUnit(): Flow<AdUnit?> {
        return matchRepository.getInterstitialAdUnit()
    }

    suspend fun getHomeAdUnit(): Flow<AdUnit?> {
        return matchRepository.getHomeAdUnit()
    }

    fun getPredictions(fixtureId: String) = flow {
        mapFixturePredictions(fixtureId)
    }.execute()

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
        val homeId = teams?.home?.id ?: 0
        val awayId = teams?.away?.id ?: 0
        val (latestText, latestType) = extractLatestEvent()

        return MatchUiModel(
            id = fixture?.id ?: 0,
            date = fixture?.date.toStringOrEmpty(),
            status = fixture?.status?.long.toStringOrEmpty(),
            statusShort = fixture?.status?.short.toStringOrEmpty(),
            time = fixture?.date?.toTimeFormat().toStringOrEmpty(),
            homeTeamName = teams?.home?.name.toStringOrEmpty(),
            homeTeamLogo = teams?.home?.logo.toStringOrEmpty(),
            homeTeamScore = goals?.home?.toString() ?: "",
            homeTeamId = homeId,
            homeWinner = teams?.home?.winner == true,
            awayTeamName = teams?.away?.name.toStringOrEmpty(),
            awayTeamLogo = teams?.away?.logo.toStringOrEmpty(),
            awayTeamScore = goals?.away?.toString() ?: "",
            awayTeamId = awayId,
            awayWinner = teams?.away?.winner == true,
            homeRedCards = countRedCards(homeId),
            awayRedCards = countRedCards(awayId),
            leagueName = league?.name.toStringOrEmpty(),
            leagueLogo = league?.logo.toStringOrEmpty(),
            originalData = this,
            elapsed = fixture?.status?.elapsed,
            latestEventText = latestText,
            latestEventType = latestType
        )
    }

    suspend fun getWidgetMatches(date: String, timezone: String): Result<List<Fixtures.Response>> {
        val liveQuery = FixtureQuery(date = date, timezone = timezone, status = liveMatches())
        val liveResult = getFixtures(liveQuery).first { it !is Result.Loading }
        val liveFixtures = (liveResult as? Result.Success)?.data?.filterIsInstance<LeagueResponse>()
            ?.flatMap { it.leagueFixtures ?: emptyList() }.orEmpty()

        if (liveFixtures.isNotEmpty()) {
            return Result.Success(liveFixtures)
        }

        val scheduleResult = getFixtures(FixtureQuery(date = date, timezone = timezone))
            .first { it !is Result.Loading }
        return when (scheduleResult) {
            is Result.Success -> Result.Success(
                scheduleResult.data.filterIsInstance<LeagueResponse>()
                    .flatMap { it.leagueFixtures ?: emptyList() }
            )
            is Result.Error -> scheduleResult
            is Result.Loading -> Result.Loading()
        }
    }

    fun seedMatchDetails(route: MatchDetailRoute): Result<FixtureDetail.Response> {
        if (route.team1Name.isBlank() || route.team2Name.isBlank() ||
            route.statusShort.isBlank() || route.kickoffTimezone.isBlank()
        ) {
            return Result.Loading()
        }
        return Result.Success(
            FixtureDetail.Response(
                fixture = FixtureDetail.Response.Fixture(
                    id = route.matchId.toIntOrNull() ?: 0,
                    date = route.kickoffDate,
                    timestamp = route.kickoffTimestamp,
                    timezone = route.kickoffTimezone,
                    status = FixtureDetail.Response.Fixture.Status(
                        elapsed = route.statusElapsed,
                        short = route.statusShort
                    )
                ),
                goals = FixtureDetail.Response.Goals(
                    home = route.homeGoals,
                    away = route.awayGoals
                ),
                league = FixtureDetail.Response.League(
                    name = route.leagueName,
                    logo = route.leagueLogo,
                    round = route.leagueRound
                ),
                teams = FixtureDetail.Response.Teams(
                    home = FixtureDetail.Response.Teams.Away(
                        id = route.teamId1.toIntOrNull() ?: 0,
                        logo = route.team1Logo,
                        name = route.team1Name
                    ),
                    away = FixtureDetail.Response.Teams.Away(
                        id = route.teamId2.toIntOrNull() ?: 0,
                        logo = route.team2Logo,
                        name = route.team2Name
                    )
                )
            )
        )
    }

    fun calculateAvailableTabs(detail: FixtureDetail.Response): List<MatchItem> {
        val status = detail.fixture?.status?.short ?: ""
        val availableTabs = mutableListOf<MatchItem>()

        if (status.shouldShowEventsTab()) {
            availableTabs.add(MatchItem.INSIGHTS)
        } else {
            availableTabs.add(MatchItem.PREVIEW)
        }

        if (detail.events?.isNotEmpty() == true) availableTabs.add(MatchItem.EVENTS)
        if (detail.lineups?.isNotEmpty() == true) availableTabs.add(MatchItem.LINEUP)
        if (detail.statistics?.isNotEmpty() == true) availableTabs.add(MatchItem.STATS)
        availableTabs.add(MatchItem.TABLE)
        availableTabs.add(MatchItem.H2H)
        return availableTabs
    }

    fun getMotmPlayerId(detail: FixtureDetail.Response): Int? {
        val players = detail.players ?: return null
        var maxRating = -1f
        var motmId: Int? = null

        players.forEach { teamPlayers ->
            teamPlayers?.players?.forEach { playerItem ->
                playerItem?.statistics?.forEach { stat ->
                    val rating = stat?.games?.rating?.toFloatOrNull() ?: 0f
                    if (rating > maxRating) {
                        maxRating = rating
                        motmId = playerItem.player?.id
                    }
                }
            }
        }
        return motmId
    }
}