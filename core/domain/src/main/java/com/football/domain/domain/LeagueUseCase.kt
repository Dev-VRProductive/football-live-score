package com.football.domain.domain

import android.util.Log
import com.football.common.extensions.execute
import com.football.common.extensions.stringToIntArraySafe
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.data.repository.datastore.DataStoreRepository
import com.football.data.repository.league.LeagueRepository
import com.football.data.util.LeagueSeasonItem
import com.football.datastore.keys.PreferencesKeys
import com.football.model.AdItem
import com.football.model.CountryLeagues
import com.football.model.Injuries
import com.football.model.Leagues
import com.football.model.ListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.collections.map

class LeagueUseCase @Inject constructor(
    private val leagueRepository: LeagueRepository,
    private val dataStoreRepository: DataStoreRepository,
) {

    private val leagueTabs = hashMapOf<Int, List<LeagueSeasonItem>>()
    private var selectedYear: Int = -1

    fun updateSelectYear(year: Int) {
        selectedYear = year
    }

    fun getLeagues(hashMap: HashMap<String, Any>): Flow<Result<Leagues>> = flow {
        try {
            val networkLeagues = leagueRepository.getLeagues(hashMap)
            emit(networkLeagues)
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }.execute()

    suspend fun getSuggestedCountries()= dataStoreRepository.getString(PreferencesKeys.SUGGESTED_COUNTRY)

    suspend fun getLeaguesAdUnit() = leagueRepository.getListingUnit()

    fun getLeaguesByCountry(): Flow<Result<List<ListItem>>> = flow {
        try {
            val leaguesFlow = flow {
                try {
                    val listItems: MutableList<ListItem> = mutableListOf()

                    val leagues = leagueRepository.getLeagues(hashMapOf())
                    if (leagues is Result.Success) {
                        leagues.data.response?.groupBy { it?.country }
                            ?.map { CountryLeagues(country = it.key, response = it.value) }
                            ?.let { listItems.addAll(it) }
                    }

                    emit(listItems) // Emit correctly typed list
                } catch (e: Exception) {
                    emit(emptyList()) // Emit empty list on error
                    throw e
                }
            }

            val adUnitFlow = leagueRepository.getListingUnit()
                .catch { e ->
                    emit(null)
                }

            combine(leaguesFlow, adUnitFlow) { leaguesList, adUnit ->
                val mutableLeaguesList = leaguesList.toMutableList() // Ensures mutability

                adUnit?.secondaryValue?.let { items ->
                    if (items.isNotEmpty()) {
                        val positions = items.stringToIntArraySafe()
                        positions.forEach { position ->
                            if (mutableLeaguesList.size > position) {
                                mutableLeaguesList.add(position, AdItem(-1)) // Insert ad item safely
                            }
                        }
                    }
                }

                Result.Success(mutableLeaguesList as List<ListItem>) // Ensure correct return type
            }.collect { result ->
                emit(result)
            }

        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }.flowOn(Dispatchers.IO).catch { e ->
        emit(Result.Error(e))
    }





    fun getHomeLeagues(): Flow<Result<List<ListItem>>> = channelFlow {
        try {
            val listItems = arrayListOf<ListItem>()
            val leagues= leagueRepository.getLeagues(hashMapOf())
            if (leagues is Result.Success){

                leagues.data.response?.map {
                    it.let {
                        listItems.add(it as ListItem)
                    }
                }
                leagueRepository.getListingUnit().flatMapConcat { adUnit ->  // Use flatMapConcat
                    Log.d( "getHomeMatches: ",adUnit.toStringOrEmpty() )
                    if (adUnit != null) {
                        val items = adUnit.secondaryValue
                        if (items?.isNotEmpty() == true) {
                            val positions = items.stringToIntArraySafe()
                            positions.forEach { position ->
                                if (listItems.size > position) {
                                    listItems.add(position, AdItem(-1))
                                }
                            }
                        }
                    }
                    flowOf(Result.Success(listItems)) // Emit the Result<List<ListItem>>
                }.collect { // Collect the flow from flatMapConcat
                    send(it)
                }
            }


        } catch (e: Exception) {
            Log.d( "getHomeLeagues: ", e.localizedMessage.toStringOrEmpty())
            send(Result.Error(e))
        }
    }.flowOn(Dispatchers.IO).catch {
        Log.d("FlowError: ", it.localizedMessage.toStringOrEmpty())
        emit(Result.Error(it))

    }

    fun getLeagueTabs() = leagueTabs[selectedYear]


    fun getLeagueById(leagueId: Int) = flow {
        mapLeagueData(hashMapOf("id" to leagueId))
    }.execute()

    fun getInjuries(hashMap: HashMap<String, Any>) = flow {
        mapInjuries(hashMap)

    }.execute()


    private suspend fun FlowCollector<Result.Success<Injuries>>.mapInjuries(hashMap: HashMap<String, Any>) {
        val response = leagueRepository.getInjuries(hashMap)
        emit(Result.Success(response))
    }

    private fun getTabsToBeActive(coverage: Leagues.Response.Season.Coverage?): List<LeagueSeasonItem> {
        val tabs = arrayListOf<LeagueSeasonItem>()
        if (coverage?.standings == true) {
            tabs.add(LeagueSeasonItem.TABLE)
        }
        tabs.add(LeagueSeasonItem.FIXTURES)

        if (coverage?.players == true) {
            tabs.add(LeagueSeasonItem.PLAYERS)
        }
        if (coverage?.fixtures?.statisticsPlayers==true){
            tabs.add(LeagueSeasonItem.PLAYERS_STATS)
        }

        /*if (coverage?.predictions == true) {
            tabs.add(LeagueSeasonItem.PREDICTIONS)
        }*//*if (coverage?.topAssists == true) {
            tabs.add(LeagueSeasonItem.TOP_ASSISTS)
        }
        if (coverage?.odds == true) {
            tabs.add(LeagueSeasonItem.ODDS)
        }
        if (coverage?.topScorers == true) {
            tabs.add(LeagueSeasonItem.TOP_SCORERS)
        }
        if (coverage?.topCards == true) {
            tabs.add(LeagueSeasonItem.TOP_RED_CARDS)
            tabs.add(LeagueSeasonItem.TOP_YELLOW_CARDS)
        }*/
        if (coverage?.injuries == true) {
            tabs.add(LeagueSeasonItem.INJURIES)
        }

        return tabs
    }

    private suspend fun FlowCollector<Result.Success<Leagues>>.mapLeagueData(hashMap: HashMap<String, Any>) {
        val response = leagueRepository.getLeagueById(hashMap)
        if (response is Result.Success){

            response.data.response?.firstOrNull()?.apply {
                seasons?.map {
                    leagueTabs.put(it?.year ?: 0, getTabsToBeActive(coverage = it?.coverage))
                }
            }
            emit(response as Result.Success<Leagues>)
        }
    }

}