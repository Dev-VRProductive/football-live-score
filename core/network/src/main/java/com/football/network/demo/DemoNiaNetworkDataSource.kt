package com.football.network.demo

import com.football.common.network.Dispatcher
import com.football.common.network.NiaDispatchers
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
import com.football.model.Standings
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
    override suspend fun getFixtures(map: HashMap<String, Any>): Fixtures =
        withContext(ioDispatcher) {
             if (map.contains("league")) {
                assets.open(LEAGUE_FIXTURES).use(networkJson::decodeFromStream)
            } else {
                assets.open(FIXTURES_JSON).use(networkJson::decodeFromStream)
            }
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getFixtureDetail(map: HashMap<String, Any>): FixtureDetail =
        withContext(ioDispatcher) {
            assets.open(FIXTURE_JSON).use(networkJson::decodeFromStream)
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getFixturesLineup(map: HashMap<String, Any>): FixtureLineup =
        withContext(ioDispatcher) {
            assets.open(LINEUPS).use(networkJson::decodeFromStream)
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getFixturesHeadtoHead(map: HashMap<String, Any>): FixtureH2H =
        withContext(ioDispatcher) {
            assets.open(HEAD_TO_HEAD_JSON).use(networkJson::decodeFromStream)
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getFixturesEvents(map: HashMap<String, Any>): FixtureEvents =
        withContext(ioDispatcher) {
            assets.open(EVENTS_JSON).use(networkJson::decodeFromStream)
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getFixtureStats(map: HashMap<String, Any>): FixtureStats =
        withContext(ioDispatcher) {
            assets.open(MATCH_STATS).use(networkJson::decodeFromStream)
        }


    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getLeagues(map: HashMap<String, Any>): Leagues =
        withContext(ioDispatcher) {
            if (map.contains("team")){
                assets.open(TEAM_LEAGUES).use(networkJson::decodeFromStream)
            }else{
                assets.open(LEAGUES).use(networkJson::decodeFromStream)
            }
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getLeagueById(map: HashMap<String, Any>): Leagues =
        withContext(ioDispatcher) {
            assets.open(LEAGUE).use(networkJson::decodeFromStream)
        }

    override suspend fun getLeagueSeasons(map: HashMap<String, Any>): Result<List<Int>> =
        TODO("Not yet implemented")


    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getTeams(map: HashMap<String, Any>): Teams = withContext(ioDispatcher) {
        assets.open(TEAM).use(networkJson::decodeFromStream)
    }

    override suspend fun getCoachs(teamId: Int): Result<List<TeamCoach>> {
        TODO("Not yet implemented")
    }

    override suspend fun getPlayersSeason(teamId: String): PlayerSeasons {
        TODO("Not yet implemented")
    }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getPlayersProfile(map: HashMap<String, Any>): PlayerProfile =
        withContext(ioDispatcher) {
            assets.open(PLAYER_PROFILE).use(networkJson::decodeFromStream)
        }


    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getPlayerStatistics(map: HashMap<String, Any>): PlayerStatistics =
        withContext(ioDispatcher) {

            if (map.contains("id")) {
                assets.open(PLAYER_STATS).use(networkJson::decodeFromStream)
            } else {
                assets.open(LEAGUE_PLAYERS).use(networkJson::decodeFromStream)

            }
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getPlayerSquads(map: HashMap<String, Any>): PlayerSquad =
        withContext(ioDispatcher) {
            assets.open(PLAYER_SQUAD).use(networkJson::decodeFromStream)
        }

    override suspend fun getPlayerTeams(map: HashMap<String, Any>) =
        TODO("Not yet implemented")


    override suspend fun getPlayerTopScores(map: HashMap<String, Any>) =
        TODO("Not yet implemented")


    override suspend fun getPlayerTopAssists(map: HashMap<String, Any>) =
        TODO("Not yet implemented")


    override suspend fun getPlayerTopYellowCard(map: HashMap<String, Any>) =
        TODO("Not yet implemented")


    override suspend fun getPlayerTopRedCard(map: HashMap<String, Any>) =
        TODO("Not yet implemented")


    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getTeamStatistics(map: HashMap<String, Any>): TeamStats =
        withContext(ioDispatcher) {
            assets.open(TEAM_STATS).use(networkJson::decodeFromStream)
        }

    override suspend fun getVenues(map: HashMap<String, Any>): Result<List<Venue>> {
        TODO("Not yet implemented")
    }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getStandings(map: HashMap<String, Any>): Standings =
        withContext(ioDispatcher) {
            assets.open(STANDINGS).use(networkJson::decodeFromStream)
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getPredictions(fixture: String): FixturePredictions=
        withContext(ioDispatcher) {
            assets.open(PREDICTIONS).use(networkJson::decodeFromStream)
        }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun getTransfers(map: HashMap<String, Any>): Transfers {
        return if (map.contains("team")) {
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
    override suspend fun getInjuries(hashMap: HashMap<String, Any>): Injuries =
        withContext(ioDispatcher) {
            assets.open(INJURIES).use(networkJson::decodeFromStream)
        }
}
