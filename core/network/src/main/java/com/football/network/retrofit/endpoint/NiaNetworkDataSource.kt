package com.football.network.retrofit.endpoint

import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.FixtureEvents
import com.football.model.FixtureH2H
import com.football.model.FixtureLineup
import com.football.model.FixturePredictions
import com.football.model.FixtureStats
import com.football.model.Fixtures
import com.football.model.Injuries
import com.football.model.Leagues
import com.football.model.PlayerProfile
import com.football.model.PlayerSeasons
import com.football.model.PlayerSquad
import com.football.model.PlayerStatistics
import com.football.model.PlayerTeams
import com.football.model.PlayerTopAssists
import com.football.model.PlayerTopRedCard
import com.football.model.PlayerTopScores
import com.football.model.PlayerTopYellowCard
import com.football.model.Standings
import com.football.model.TeamCoach
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.Transfers
import com.football.model.Venue

interface NiaNetworkDataSource {
    suspend fun getFixtures(map: HashMap<String,Any>): Fixtures
    suspend fun getFixtureDetail(map: HashMap<String,Any>): FixtureDetail

    suspend fun getFixturesLineup(map: HashMap<String,Any> ): FixtureLineup

    suspend fun getFixturesHeadtoHead(map: HashMap<String,Any>): FixtureH2H

    suspend fun getFixturesEvents(map: HashMap<String,Any>): FixtureEvents
    suspend fun getFixtureStats(map: HashMap<String,Any>): FixtureStats

    
    suspend fun getLeagues(map: HashMap<String,Any>): Leagues
    suspend fun getLeagueById(map: HashMap<String,Any>): Leagues

    suspend fun getLeagueSeasons(map: HashMap<String,Any>): Result<List<Int>>
    
    suspend fun getTeams(map: HashMap<String,Any>): Teams

    suspend fun getCoachs(teamId:Int): Result<List<TeamCoach>>

    suspend fun getPlayersSeason(teamId: String): PlayerSeasons

    suspend fun getPlayersProfile(map: HashMap<String, Any>): PlayerProfile

    suspend fun getPlayerStatistics(map: HashMap<String, Any>): PlayerStatistics

    suspend fun getPlayerSquads(map: HashMap<String, Any>): PlayerSquad


    suspend fun getPlayerTeams(map: HashMap<String, Any>): PlayerTeams


    suspend fun getPlayerTopScores(map: HashMap<String, Any>): PlayerTopScores


    suspend fun getPlayerTopAssists(map: HashMap<String, Any>): PlayerTopAssists


    suspend fun getPlayerTopYellowCard(map: HashMap<String, Any>): PlayerTopYellowCard

    suspend fun getPlayerTopRedCard(map: HashMap<String, Any>): PlayerTopRedCard

    suspend fun getTeamStatistics(map: HashMap<String,Any>): TeamStats

    suspend fun getVenues(map: HashMap<String, Any>): Result<List<Venue>>

    suspend fun getStandings(map: HashMap<String, Any>):Standings

    suspend fun getPredictions(fixture:String): FixturePredictions
    suspend fun getTransfers(map: HashMap<String, Any>): Transfers

    suspend fun getInjuries(hashMap: HashMap<String, Any>): Injuries

}