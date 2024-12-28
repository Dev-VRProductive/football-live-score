package com.football.domain.domain

import android.util.Log
import com.football.common.extensions.execute
import com.football.common.result.Result
import com.football.data.repository.datastore.DataStoreRepository
import com.football.data.repository.league.LeagueRepository
import com.football.data.util.LeagueSeasonItem
import com.football.model.Injuries
import com.football.model.Leagues
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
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

    fun getLeagues(hashMap: HashMap<String, Any>) : Flow<Result<Leagues>> = flow {
        emit(Result.Loading())
        try {
            val networkLeagues = leagueRepository.getLeagues(hashMap)
            emit(Result.Success(networkLeagues))
           /* if (hashMap.contains("team")){
                val networkLeagues = leagueRepository.getLeagues(hashMap)
                emit(Result.Success(networkLeagues))
            }else{
                val cachedLeagues = dataStoreRepository.getLeagues()
                val time = dataStoreRepository.getApiCallInterval(LEAGUES_LISTING_INTERVAL).firstOrNull()
                if (time!=null && cachedLeagues.firstOrNull()!=null){
                cachedLeagues.map {
                    val timeStamp=it?.timeStamp
                    if (timeStamp!=null && isApiCallExpired(timeStamp,time)){
                        if (hashMap.isEmpty()){
                            emit(Result.Success(it))
                        }else if (hashMap.contains("search")){
                            val searchLeagues= it.response?.filter { it?.league?.name?.contains(hashMap["search"].toString(),true)==true }
                            it.response=searchLeagues
                            Log.e("getLeagues: ", searchLeagues?.size.toStringOrEmpty())
                            if (it.response.isNullOrEmpty()){
                                emit(Result.Error(Exception()))
                            }else{
                                emit(Result.Success(it))
                            }
                        }else{
                            callLeagueApiAndSave(hashMap)
                        }
                    }else{
                        callLeagueApiAndSave(hashMap)
                    }
                }

                }else{
                    callLeagueApiAndSave(hashMap)
                }
            }*/

        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    private suspend fun callLeagueApiAndSave(hashMap: HashMap<String, Any>): Leagues {
        val networkLeagues =
            leagueRepository.getLeagues(hashMap) // Assuming this returns Flow<Result<Leagues>>
        dataStoreRepository.saveLeagues(networkLeagues)
        return networkLeagues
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
        }*/
        /*if (coverage?.topAssists == true) {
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