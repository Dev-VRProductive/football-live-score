package com.football.network.demo

import com.football.common.network.Dispatcher
import com.football.common.network.NiaDispatchers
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
import com.football.network.JvmUnitTestDemoAssetManager
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import okio.use
import javax.inject.Inject

/**
 * [NiaNetworkDataSource] implementation that provides static news resources to aid development
 */
class DemoNiaNetworkDataSource @Inject constructor(
    @Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    private val networkJson: Json,
    private val assets: DemoAssetManager = JvmUnitTestDemoAssetManager
) : NiaNetworkDataSource {

    companion object {
        private const val EVENTS_JSON = "events.json"
        private const val FIXTURES_JSON = "fixtures.json"
        private const val FIXTURE_JSON = "fixture.json"
        private const val HEAD_TO_HEAD_JSON = "headtohead.json"
        private const val LINEUPS = "lineup.json"
        private const val LEAGUE_PLAYERS = "league_players.json"
        private const val MATCH_STATS = "match_stats.json"
        private const val LEAGUES = "leagues.json"
        private const val TEAM_LEAGUES = "team_league.json"
        private const val LEAGUE = "league.json"
        private const val TEAM = "team.json"
        private const val TEAM_STATS = "team_stats.json"
        private const val STANDINGS = "standings.json"
        private const val TEAM_TRANSFER = "team_transfer.json"
        private const val PLAYER_SQUAD = "squad.json"
        private const val PLAYER_STATS = "player_statistics.json"
        private const val PLAYER_PROFILE = "player_profile.json"
        private const val INJURIES = "injuries.json"
        private const val LEAGUE_FIXTURES = "league_fixtures.json"
        private const val PREDICTIONS = "predictions.json"
    }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getFixtures(query: com.football.model.FixtureQuery): Fixtures =
        withContext(ioDispatcher) {
            if (query.leagueId != null) {
                assets.open(LEAGUE_FIXTURES).use(networkJson::decodeFromStream)
            } else {
                assets.open(FIXTURES_JSON).use(networkJson::decodeFromStream)
            }
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getFixtureDetail(query: com.football.model.FixtureQuery): FixtureDetail =
        withContext(ioDispatcher) {
            assets.open(FIXTURE_JSON).use(networkJson::decodeFromStream)
        }

    override suspend fun getWidgetScore(query: com.football.model.FixtureQuery): FixtureDetail {
        return FixtureDetail(response = emptyList())
    }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getFixturesHeadtoHead(query: com.football.model.H2HQuery): FixtureH2H =
        withContext(ioDispatcher) {
            assets.open(HEAD_TO_HEAD_JSON).use(networkJson::decodeFromStream)
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getLeagues(query: com.football.model.LeagueQuery): Result<Leagues> =
        withContext(ioDispatcher) {
            if (query.teamId != null) {
                assets.open(TEAM_LEAGUES).use(networkJson::decodeFromStream)
            } else {
                assets.open(LEAGUES).use(networkJson::decodeFromStream)
            }
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getLeagueById(query: com.football.model.LeagueQuery): Result<Leagues> =
        withContext(ioDispatcher) {
            assets.open(LEAGUE).use(networkJson::decodeFromStream)
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getTeams(query: com.football.model.TeamQuery): Teams = withContext(ioDispatcher) {
        assets.open(TEAM).use(networkJson::decodeFromStream)
    }

    override suspend fun getCoachs(teamId: Int): Result<List<TeamCoach>> {
        return Result.Success(emptyList())
    }

    override suspend fun getPlayersSeason(teamId: String): PlayerSeasons {
        return PlayerSeasons(response = emptyList())
    }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getPlayersProfile(query: com.football.model.PlayerQuery): PlayerProfile =
        withContext(ioDispatcher) {
            assets.open(PLAYER_PROFILE).use(networkJson::decodeFromStream)
        }


    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getPlayerStatistics(query: com.football.model.PlayerQuery): PlayerStatistics =
        withContext(ioDispatcher) {

            if (query.id != null) {
                assets.open(PLAYER_STATS).use(networkJson::decodeFromStream)
            } else {
                assets.open(LEAGUE_PLAYERS).use(networkJson::decodeFromStream)

            }
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getPlayerSquads(query: com.football.model.PlayerQuery): PlayerSquad =
        withContext(ioDispatcher) {
            assets.open(PLAYER_SQUAD).use(networkJson::decodeFromStream)
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getTeamStatistics(query: com.football.model.TeamQuery): TeamStats =
        withContext(ioDispatcher) {
            assets.open(TEAM_STATS).use(networkJson::decodeFromStream)
        }

    override suspend fun getVenues(query: com.football.model.VenueQuery): Result<List<Venue>> {
        return Result.Success(emptyList())
    }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getStandings(query: com.football.model.StandingQuery): Standings =
        withContext(ioDispatcher) {
            assets.open(STANDINGS).use(networkJson::decodeFromStream)
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getPredictions(fixture: String): FixturePredictions =
        withContext(ioDispatcher) {
            assets.open(PREDICTIONS).use(networkJson::decodeFromStream)
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getTransfers(query: com.football.model.TransferQuery): Transfers {
        return if (query.team != null) {
            withContext(ioDispatcher) {
                assets.open(TEAM_TRANSFER).use(networkJson::decodeFromStream)
            }
        } else {
            withContext(ioDispatcher) {
                assets.open(TEAM_TRANSFER).use(networkJson::decodeFromStream)
            }

        }
    }

     @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getInjuries(query: com.football.model.FixtureQuery): Injuries =
        withContext(ioDispatcher) {
            assets.open(INJURIES).use(networkJson::decodeFromStream)
        }

    override suspend fun getAllPlayer(query: com.football.model.PlayerQuery): AllPlayers {
        return withContext(ioDispatcher) {
            assets.open(PLAYER_SQUAD).use(networkJson::decodeFromStream)
        }

    }


    override suspend fun getSuggestedTeams(): SuggestedTeams {
        return SuggestedTeams(teams = emptyList())
    }

    override suspend fun getSuggestedPlayers(): Result<SuggestedPlayers> {
        return Result.Success(SuggestedPlayers(players = emptyList()))
    }

    override suspend fun getTrendingNewsKeywords(): Result<NewsKeywords> {
        return Result.Success(NewsKeywords(keywords = emptyList()))
    }

    override suspend fun getNewsByTopic(query: com.football.model.NewsQuery): Result<News> {
        return Result.Success(News(data = emptyList(), pagination = null))
    }

    override suspend fun getOdds(query: com.football.model.OddsQuery): Odds {
        return Odds(
            response = emptyList()
        )
    }

    override suspend fun getTrophies(query: com.football.model.TrophyQuery): com.football.model.Trophies {
        return com.football.model.Trophies(
            response = emptyList()
        )
    }

}
