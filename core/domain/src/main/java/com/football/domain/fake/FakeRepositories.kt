package com.football.domain.fake

import kotlinx.coroutines.flow.map
import com.football.common.result.Result
import com.football.domain.repository.DataStoreRepository
import com.football.domain.repository.FavoriteRepository
import com.football.domain.repository.LeagueRepository
import com.football.domain.repository.MatchRepository
import com.football.domain.repository.PlayerRepository
import com.football.domain.repository.PollRepository
import com.football.domain.repository.TeamRepository
import com.football.domain.repository.VideoRepository
import com.football.model.AdUnit
import com.football.model.AllPlayers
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
import com.football.model.LeagueQuery
import com.football.model.Leagues
import com.football.model.Odds
import com.football.model.OddsQuery
import com.football.model.Player
import com.football.model.PlayerProfile
import com.football.model.PlayerQuery
import com.football.model.PlayerSeasons
import com.football.model.PlayerSquad
import com.football.model.PlayerStatistics
import com.football.model.PollStats
import com.football.model.SuggestedPlayers
import com.football.model.SuggestedTeams
import com.football.model.Team
import com.football.model.TeamCoach
import com.football.model.TeamQuery
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.Trophies
import com.football.model.TrophyQuery
import com.football.model.Transfers
import com.football.model.TransferQuery
import com.football.model.YoutubeVideo
import com.football.model.remoteConfig.AdUnitsItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

/**
 * Standard manual fakes for domain-layer repository interfaces, following the project's
 * mock-free testing convention. Shared across domain and feature test suites.
 */
class FakeMatchRepository : MatchRepository {
    var fixtures: Fixtures = Fixtures()
    var fixtureDetail: FixtureDetail = FixtureDetail(emptyList())

    override suspend fun getFixtures(query: FixtureQuery, forceRefresh: Boolean): Fixtures = fixtures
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
    override suspend fun getInterstitialAdUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getOdds(query: OddsQuery): Odds = Odds(emptyList())
    override suspend fun getOddsLive(query: OddsQuery): Odds = Odds(emptyList())
    var liveMatchFlow: Flow<com.football.model.LiveMatchUpdate> = flowOf()

    override suspend fun getInjuries(query: FixtureQuery): Injuries = Injuries(emptyList())
    override fun observeLiveMatch(fixtureId: Long): Flow<com.football.model.LiveMatchUpdate> = liveMatchFlow
    override suspend fun syncAdUnits() {}
    override suspend fun saveFallbackAdUnits(adUnits: List<AdUnitsItem>) {}
}

class FakeFavoriteRepository : FavoriteRepository {
    private val leagues = MutableStateFlow<List<League>>(emptyList())
    private val players = MutableStateFlow<List<Player>>(emptyList())
    private val teams = MutableStateFlow<List<Team>>(emptyList())

    override suspend fun addLeagueToFavorite(league: League, isSynced: Boolean) {
        leagues.value += league
    }

    override suspend fun removeLeagueToFavorite(league: League) {
        leagues.value = leagues.value.filterNot { it.id == league.id }
    }

    override suspend fun isLeagueFavorite(leagueId: String): Flow<League?> =
        flowOf(leagues.value.find { it.id.toString() == leagueId })

    override suspend fun addPlayerToFavorite(player: Player, isSynced: Boolean) {
        players.value += player
    }

    override suspend fun removePlayerToFavorite(player: Player) {
        players.value = players.value.filterNot { it.id == player.id }
    }

    override suspend fun isPlayerFavorite(playerId: String): Flow<Player?> =
        flowOf(players.value.find { it.id.toString() == playerId })

    override suspend fun addTeamToFavorite(teams: Team, isSynced: Boolean) {
        this.teams.value += teams
    }

    override suspend fun removeTeamToFavorite(teams: Team) {
        this.teams.value = this.teams.value.filterNot { it.id == teams.id }
    }

    override suspend fun isTeamFavorite(teamId: String): Flow<Team?> =
        flowOf(teams.value.find { it.id.toString() == teamId })

    override suspend fun getAllLeagues(): Flow<List<League>> = leagues
    override suspend fun getAllPlayers(): Flow<List<Player>> = players
    override suspend fun getAllTeams(): Flow<List<Team>> = teams
    override suspend fun getFavoritesBootstrap(country: String?): com.football.model.FavoritesBootstrapResponse =
        com.football.model.FavoritesBootstrapResponse()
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

class FakeVideoRepository : VideoRepository {
    var videos: List<YoutubeVideo> = emptyList()
    var videoHub: Map<String, List<YoutubeVideo>> = emptyMap()
    var shortsAdUnit: AdUnit? = null

    override fun getVideos(
        type: String,
        id: String,
        query: String?,
        isShorts: Boolean?
    ): Flow<List<YoutubeVideo>> = flowOf(videos)

    override fun getVideoHub(): Flow<Map<String, List<YoutubeVideo>>> = flowOf(videoHub)

