package com.football.domain.domain

import android.util.Log
import com.football.common.extensions.execute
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
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class LeagueUseCase @Inject constructor(
    private val leagueRepository: LeagueRepository,
    private val dataStoreRepository: DataStoreRepository
) {

    private val leagueTabs = hashMapOf<Int, List<LeagueSeasonItem>>()
    private var selectedYear: Int = -1

    fun updateSelectYear(year: Int) {
        selectedYear = year
    }

    fun getLeagues(hashMap: HashMap<String, Any>): Flow<Result<Leagues>> = flow {
        try {
            val networkLeagues = leagueRepository.getLeagues(hashMap)
            emit(Result.Success(networkLeagues))
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }.execute()

    suspend fun getSuggestedCountries()= dataStoreRepository.getString(PreferencesKeys.SUGGESTED_COUNTRY)


    fun getLeaguesByCountry(): Flow<Result<List<ListItem>>> = channelFlow {
        try {
            val listItems = arrayListOf<ListItem>()
            val leagues= leagueRepository.getLeagues(hashMapOf())

            leagues.response?.groupBy {
                it?.country
            }?.map {
                listItems.add(CountryLeagues(country = it.key, response = it.value))
            }

            if (listItems.size>5){
                listItems.add(5,AdItem())
            }

            send(Result.Success(listItems))


        } catch (e: Exception) {
            Log.e( "getHomeLeagues: ", e.localizedMessage)
            send(Result.Error(e))
        }
    }.flowOn(Dispatchers.IO).catch {
        Log.e("FlowError: ", it.localizedMessage)
        emit(Result.Error(it))

    }

    fun getHomeLeagues(): Flow<Result<List<ListItem>>> = channelFlow {
        try {
            val listItems = arrayListOf<ListItem>()
            val leagues= leagueRepository.getLeagues(hashMapOf())
            leagues.response?.map {
                it.let {
                    listItems.add(it as ListItem)
                }
            }

            if (listItems.size>5){
                listItems.add(5,AdItem())
            }

            send(Result.Success(listItems))
          /*  val cachedLeagues = dataStoreRepository.getLeagues().firstOrNull()?.response
            val time = dataStoreRepository.getApiCallInterval(LEAGUES_LISTING_INTERVAL).firstOrNull()
            val leagueTimeStamp = dataStoreRepository.getTimeStamp(LEAGUES).firstOrNull()
            Log.e( "getHomeLeagues: ", "$time ${cachedLeagues?.size} ${leagueTimeStamp}")
            if (time != null && !cachedLeagues.isNullOrEmpty()) {
                Log.e( "getHomeLeagues: ", "$time ${cachedLeagues.size} ${leagueTimeStamp}")
                if (leagueTimeStamp != null && isApiCallNotExpired(leagueTimeStamp, time)) {
                    send(Result.Success(cachedLeagues))
                } else {
                    send(Result.Success(callLeagueApiAndSave()))
                }
            } else {
                Log.e( "getHomeLeagues: ", "$time ${cachedLeagues?.size} ${leagueTimeStamp}")

                send(Result.Success(callLeagueApiAndSave()))
            }*/


        } catch (e: Exception) {
            Log.e( "getHomeLeagues: ", e.localizedMessage)
            send(Result.Error(e))
        }
    }.flowOn(Dispatchers.IO).catch {
        Log.e("FlowError: ", it.localizedMessage)
        emit(Result.Error(it))

    }


    private suspend fun callLeagueApiAndSave(): List<Leagues.Response?> {
        val leagues= leagueRepository.getLeagues(hashMapOf())
        //dataStoreRepository.saveLeagues(leagues)
       // dataStoreRepository.setTimeStamp(LEAGUES)
        return leagues.response?: arrayListOf()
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

        response.response?.firstOrNull()?.apply {
            seasons?.map {
                leagueTabs.put(it?.year ?: 0, getTabsToBeActive(coverage = it?.coverage))
            }
        }
        emit(Result.Success(response))
    }

}