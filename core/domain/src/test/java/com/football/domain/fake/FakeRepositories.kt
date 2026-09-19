package com.football.domain.fake

import com.football.domain.repository.DataStoreRepository
import com.football.domain.repository.FavoriteRepository
import com.football.domain.repository.MatchRepository
import com.football.domain.repository.PollRepository
import com.football.model.AdUnit
import com.football.model.AppConfiguration
import com.football.model.FixtureDetail
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.FixtureQuery
import com.football.model.Fixtures
import com.football.model.H2HQuery
import com.football.model.InAppUpdateConfig
import com.football.model.Injuries
import com.football.model.League
import com.football.model.Odds
import com.football.model.OddsQuery
import com.football.model.Player
import com.football.model.PollStats
import com.football.model.Team
import com.football.model.remoteConfig.AdUnitsItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

/**
 * Minimal manual fakes for the domain-layer repository interfaces, following the project's
 * mock-free testing convention. These back [com.football.domain.domain.MatchUseCase] tests that
 * only exercise its pure/transformation functions, so most methods here just return safe,
 * predictable defaults rather than modeling real behavior.
 */
class FakeMatchRepository : MatchRepository {
    var fixtures: Fixtures = Fixtures()
    var fixtureDetail: FixtureDetail = FixtureDetail(emptyList())

    override suspend fun getFixtures(query: FixtureQuery): Fixtures = fixtures
    override suspend fun getFixtureDetail(query: FixtureQuery): FixtureDetail = fixtureDetail
    override suspend fun getWidgetDetail(query: FixtureQuery): FixtureDetail = fixtureDetail
    override suspend fun getPredictions(id: String): FixturePredictions =
        FixturePredictions(emptyList())

    override suspend fun getHeadToHead(query: H2HQuery): FixtureH2H = FixtureH2H(emptyList())
    override suspend fun getH2hUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getListingAdUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getDetailAdUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getRewardedAdUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getHomeAdUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getOdds(query: OddsQuery): Odds = Odds(emptyList())
    override suspend fun getOddsLive(query: OddsQuery): Odds = Odds(emptyList())
    override suspend fun getInjuries(query: FixtureQuery): Injuries = Injuries(emptyList())
    override suspend fun syncAdUnits() {}
    override suspend fun saveFallbackAdUnits(adUnits: List<AdUnitsItem>) {}
}

class FakeFavoriteRepository : FavoriteRepository {
    private val leagues = MutableStateFlow<List<League>>(emptyList())
    private val players = MutableStateFlow<List<Player>>(emptyList())
    private val teams = MutableStateFlow<List<Team>>(emptyList())

    override suspend fun addLeagueToFavorite(league: League, isSynced: Boolean) {
        leagues.value = leagues.value + league
    }

    override suspend fun removeLeagueToFavorite(league: League) {
        leagues.value = leagues.value.filterNot { it.id == league.id }
    }

    override suspend fun isLeagueFavorite(leagueId: String): Flow<League?> =
        flowOf(leagues.value.find { it.id.toString() == leagueId })

    override suspend fun addPlayerToFavorite(player: Player, isSynced: Boolean) {
        players.value = players.value + player
    }

    override suspend fun removePlayerToFavorite(player: Player) {
        players.value = players.value.filterNot { it.id == player.id }
    }

    override suspend fun isPlayerFavorite(playerId: String): Flow<Player?> =
        flowOf(players.value.find { it.id.toString() == playerId })

    override suspend fun addTeamToFavorite(teams: Team, isSynced: Boolean) {
        this.teams.value = this.teams.value + teams
    }

    override suspend fun removeTeamToFavorite(teams: Team) {
        this.teams.value = this.teams.value.filterNot { it.id == teams.id }
    }

    override suspend fun isTeamFavorite(teamId: String): Flow<Team?> =
        flowOf(teams.value.find { it.id.toString() == teamId })

    override suspend fun getAllLeagues(): Flow<List<League>> = leagues
    override suspend fun getAllPlayers(): Flow<List<Player>> = players
    override suspend fun getAllTeams(): Flow<List<Team>> = teams
}

class FakeDataStoreRepository : DataStoreRepository {
    private val values = mutableMapOf<String, Any>()

    override suspend fun getString(key: String): Flow<String> = flowOf(values[key] as? String ?: "")
    override suspend fun setValue(key: String, value: Any) {
        values[key] = value
    }

    override suspend fun onBoardingCompleted() {}
    override fun isBoardingCompleted(): Flow<Boolean> = flowOf(false)
    override fun isDataSync(): Flow<Boolean> = flowOf(false)
    override suspend fun onSyncCompleted() {}
    override suspend fun saveLanguage(ln: String) {}
    override fun getAppLanguage(): Flow<String> = flowOf("en")
    override fun getTheme(): Flow<String> = flowOf("system")
    override fun getAppConfiguration(): Flow<AppConfiguration> =
        flowOf(AppConfiguration(language = "en", appTheme = "system", isOnboardingDone = false))

    override fun getInAppUpdateConfiguration(): Flow<InAppUpdateConfig> =
        flowOf(InAppUpdateConfig(0L, 0L, "FLEXIBLE", false))

    override suspend fun saveTheme(ln: String) {}
    override suspend fun isDataSyncWithFireStore(): Flow<Boolean> = flowOf(false)
    override suspend fun saveInstallTime() {}
    override suspend fun isAppInstalledSaved(): Flow<Boolean> = flowOf(false)
    override fun getAppInstallTimeStamp(): Flow<Long> = flowOf(0L)
    override fun hasUserUsedFor7Days(): Flow<Boolean> = flowOf(false)
    override suspend fun isInAppReviewShown(): Flow<Boolean> = flowOf(false)
    override suspend fun isNotificationEventTriggered(): Flow<Boolean> = flowOf(false)
    override suspend fun notificationEventTriggered() {}
    override suspend fun inAppReviewShown() {}
}

class FakePollRepository : PollRepository {
    override suspend fun saveVote(fixtureId: Int, vote: String) {}
    override fun getVote(fixtureId: Int): Flow<String?> = flowOf(null)
    override suspend fun getGlobalStats(fixtureId: Int): PollStats = PollStats()
}
