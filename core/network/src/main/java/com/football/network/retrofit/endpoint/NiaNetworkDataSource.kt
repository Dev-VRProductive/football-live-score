package com.football.network.retrofit.endpoint

import com.football.common.result.Result
import com.football.model.AllPlayers
import com.football.model.FixtureDetail
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.Fixtures
import com.football.model.Injuries
import com.football.model.Leagues
import com.football.model.News
import com.football.model.NewsKeywords
import com.football.model.PlayerProfile
import com.football.model.PlayerSeasons
import com.football.model.PlayerSquad
import com.football.model.PlayerStatistics
import com.football.model.Standings
import com.football.model.SuggestedPlayers
import com.football.model.SuggestedTeams
import com.football.model.TeamCoach
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.Transfers
import com.football.model.Venue

interface NiaNetworkDataSource {
    suspend fun getFixtures(map: HashMap<String, Any>): Fixtures
    suspend fun getFixtureDetail(map: HashMap<String, Any>): FixtureDetail
    suspend fun getWidgetScore(map: HashMap<String, Any>): FixtureDetail
    suspend fun getFixturesHeadtoHead(map: HashMap<String, Any>): FixtureH2H


    suspend fun getLeagues(map: HashMap<String, Any>): Result<Leagues>
    suspend fun getLeagueById(map: HashMap<String, Any>): Result<Leagues>

    suspend fun getTeams(map: HashMap<String, Any>): Teams

    suspend fun getCoachs(teamId: Int): Result<List<TeamCoach>>

    suspend fun getPlayersSeason(teamId: String): PlayerSeasons

    suspend fun getPlayersProfile(map: HashMap<String, Any>): PlayerProfile

    suspend fun getPlayerStatistics(map: HashMap<String, Any?>): PlayerStatistics

    suspend fun getPlayerSquads(map: HashMap<String, Any>): PlayerSquad


    suspend fun getTeamStatistics(map: HashMap<String, Any>): TeamStats

    suspend fun getVenues(map: HashMap<String, Any>): Result<List<Venue>>

    suspend fun getStandings(map: HashMap<String, Any>): Standings

    suspend fun getPredictions(fixture: String): FixturePredictions
    suspend fun getTransfers(map: HashMap<String, Any>): Transfers

    suspend fun getInjuries(hashMap: HashMap<String, Any>): Injuries
    suspend fun getAllPlayer(hashMap: HashMap<String, Any>): AllPlayers
    suspend fun getSuggestedTeams(): SuggestedTeams
    suspend fun getSuggestedPlayers(): Result<SuggestedPlayers>

    suspend fun getTrendingNewsKeywords(): Result<NewsKeywords>
    suspend fun getNewsByTopic(hashMap: HashMap<String, Any>): Result<News>

}