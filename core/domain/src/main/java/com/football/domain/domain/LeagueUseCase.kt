package com.football.domain.domain

import com.football.common.LeagueSeasonItem
import com.football.common.extensions.execute
import com.football.common.extensions.stringToIntArraySafe
import com.football.common.result.Result
import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.DataStoreRepository
import com.football.domain.repository.LeagueRepository
import com.football.model.AdItem
import com.football.model.CountryLeagues
import com.football.model.FixtureQuery
import com.football.model.Injuries
import com.football.model.LeagueQuery
import com.football.model.Leagues
import com.football.model.ListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class LeagueUseCase @Inject constructor(
    private val leagueRepository: LeagueRepository,
    private val dataStoreRepository: DataStoreRepository,
    private val coreUseCase: CoreUseCase
) {

    private val leagueTabs = hashMapOf<Int, List<LeagueSeasonItem>>()
    private var selectedYear: Int = -1

    fun updateSelectYear(year: Int) {
        selectedYear = year
    }

    fun getLeagues(query: LeagueQuery): Flow<Result<Leagues>> = flow {
        try {
            val networkLeagues = leagueRepository.getLeagues(query)
            emit(networkLeagues)
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }.execute()

    suspend fun getSuggestedCountries() =
        dataStoreRepository.getString(PreferencesKeys.SUGGESTED_COUNTRY)

    /** The device country as API-Football names it ("USA", "England"), for /teams?country=. */
    fun apiCountryName(leagues: List<ListItem>): String? =
        leagues.countryNameFor(coreUseCase.getCountryCode())

    suspend fun getLeaguesAdUnit() = leagueRepository.getListingUnit()

    fun getLeaguesData(): Flow<Result<Pair<List<ListItem>, List<ListItem>>>> = flow {
        try {
            val listItemsByCountry = mutableListOf<ListItem>()
            val homeLeaguesList = mutableListOf<ListItem>()

            // Single API call to fetch leagues
            val leagues = leagueRepository.getLeagues(LeagueQuery())
            if (leagues is Result.Success) {
                val sorted = leagues.data.response.orEmpty().filterNotNull()
                    .sortedForDisplay(coreUseCase.getCountryCode())

                // Process "Leagues By Country"
                sorted.groupBy { it.country }
                    .map { CountryLeagues(country = it.key, response = it.value) }
                    .let { listItemsByCountry.addAll(it) }

                // Process "Home Leagues"
                homeLeaguesList.addAll(sorted)
            }

            // Fetch ad positions
            val adUnit = leagueRepository.getListingUnit().firstOrNull()

            // Insert ads at specified positions
            adUnit?.secondaryValue?.let { items ->
                if (items.isNotEmpty()) {
                    val positions = items.stringToIntArraySafe()
                    positions.forEach { position ->
                        if (homeLeaguesList.size > position) {
                            homeLeaguesList.add(position, AdItem(-1)) // Insert ad in Home Leagues
                        }
                        if (listItemsByCountry.size > position) {
                            listItemsByCountry.add(
                                position,
                                AdItem(-1)
                            ) // Insert ad in Leagues By Country
                        }
                    }
                }
            }

            // Emit the combined result as a Pair
            emit(Result.Success(Pair(listItemsByCountry, homeLeaguesList)))

        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }.flowOn(Dispatchers.IO).catch { emit(Result.Error(it)) }


    fun getLeagueTabs() = leagueTabs[selectedYear]


    fun getLeagueById(leagueId: Int) = flow {
        mapLeagueData(LeagueQuery(id = leagueId))
    }.execute()

    fun getInjuries(query: FixtureQuery) = flow {
        mapInjuries(query)

    }.execute()


    private suspend fun FlowCollector<Result.Success<Injuries>>.mapInjuries(query: FixtureQuery) {
        val response = leagueRepository.getInjuries(query)
        emit(Result.Success(response))
    }

    private fun getTabsToBeActive(
        league: com.football.model.League?,
        coverage: Leagues.Response.Season.Coverage?
    ): List<LeagueSeasonItem> {
        val tabs = arrayListOf<LeagueSeasonItem>()
        if (coverage?.standings == true) {
            tabs.add(LeagueSeasonItem.TABLE)
        }

        if (league?.type == "Cup") {
            tabs.add(LeagueSeasonItem.KNOCKOUT)
        }

        tabs.add(LeagueSeasonItem.FIXTURES)

        if (coverage?.players == true) {
            tabs.add(LeagueSeasonItem.PLAYERS)
        }
        if (coverage?.fixtures?.statisticsPlayers == true) {
            tabs.add(LeagueSeasonItem.PLAYERS_STATS)
        }

        /*if (coverage?.predictions == true) {
            tabs.add(LeagueSeasonItem.PREDICTIONS)
        }

        if (coverage?.topAssists == true) {
            tabs.add(LeagueSeasonItem.TOP_ASSISTS)
        }*/

        /*if (coverage?.odds == true && !coreUseCase.isUserInIndia()) {
            tabs.add(LeagueSeasonItem.ODDS)
        }*/

        /*if (coverage?.topScorers == true) {
            tabs.add(LeagueSeasonItem.TOP_SCORERS)
        }

        if (coverage?.topCards == true) {
            tabs.add(LeagueSeasonItem.TOP_RED_CARDS)
            tabs.add(LeagueSeasonItem.TOP_YELLOW_CARDS)
        }*/
        if (coverage?.injuries == true) {
            tabs.add(LeagueSeasonItem.INJURIES)
        }

        // Seasons tab is always shown
        tabs.add(LeagueSeasonItem.SEASONS)

        return tabs
    }

    suspend fun getDetailAdUnit() = leagueRepository.getDetailAdUnit()
    private suspend fun FlowCollector<Result<Leagues>>.mapLeagueData(query: LeagueQuery) {
        val response = leagueRepository.getLeagueById(query)
        if (response is Result.Success) {
            response.data.response?.firstOrNull()?.apply {
                seasons?.map {
                    leagueTabs.put(
                        it?.year ?: 0,
                        getTabsToBeActive(this.league, coverage = it?.coverage)
                    )
                }
            }
        }
        // Always emit, including Result.Error — previously only Success was ever emitted, so a
        // failed call silently ended the flow and left the UI stuck showing its loading state
        // forever, with no error surfaced at all.
        emit(response)
    }

    fun extractSeasonsFromLeague(league: Leagues.Response?): Pair<List<Int>, Int> {
        val items = league?.seasons?.mapNotNull { it?.year } ?: emptyList()
        val reversed = items.reversed()
        val defaultYear = items.lastOrNull() ?: 2025
        return reversed to defaultYear
    }
}