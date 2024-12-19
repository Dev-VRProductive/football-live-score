package com.football.domain.domain

import android.util.Log
import com.football.common.extensions.execute
import com.football.common.extensions.toLeague
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toTeams
import com.football.common.result.Result
import com.football.data.repository.league.LeagueRepository
import com.football.data.util.LeagueSeasonItem
import com.football.model.FixtureEvents
import com.football.model.Injuries
import com.football.model.Leagues
import com.football.model.Teams
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class LeagueUseCase @Inject constructor(private val leagueRepository: LeagueRepository) {

    private val leagueTabs = hashMapOf<Int, List<LeagueSeasonItem>>()
    private var selectedYear: Int = -1

    fun updateSelectYear(year: Int) {
        selectedYear = year
    }

    fun getLeagues(hashMap: HashMap<String, Any>) = flow {
        mapLeagues(hashMap)
    }.execute()

    fun getLeagueTabs() = leagueTabs[selectedYear]


    fun getLeagueById(leagueId: Int) = flow {
        mapLeagueData(hashMapOf("id" to leagueId))
    }.execute()

    fun getInjuries(hashMap: HashMap<String, Any>) = flow {
        mapInjuries(hashMap)

    }.execute()

    private suspend fun FlowCollector<Result.Success<Leagues>>.mapLeagues(hashMap: HashMap<String, Any>) {
        val response = leagueRepository.getLeagues(hashMap)
        emit(Result.Success(response))
    }

    private suspend fun FlowCollector<Result.Success<Injuries>>.mapInjuries(hashMap: HashMap<String, Any>) {
        val response = leagueRepository.getInjuries(hashMap)
        emit(Result.Success(response))
    }

    private fun getTabsToBeActive(coverage: Leagues.Response.Season.Coverage?): List<LeagueSeasonItem> {
        val tabs = arrayListOf<LeagueSeasonItem>()
        tabs.add(LeagueSeasonItem.FIXTURES)
        if (coverage?.players == true) {
            tabs.add(LeagueSeasonItem.PLAYERS)
        }
        /*if (coverage?.predictions == true) {
            tabs.add(LeagueSeasonItem.PREDICTIONS)
        }*/
        if (coverage?.topAssists == true) {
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
        }
        if (coverage?.injuries == true) {
            tabs.add(LeagueSeasonItem.INJURIES)
        }
        if (coverage?.standings == true) {
            tabs.add(LeagueSeasonItem.STANDINGS)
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