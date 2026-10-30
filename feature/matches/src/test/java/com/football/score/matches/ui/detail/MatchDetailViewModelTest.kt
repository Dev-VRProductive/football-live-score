package com.football.score.matches.ui.detail

import androidx.lifecycle.SavedStateHandle
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.common.MatchItem
import com.football.common.result.Result
import com.football.domain.domain.AlertPreferenceUseCase
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.StandingUseCase
import com.football.domain.fake.FakeAlertPreferenceRepository
import com.football.domain.fake.FakeDataStoreRepository
import com.football.domain.fake.FakeFavoriteRepository
import com.football.domain.fake.FakeMatchRepository
import com.football.domain.fake.FakePollRepository
import com.football.domain.fake.FakeTopicSync
import com.football.domain.repository.StandingRepository
import com.football.model.FixtureDetail
import com.football.model.StandingQuery
import com.football.model.Standings
import com.football.score.matches.ui.search.MainDispatcherRule
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class TestAnalyticsHelper : AnalyticsHelper {
    val loggedEvents = mutableListOf<AnalyticsEvent>()
    override fun logEvent(event: AnalyticsEvent) {
        loggedEvents.add(event)
    }
}

private class FakeStandingRepository : StandingRepository {
    override suspend fun getStandings(query: StandingQuery): Standings = Standings(emptyList())
}

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MatchDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var matchRepository: FakeMatchRepository
    private lateinit var favoriteRepository: FakeFavoriteRepository
    private lateinit var dataStoreRepository: FakeDataStoreRepository
    private lateinit var pollRepository: FakePollRepository
    private lateinit var standingRepository: FakeStandingRepository
    private lateinit var analyticsHelper: TestAnalyticsHelper
    private lateinit var matchUseCase: MatchUseCase
    private lateinit var standingUseCase: StandingUseCase
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: MatchDetailViewModel

    @Before
    fun setup() {
        matchRepository = FakeMatchRepository()
        favoriteRepository = FakeFavoriteRepository()
        dataStoreRepository = FakeDataStoreRepository()
        pollRepository = FakePollRepository()
        standingRepository = FakeStandingRepository()
        analyticsHelper = TestAnalyticsHelper()

        matchUseCase = MatchUseCase(
            matchRepository = matchRepository,
            favoriteRepository = favoriteRepository,
            dataStoreRepository = dataStoreRepository,
            pollRepository = pollRepository
        )
        standingUseCase = StandingUseCase(standingRepository)

        savedStateHandle = SavedStateHandle(
            mapOf(
                "matchId" to "1001",
                "teamId1" to "1",
                "teamId2" to "2",
                "team1Name" to "Arsenal",
                "team2Name" to "Chelsea",
                "team1Logo" to "logo1",
                "team2Logo" to "logo2",
                "homeGoals" to 2,
                "awayGoals" to 1,
                "statusShort" to "FT",
                "statusElapsed" to 90,
                "kickoffDate" to "2026-10-24T12:00:00Z",
                "kickoffTimestamp" to 1792692000L,
                "kickoffTimezone" to "UTC",
                "leagueName" to "Premier League",
                "leagueLogo" to "leagueLogo",
                "leagueRound" to "Regular Season - 1"
            )
        )

        viewModel = MatchDetailViewModel(
            savedStateHandle = savedStateHandle,
            matchUseCase = matchUseCase,
            standingUseCase = standingUseCase,
            alertPreferenceUseCase = AlertPreferenceUseCase(FakeAlertPreferenceRepository(), FakeTopicSync()),
            analyticsHelper = analyticsHelper
        )
    }

    @Test
    fun `initialization seeds match details from navigation route args`() {
        val seeded = matchUseCase.seedMatchDetails(viewModel.matchDetail)
        assertThat(seeded).isInstanceOf(Result.Success::class.java)

        val detail = (seeded as Result.Success<FixtureDetail.Response>).data
        assertThat(detail.teams?.home?.name).isEqualTo("Arsenal")
        assertThat(detail.teams?.away?.name).isEqualTo("Chelsea")
        assertThat(detail.goals?.home).isEqualTo(2)
        assertThat(detail.goals?.away).isEqualTo(1)
        assertThat(detail.fixture?.status?.short).isEqualTo("FT")
    }

    @Test
    fun `RewardEarned intent unlocks match prediction`() {
        assertThat(viewModel.isPredictionUnlocked.value).isFalse()

        viewModel.onIntent(MatchDetailUiIntent.RewardEarned)

        assertThat(viewModel.isPredictionUnlocked.value).isTrue()
    }

    @Test
    fun `RefreshDetails loads fresh fixture detail and updates available tabs`() = runTest {
        matchRepository.fixtureDetail = FixtureDetail(
            response = listOf(
                FixtureDetail.Response(
                    fixture = FixtureDetail.Response.Fixture(
                        id = 1001,
                        status = FixtureDetail.Response.Fixture.Status(short = "FT")
                    ),
                    teams = FixtureDetail.Response.Teams(
                        home = FixtureDetail.Response.Teams.Away(id = 1, name = "Arsenal"),
                        away = FixtureDetail.Response.Teams.Away(id = 2, name = "Chelsea")
                    ),
                    events = listOf(
                        FixtureDetail.Response.Event(
                            type = "Goal",
                            detail = "Normal Goal",
                            player = FixtureDetail.Response.Event.Player(name = "Saka")
                        )
                    ),
                    lineups = emptyList(),
                    statistics = emptyList()
                )
            )
        )

        viewModel.onIntent(MatchDetailUiIntent.RefreshDetails)

        val success = viewModel.matchDetails
            .filterIsInstance<Result.Success<FixtureDetail.Response>>()
            .first { it.data.events?.isNotEmpty() == true }
        assertThat(success.data.events).hasSize(1)
        assertThat(viewModel.tabs.value).contains(MatchItem.EVENTS)
    }

    @Test
    fun `analytics logging intents record corresponding events`() {
        viewModel.onIntent(MatchDetailUiIntent.LogShareMatch)
        viewModel.onIntent(MatchDetailUiIntent.LogPollView)
        viewModel.onIntent(MatchDetailUiIntent.LogPollVote("home"))
        viewModel.onIntent(MatchDetailUiIntent.LogPollSkip)
        viewModel.onIntent(MatchDetailUiIntent.LogPollUnlockClicked)
        viewModel.onIntent(MatchDetailUiIntent.LogPollShare("home"))

        assertThat(analyticsHelper.loggedEvents).hasSize(6)
        val eventTypes = analyticsHelper.loggedEvents.map { it.type }
        assertThat(eventTypes).contains(AnalyticsEvent.Types.COMMON_ACTION)
        assertThat(eventTypes).contains(AnalyticsEvent.Types.POLL_ACTION)
    }

    @Test
    fun `domain calculation functions delegate correctly`() {
        val detailWithRatings = FixtureDetail.Response(
            players = listOf(
                FixtureDetail.Response.MatchPlayer(
                    players = listOf(
                        FixtureDetail.Response.MatchPlayer.PlayerItem(
                            player = com.football.model.Player(id = 7, name = "Saka"),
                            statistics = listOf(
                                FixtureDetail.Response.MatchPlayer.PlayerItem.Statistic(
                                    games = FixtureDetail.Response.MatchPlayer.PlayerItem.Statistic.Games(
                                        rating = "8.9",
                                        minutes = 90
                                    )
                                )
                            )
                        ),
                        FixtureDetail.Response.MatchPlayer.PlayerItem(
                            player = com.football.model.Player(id = 8, name = "Odegaard"),
                            statistics = listOf(
                                FixtureDetail.Response.MatchPlayer.PlayerItem.Statistic(
                                    games = FixtureDetail.Response.MatchPlayer.PlayerItem.Statistic.Games(
                                        rating = "7.5",
                                        minutes = 90
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )

        val motmId = viewModel.getMotmPlayerId(detailWithRatings)
        assertThat(motmId).isEqualTo(7)
    }

    @Test
    fun `live match socket updates score and status in real time`() = runTest {
        val liveFlow = MutableSharedFlow<com.football.model.LiveMatchUpdate>()
        matchRepository.liveMatchFlow = liveFlow

        val liveSavedState = SavedStateHandle(
            mapOf(
                "matchId" to "1054321",
                "teamId1" to "1",
                "teamId2" to "2",
                "team1Name" to "Arsenal",
                "team2Name" to "Chelsea",
                "team1Logo" to "logo1",
                "team2Logo" to "logo2",
                "homeGoals" to 0,
                "awayGoals" to 0,
                "statusShort" to "1H",
                "statusElapsed" to 10,
                "kickoffDate" to "2026-10-24T12:00:00Z",
                "kickoffTimestamp" to 1792692000L,
                "kickoffTimezone" to "UTC",
                "leagueName" to "Premier League",
                "leagueLogo" to "leagueLogo",
                "leagueRound" to "Regular Season - 1"
            )
        )

        val liveViewModel = MatchDetailViewModel(
            savedStateHandle = liveSavedState,
            matchUseCase = matchUseCase,
            standingUseCase = standingUseCase,
            alertPreferenceUseCase = AlertPreferenceUseCase(FakeAlertPreferenceRepository(), FakeTopicSync()),
            analyticsHelper = analyticsHelper
        )

        // Initial seeded state has 0-0
        val initialData = (liveViewModel.matchDetails.value as Result.Success).data
        assertThat(initialData.goals?.home).isEqualTo(0)
        assertThat(initialData.goals?.away).isEqualTo(0)

        // Socket pushes a goal for home team at 25'
        liveFlow.emit(
            com.football.model.LiveMatchUpdate(
                id = 1054321L,
                status = com.football.model.LiveMatchUpdate.Status(
                    short = "1H",
                    long = "First Half",
                    elapsed = 25
                ),
                goals = com.football.model.LiveMatchUpdate.Goals(
                    home = 1,
                    away = 0
                )
            )
        )

        val updatedData = (liveViewModel.matchDetails.value as Result.Success).data
        assertThat(updatedData.goals?.home).isEqualTo(1)
        assertThat(updatedData.goals?.away).isEqualTo(0)
        assertThat(updatedData.fixture?.status?.elapsed).isEqualTo(25)
        assertThat(updatedData.fixture?.status?.short).isEqualTo("1H")
    }
}
