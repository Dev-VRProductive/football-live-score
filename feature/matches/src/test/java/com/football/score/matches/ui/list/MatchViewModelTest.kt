package com.football.score.matches.ui.list

import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.domain.domain.MatchUseCase
import com.football.domain.repository.DataStoreRepository
import com.football.domain.repository.FavoriteRepository
import com.football.domain.repository.MatchRepository
import com.football.domain.repository.PollRepository
import com.football.model.AdUnit
import com.football.model.FixtureQuery
import com.football.model.Fixtures
import com.football.model.H2HQuery
import com.football.model.League
import com.football.model.LeagueHeader
import com.football.model.LeagueResponse
import com.football.model.ListItem
import com.football.model.OddsQuery
import com.football.model.remoteConfig.AdUnitsItem
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Before
import org.junit.Test

private class NoOpAnalyticsHelper : AnalyticsHelper {
    override fun logEvent(event: AnalyticsEvent) {}
}

/**
 * mapToFlattenedList is a pure transformation that never touches MatchUseCase's own
 * dependencies, so these only exist to satisfy MatchViewModel's constructor — every method
 * below is unreachable from this test and fails loudly if that assumption ever changes.
 */
private fun unusedMatchUseCase(
    teamsFlow: Flow<List<com.football.model.Team>> = flowOf(emptyList()),
    leaguesFlow: Flow<List<League>> = flowOf(emptyList())
): Pair<MatchUseCase, com.football.domain.domain.FavoriteUseCase> {
    fun fail(): Nothing = throw AssertionError("Not expected to be called by mapToFlattenedList")

    val matchRepository = object : MatchRepository {
        override suspend fun getFixtures(query: FixtureQuery, forceRefresh: Boolean) = fail()
        override suspend fun getFixtureDetail(query: FixtureQuery) = fail()
        override suspend fun getWidgetDetail(query: FixtureQuery) = fail()
        override suspend fun getPredictions(id: String) = fail()
        override suspend fun getHeadToHead(query: H2HQuery) = fail()
        override suspend fun getH2hUnit(): Flow<AdUnit?> = flowOf(null)
        override suspend fun getListingAdUnit(): Flow<AdUnit?> = flowOf(null)
        override suspend fun getDetailAdUnit(): Flow<AdUnit?> = flowOf(null)
        override suspend fun getRewardedAdUnit(): Flow<AdUnit?> = flowOf(null)
        override suspend fun getHomeAdUnit(): Flow<AdUnit?> = flowOf(null)
        override suspend fun getInterstitialAdUnit(): Flow<AdUnit?> = flowOf(null)
        override suspend fun getOdds(query: OddsQuery) = fail()
        override suspend fun getOddsLive(query: OddsQuery) = fail()
        override suspend fun getInjuries(query: FixtureQuery) = fail()
        override fun observeLiveMatch(fixtureId: Long) = fail()
        override suspend fun syncAdUnits() = fail()
        override suspend fun saveFallbackAdUnits(adUnits: List<AdUnitsItem>) = fail()
    }
    val favoriteRepository = object : FavoriteRepository {
        override suspend fun addLeagueToFavorite(league: League, isSynced: Boolean) = fail()
        override suspend fun removeLeagueToFavorite(league: League) = fail()
        override suspend fun isLeagueFavorite(leagueId: String) = fail()
        override suspend fun addPlayerToFavorite(
            player: com.football.model.Player,
            isSynced: Boolean
        ) = fail()

        override suspend fun removePlayerToFavorite(player: com.football.model.Player) = fail()
        override suspend fun isPlayerFavorite(playerId: String) = fail()
        override suspend fun addTeamToFavorite(teams: com.football.model.Team, isSynced: Boolean) =
            fail()

        override suspend fun removeTeamToFavorite(teams: com.football.model.Team) = fail()
        override suspend fun isTeamFavorite(teamId: String) = fail()
        override suspend fun getAllLeagues() = leaguesFlow
        override suspend fun getAllPlayers() = flowOf(emptyList<com.football.model.Player>())
        override suspend fun getAllTeams() = teamsFlow
        override suspend fun getFavoritesBootstrap(country: String?) = fail()
    }
    val dataStoreRepository = object : DataStoreRepository {
        override suspend fun getString(key: String) = fail()
        override suspend fun setValue(key: String, value: Any) = fail()
        override suspend fun onBoardingCompleted() = fail()
        override fun isBoardingCompleted() = fail()
        override fun isDataSync() = fail()
        override suspend fun onSyncCompleted() = fail()
        override suspend fun saveLanguage(ln: String) = fail()
        override fun getAppLanguage() = fail()
        override fun getTheme() = fail()
        override fun getAppConfiguration() = fail()
        override fun getInAppUpdateConfiguration() = fail()
        override suspend fun saveTheme(ln: String) = fail()
        override suspend fun isDataSyncWithFireStore() = fail()
        override suspend fun saveInstallTime() = fail()
        override suspend fun isAppInstalledSaved() = fail()
        override fun getAppInstallTimeStamp() = fail()
        override fun hasUserUsedFor7Days() = fail()
        override suspend fun isInAppReviewShown() = fail()
        override suspend fun isNotificationEventTriggered() = fail()
        override suspend fun notificationEventTriggered() = fail()
        override suspend fun inAppReviewShown() = fail()
    }
    val pollRepository = object : PollRepository {
        override suspend fun saveVote(fixtureId: Int, vote: String) = fail()
        override fun getVote(fixtureId: Int) = fail()
        override suspend fun getGlobalStats(fixtureId: Int) = fail()
    }

    val matchUseCase = MatchUseCase(matchRepository, favoriteRepository, dataStoreRepository, pollRepository)
    val favoriteUseCase = com.football.domain.domain.FavoriteUseCase(
        favoriteRepository = favoriteRepository,
        dataStoreRepository = dataStoreRepository,
        fireStoreRepository = object : com.football.domain.repository.FireStoreRepository {
            override suspend fun addFCMToken(fcmToken: String) = fail()
            override suspend fun addFavTeam(team: com.football.model.Team, onSuccess: (Boolean) -> Unit) = fail()
            override suspend fun addFavPlayer(player: com.football.model.Player, onSuccess: (Boolean) -> Unit) = fail()
            override suspend fun addFavLeague(league: League, onSuccess: (Boolean) -> Unit) = fail()
            override suspend fun removeFavorite(leagueId: String, type: String, onSuccess: (Boolean) -> Unit) = fail()
        },
        topicRepository = object : com.football.domain.repository.TopicRepository {
            override fun subscribeToPlayer(playerId: String) = fail()
            override fun unsubscribeFromPlayer(playerId: String) = fail()
            override fun subscribeToTeam(teamId: String) = fail()
            override fun unsubscribeFromTeam(teamId: String) = fail()
            override fun subscribeToLeague(leagueId: String) = fail()
            override fun unsubscribeFromLeague(leagueId: String) = fail()
            override fun subscribeGeneralTopic() = fail()
        },
        ioDispatcher = UnconfinedTestDispatcher()
    )
    return Pair(matchUseCase, favoriteUseCase)
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MatchViewModelTest {

    private lateinit var viewModel: MatchViewModel

    @Before
    fun setup() {
        val (matchUseCase, favoriteUseCase) = unusedMatchUseCase()
        viewModel = MatchViewModel(
            matchUseCase = matchUseCase,
            favoriteUseCase = favoriteUseCase,
            analyticsHelper = NoOpAnalyticsHelper(),
            ioDispatcher = UnconfinedTestDispatcher(),
            defaultDispatcher = UnconfinedTestDispatcher(),
        )
    }

    private fun team(name: String) =
        Fixtures.Response.Teams.Away(id = 0, logo = "", name = name, winner = null)

    private fun fixtureResponse(homeTeam: String, awayTeam: String) = Fixtures.Response(
        fixture = null,
        goals = null,
        league = null,
        score = null,
        teams = Fixtures.Response.Teams(home = team(homeTeam), away = team(awayTeam))
    )

    @Test
    fun `mapToFlattenedList expands a league group into a header followed by its matches`() {
        val league = League(id = 39, name = "Premier League")
        val fixtures = listOf(
            fixtureResponse("Arsenal", "Chelsea"),
            fixtureResponse("Liverpool", "Everton")
        )
        val input: List<ListItem> =
            listOf(LeagueResponse(leagueFixtures = fixtures, league = league))

        val result = viewModel.mapToFlattenedList(input)

        assertThat(result).hasSize(3)
        val header = result[0] as LeagueHeader
        assertThat(header.league?.name).isEqualTo("Premier League")
        assertThat(header.matchCount).isEqualTo(2)
        assertThat((result[1] as com.football.model.MatchUiModel).homeTeamName).isEqualTo("Arsenal")
        assertThat((result[2] as com.football.model.MatchUiModel).homeTeamName).isEqualTo("Liverpool")
    }

    @Test
    fun `mapToFlattenedList produces a header with zero matches for an empty league group`() {
        val input: List<ListItem> =
            listOf(LeagueResponse(leagueFixtures = emptyList(), league = League(id = 1)))

        val result = viewModel.mapToFlattenedList(input)

        assertThat(result).hasSize(1)
        assertThat((result[0] as LeagueHeader).matchCount).isEqualTo(0)
    }

    @Test
    fun `mapToFlattenedList converts a bare fixture response to a match UI model`() {
        val input: List<ListItem> = listOf(fixtureResponse("Real Madrid", "Barcelona"))

        val result = viewModel.mapToFlattenedList(input)

        assertThat(result).hasSize(1)
        assertThat((result[0] as com.football.model.MatchUiModel).homeTeamName).isEqualTo("Real Madrid")
    }

    @Test
    fun `mapToFlattenedList passes through items it doesn't recognize unchanged`() {
        val header = LeagueHeader(league = null, matchCount = 0)
        val input: List<ListItem> = listOf(header)

        val result = viewModel.mapToFlattenedList(input)

        assertThat(result).containsExactly(header)
    }

    @Test
    fun `mapToFlattenedList preserves order across mixed items`() {
        val standaloneMatch = fixtureResponse("Milan", "Inter")
        val leagueGroup = LeagueResponse(
            leagueFixtures = listOf(fixtureResponse("Roma", "Lazio")),
            league = League(id = 2, name = "Serie A")
        )
        val input: List<ListItem> = listOf(standaloneMatch, leagueGroup)

        val result = viewModel.mapToFlattenedList(input)

        assertThat(result).hasSize(3)
        assertThat((result[0] as com.football.model.MatchUiModel).homeTeamName).isEqualTo("Milan")
        assertThat((result[1] as LeagueHeader).league?.name).isEqualTo("Serie A")
        assertThat((result[2] as com.football.model.MatchUiModel).homeTeamName).isEqualTo("Roma")
    }

    @Test
    fun `favorites updates populate followed IDs and trigger favoritesVersion`() = kotlinx.coroutines.test.runTest {
        val teamsFlow = kotlinx.coroutines.flow.MutableStateFlow(listOf(com.football.model.Team(id = 541, name = "Real Madrid")))
        val leaguesFlow = kotlinx.coroutines.flow.MutableStateFlow(listOf(League(id = 39, name = "Premier League")))

        val (matchUseCase, favoriteUseCase) = unusedMatchUseCase(teamsFlow, leaguesFlow)
        val vm = MatchViewModel(
            matchUseCase = matchUseCase,
            favoriteUseCase = favoriteUseCase,
            analyticsHelper = NoOpAnalyticsHelper(),
            ioDispatcher = kotlinx.coroutines.test.UnconfinedTestDispatcher(),
            defaultDispatcher = kotlinx.coroutines.test.UnconfinedTestDispatcher(),
        )

        assertThat(vm.followedTeamIds.first()).containsExactly(541)
        assertThat(vm.followedLeagueIds.first()).containsExactly(39)
        assertThat(vm.favoritesVersion.first()).isGreaterThan(0L)
    }
}
