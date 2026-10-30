package com.football.network.retrofit.endpoint

import com.football.model.PollStats
import com.football.model.PollVoteRequest

interface NiaNetworkDataSource {
    suspend fun getFixtures(query: com.football.model.FixtureQuery): com.football.model.Fixtures
    suspend fun getFixtureDetail(query: com.football.model.FixtureQuery): com.football.model.FixtureDetail
    suspend fun getWidgetScore(query: com.football.model.FixtureQuery): com.football.model.FixtureDetail
    suspend fun getFixturesHeadtoHead(query: com.football.model.H2HQuery): com.football.model.FixtureH2H
    suspend fun getLeagues(query: com.football.model.LeagueQuery): com.football.common.result.Result<com.football.model.Leagues>
    suspend fun getLeagueById(query: com.football.model.LeagueQuery): com.football.common.result.Result<com.football.model.Leagues>
    suspend fun getTeams(query: com.football.model.TeamQuery): com.football.model.Teams
    suspend fun getCoachs(teamId: Int): com.football.common.result.Result<List<com.football.model.TeamCoach>>
    suspend fun getPlayersSeason(teamId: String): com.football.model.PlayerSeasons
    suspend fun getPlayersProfile(query: com.football.model.PlayerQuery): com.football.model.PlayerProfile
    suspend fun getPlayerStatistics(query: com.football.model.PlayerQuery): com.football.model.PlayerStatistics
    suspend fun getPlayerSquads(query: com.football.model.PlayerQuery): com.football.model.PlayerSquad
    suspend fun getTeamStatistics(query: com.football.model.TeamQuery): com.football.model.TeamStats
    suspend fun getVenues(query: com.football.model.VenueQuery): com.football.common.result.Result<List<com.football.model.Venue>>
    suspend fun getStandings(query: com.football.model.StandingQuery): com.football.model.Standings
    suspend fun getPredictions(fixture: String): com.football.model.FixturePredictions
    suspend fun getTransfers(query: com.football.model.TransferQuery): com.football.model.Transfers
    suspend fun getInjuries(query: com.football.model.FixtureQuery): com.football.model.Injuries
    suspend fun getAllPlayer(query: com.football.model.PlayerQuery): com.football.model.AllPlayers
    suspend fun getSuggestedTeams(): com.football.model.SuggestedTeams
    suspend fun getSuggestedPlayers(): com.football.common.result.Result<com.football.model.SuggestedPlayers>
    suspend fun getNewsByTopic(query: com.football.model.NewsQuery): com.football.common.result.Result<com.football.model.News>
    suspend fun getNewsByArticleId(articleId: String): com.football.common.result.Result<com.football.model.News.Data>
    suspend fun getOdds(query: com.football.model.OddsQuery): com.football.model.Odds
    suspend fun getOddsLive(query: com.football.model.OddsQuery): com.football.model.Odds
    suspend fun getTrophies(query: com.football.model.TrophyQuery): com.football.model.Trophies
    suspend fun getYouTubeVideos(
        type: String,
        id: String,
        query: String? = null,
        isShorts: Boolean? = null
    ): List<com.football.model.YoutubeVideo>

    suspend fun getYouTubeVideoHub(): Map<String, List<com.football.model.YoutubeVideo>>
    suspend fun getPollStats(fixtureId: Int): PollStats
    suspend fun submitVote(request: PollVoteRequest): retrofit2.Response<Unit>
    suspend fun getAdsConfig(): com.football.model.NetworkAdsConfig
    suspend fun getFavoritesBootstrap(country: String? = null): com.football.model.FavoritesBootstrapResponse
}
