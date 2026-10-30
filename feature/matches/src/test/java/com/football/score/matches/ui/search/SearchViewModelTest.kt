package com.football.score.matches.ui.search

import androidx.lifecycle.SavedStateHandle
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.common.result.Result
import com.football.domain.domain.CoreUseCase
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.SearchUseCase
import com.football.domain.fake.FakeDataStoreRepository
import com.football.domain.fake.FakeLeagueRepository
import com.football.domain.fake.FakeMatchRepository
import com.football.domain.fake.FakePlayerRepository
import com.football.domain.fake.FakeTeamRepository
import com.football.domain.repository.DeviceLocaleProvider
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.Player
import com.football.model.PlayerProfile
import com.football.model.SuggestedPlayers
import com.football.model.Team
import com.football.model.Teams
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

private class TestAnalyticsHelper : AnalyticsHelper {
    val loggedEvents = mutableListOf<AnalyticsEvent>()
    override fun logEvent(event: AnalyticsEvent) {
        loggedEvents.add(event)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeMatchRepo: FakeMatchRepository
    private lateinit var fakeTeamRepo: FakeTeamRepository
    private lateinit var fakePlayerRepo: FakePlayerRepository
    private lateinit var fakeLeagueRepo: FakeLeagueRepository
    private lateinit var fakeDataStoreRepo: FakeDataStoreRepository
    private lateinit var analyticsHelper: TestAnalyticsHelper
    private lateinit var searchUseCase: SearchUseCase
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setup() {
        fakeMatchRepo = FakeMatchRepository()
        fakeTeamRepo = FakeTeamRepository()
        fakePlayerRepo = FakePlayerRepository()
        fakeLeagueRepo = FakeLeagueRepository()
        fakeDataStoreRepo = FakeDataStoreRepository()
        analyticsHelper = TestAnalyticsHelper()

        val coreUseCase = CoreUseCase(object : DeviceLocaleProvider {
            override fun getLocaleCountry(): String = "EN"
            override fun getCountryCode(): String = "US"
        })
        val leagueUseCase = LeagueUseCase(fakeLeagueRepo, fakeDataStoreRepo, coreUseCase)

        searchUseCase = SearchUseCase(
            leagueUseCase = leagueUseCase,
            teamRepository = fakeTeamRepo,
            playerRepository = fakePlayerRepo,
            matchRepository = fakeMatchRepo
        )

        savedStateHandle = SavedStateHandle(mapOf("date" to "2026-10-24"))
        viewModel = SearchViewModel(
            savedStateHandle = savedStateHandle,
            searchUseCase = searchUseCase,
            analyticsHelper = analyticsHelper
        )
    }

    @Test
    fun `initialization loads date from savedStateHandle`() {
        assertThat(viewModel.selectedDate.value).isEqualTo("2026-10-24")
    }

    @Test
    fun `dispatch UpdateDate updates selectedDate and savedStateHandle`() {
        viewModel.dispatch(SearchUiIntent.UpdateDate("2026-10-25"))
        assertThat(viewModel.selectedDate.value).isEqualTo("2026-10-25")
        assertThat(savedStateHandle.get<String>("date")).isEqualTo("2026-10-25")
    }

    @Test
    fun `dispatch SearchTeam with query greater than 3 queries repository and emits teams`() = runTest {
        fakeTeamRepo.teams = Teams(
            response = listOf(
                Teams.Response(team = Team(id = 529, name = "Barcelona"))
            )
        )

        viewModel.dispatch(SearchUiIntent.SearchTeam("Barcelona"))

        val result = viewModel.items.filterIsInstance<Result.Success<*>>().first()
        val teams = result.data as List<*>
        assertThat(teams).hasSize(1)
        assertThat((teams[0] as Teams.Response).team?.name).isEqualTo("Barcelona")
    }

    @Test
    fun `dispatch SearchPlayer with query greater than 3 queries repository and emits players`() = runTest {
        fakePlayerRepo.playerProfile = PlayerProfile(
            response = listOf(
                PlayerProfile.Response(
                    player = PlayerProfile.Response.Player(id = 154, name = "Lionel Messi")
                )
            )
        )

        viewModel.dispatch(SearchUiIntent.SearchPlayer("Messi"))

        val result = viewModel.items.filterIsInstance<Result.Success<*>>().first()
        val players = result.data as List<*>
        assertThat(players).hasSize(1)
        assertThat((players[0] as PlayerProfile.Response).player?.name).isEqualTo("Lionel Messi")
    }

    @Test
    fun `dispatch SearchInMatches filters fixtures correctly`() = runTest {
        val fixture = Fixtures.Response(
            fixture = Fixtures.Response.Fixture(
                id = 1,
                date = "2026-10-24T12:00:00Z",
                periods = null,
                status = null,
                timestamp = null,
                timezone = null,
                venue = null
            ),
            goals = null,
            league = League(name = "Premier League"),
            score = null,
            teams = Fixtures.Response.Teams(
                home = Fixtures.Response.Teams.Away(id = 1, name = "Arsenal", logo = null, winner = null),
                away = Fixtures.Response.Teams.Away(id = 2, name = "Chelsea", logo = null, winner = null)
            )
        )
        fakeMatchRepo.fixtures = Fixtures(response = listOf(fixture))

        // First load matches for date
        viewModel.dispatch(SearchUiIntent.LoadMatchesForDate("2026-10-24"))

        // Wait until matches are loaded into items and matchItems
        val loadedResult = viewModel.items
            .filterIsInstance<Result.Success<*>>()
            .first { (it.data as List<*>).isNotEmpty() }
        assertThat(loadedResult.data as List<*>).hasSize(1)

        // Then search in matches
        viewModel.dispatch(SearchUiIntent.SearchInMatches("Arsenal"))

        val filtered = viewModel.items.filterIsInstance<Result.Success<*>>().first()
        val matches = filtered.data as List<*>
        assertThat(matches).hasSize(1)
    }

    @Test
    fun `getType maps string types to chip titles correctly`() {
        val chips = listOf("Teams Chip", "Leagues Chip", "Players Chip", "Matches Chip")
        assertThat(viewModel.getType("Teams", chips)).isEqualTo("Teams Chip")
        assertThat(viewModel.getType("Leagues", chips)).isEqualTo("Leagues Chip")
        assertThat(viewModel.getType("Players", chips)).isEqualTo("Players Chip")
        assertThat(viewModel.getType("Matches", chips)).isEqualTo("Matches Chip")
    }
}