    override fun getShortsAdUnit(): Flow<AdUnit?> = flowOf(shortsAdUnit)
}

class FakeLeagueRepository : LeagueRepository {
    var leaguesResult: Result<Leagues> = Result.Success(Leagues())
    var leagueByIdResult: Result<Leagues> = Result.Success(Leagues())
    var injuries: Injuries = Injuries(emptyList())

    override suspend fun getLeagues(query: LeagueQuery): Result<Leagues> = leaguesResult
    override suspend fun getLeagueById(query: LeagueQuery): Result<Leagues> = leagueByIdResult
    override suspend fun getInjuries(query: FixtureQuery): Injuries = injuries
    override suspend fun getListingUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getDetailAdUnit(): Flow<AdUnit?> = flowOf(null)
}

class FakeTeamRepository : TeamRepository {
    var teams: Teams = Teams(emptyList())
    var matches: Fixtures = Fixtures(emptyList())
    var teamStats: TeamStats = TeamStats()
    var teamCoaches: Result<List<TeamCoach>> = Result.Success(emptyList())
    var transfers: Transfers = Transfers(emptyList())
    var squads: PlayerSquad = PlayerSquad(emptyList())
    var suggestedTeams: SuggestedTeams = SuggestedTeams(emptyList())
    var trophies: Trophies = Trophies(emptyList())

    override suspend fun getTeams(query: TeamQuery): Teams = teams
    override suspend fun getMatches(query: FixtureQuery): Fixtures = matches
    override suspend fun getTeamStatistics(query: TeamQuery): TeamStats = teamStats
    override suspend fun getTeamCoachs(teamId: Int): Result<List<TeamCoach>> = teamCoaches
    override suspend fun getTeamTransfers(query: TransferQuery): Transfers = transfers
    override suspend fun getSquads(query: PlayerQuery): PlayerSquad = squads
    override suspend fun getSuggestedTeams(): SuggestedTeams = suggestedTeams
    override suspend fun getDetailAdUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getTrophies(query: TrophyQuery): Trophies = trophies
}

class FakePlayerRepository : PlayerRepository {
    var playerSeasons: PlayerSeasons = PlayerSeasons(emptyList())
    var playerProfile: PlayerProfile = PlayerProfile(emptyList())
    var playerStatistics: PlayerStatistics = PlayerStatistics(emptyList())
    var transfers: Transfers = Transfers(emptyList())
    var squad: PlayerSquad = PlayerSquad(emptyList())
    var allPlayers: AllPlayers = AllPlayers(emptyList(), results = 0)
    var fixtures: Fixtures = Fixtures()
    var suggestedPlayers: Result<SuggestedPlayers> = Result.Success(SuggestedPlayers(emptyList()))
    var trophies: Trophies = Trophies(emptyList())

    override suspend fun getPlayerSeason(player: String): PlayerSeasons = playerSeasons
    override suspend fun getPlayersProfile(query: PlayerQuery): PlayerProfile = playerProfile
    override suspend fun getPlayerStatistics(query: PlayerQuery): PlayerStatistics = playerStatistics
    override suspend fun getPlayerTransfers(query: TransferQuery): Transfers = transfers
    override suspend fun getPlayerSquad(query: PlayerQuery): PlayerSquad = squad
    override suspend fun getAllPlayers(query: PlayerQuery): AllPlayers = allPlayers
    override suspend fun getFixtures(query: FixtureQuery): Fixtures = fixtures
    override suspend fun getSuggestedPlayers(): Result<SuggestedPlayers> = suggestedPlayers
    override suspend fun getDetailAdUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getTrophies(query: TrophyQuery): Trophies = trophies
}

/** In-memory alert choices for tests. */
class FakeAlertPreferenceRepository : com.football.domain.repository.AlertPreferenceRepository {
    private val rows = kotlinx.coroutines.flow.MutableStateFlow<Map<Pair<com.football.model.alerts.AlertEntity, String>, com.football.model.alerts.AlertPreference>>(emptyMap())
    private val defaults = kotlinx.coroutines.flow.MutableStateFlow<Map<com.football.model.alerts.AlertEntity, String>>(emptyMap())

    override fun observe(entity: com.football.model.alerts.AlertEntity, entityId: String) =
        rows.map { it[entity to entityId] }

    override suspend fun getAll() = rows.value.values.toList()

    override suspend fun save(preference: com.football.model.alerts.AlertPreference) {
        rows.value = rows.value + ((preference.entity to preference.entityId) to preference)
    }

    override suspend fun delete(entity: com.football.model.alerts.AlertEntity, entityId: String) {
        rows.value = rows.value - (entity to entityId)
    }

    override fun observeDefaultPreset(entity: com.football.model.alerts.AlertEntity) =
        defaults.map { it[entity] ?: com.football.model.alerts.AlertPresets.builtInDefault(entity) }

    override suspend fun setDefaultPreset(entity: com.football.model.alerts.AlertEntity, presetId: String) {
        defaults.value = defaults.value + (entity to presetId)
    }
}

/** Counts topic sync requests instead of running them. */
class FakeTopicSync : com.football.domain.repository.TopicSync {
    var requests = 0
        private set

    override fun requestSync() {
        requests++
    }
}
