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
import com.football.model.Odds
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
    suspend fun getFixtures(query: com.football.model.FixtureQuery): Fixtures
    suspend fun getFixtureDetail(query: com.football.model.FixtureQuery): FixtureDetail
    suspend fun getWidgetScore(query: com.football.model.FixtureQuery): FixtureDetail
    suspend fun getFixturesHeadtoHead(query: com.football.model.H2HQuery): FixtureH2H


    suspend fun getLeagues(query: com.football.model.LeagueQuery): Result<Leagues>
    suspend fun getLeagueById(query: com.football.model.LeagueQuery): Result<Leagues>

    suspend fun getTeams(query: com.football.model.TeamQuery): Teams

    suspend fun getCoachs(teamId: Int): Result<List<TeamCoach>>

    suspend fun getPlayersSeason(teamId: String): PlayerSeasons

    suspend fun getPlayersProfile(query: com.football.model.PlayerQuery): PlayerProfile

    suspend fun getPlayerStatistics(query: com.football.model.PlayerQuery): PlayerStatistics

    suspend fun getPlayerSquads(query: com.football.model.PlayerQuery): PlayerSquad


    suspend fun getTeamStatistics(query: com.football.model.TeamQuery): TeamStats

    suspend fun getVenues(query: com.football.model.VenueQuery): Result<List<Venue>>

    suspend fun getStandings(query: com.football.model.StandingQuery): Standings

    suspend fun getPredictions(fixture: String): FixturePredictions
    suspend fun getTransfers(query: com.football.model.TransferQuery): Transfers

    suspend fun getInjuries(query: com.football.model.FixtureQuery): Injuries
    suspend fun getAllPlayer(query: com.football.model.PlayerQuery): AllPlayers
    suspend fun getSuggestedTeams(): SuggestedTeams
    suspend fun getSuggestedPlayers(): Result<SuggestedPlayers>

    suspend fun getNewsByTopic(query: com.football.model.NewsQuery): Result<News>
    suspend fun getNewsByArticleId(articleId: String): Result<News.Data>

    suspend fun getOdds(query: com.football.model.OddsQuery): Odds
    suspend fun getOddsLive(query: com.football.model.OddsQuery): Odds
    suspend fun getTrophies(query: com.football.model.TrophyQuery): com.football.model.Trophies
    suspend fun getYouTubeVideos(type: String, id: String, query: String? = null, isShorts: Boolean? = null): List<com.football.model.YoutubeVideo>
    suspend fun getYouTubeVideoHub(): Map<String, List<com.football.model.YoutubeVideo>>
}