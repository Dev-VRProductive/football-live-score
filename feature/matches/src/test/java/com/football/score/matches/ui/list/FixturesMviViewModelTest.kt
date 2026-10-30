package com.football.score.matches.ui.list

import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.domain.domain.GetPaginatedFixturesUseCase
import com.football.domain.repository.MatchRepository
import com.football.model.AdUnit
import com.football.model.FixtureDetail
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.FixtureQuery
import com.football.model.Fixtures
import com.football.model.H2HQuery
import com.football.model.Odds
import com.football.model.OddsQuery
import com.football.model.remoteConfig.AdUnitsItem
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FixturesMviViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val analyticsHelper = object : AnalyticsHelper {
        val loggedEvents = mutableListOf<AnalyticsEvent>()
        override fun logEvent(event: AnalyticsEvent) {
            loggedEvents.add(event)
        }
    }

    private val matchRepository = object : MatchRepository {
        override suspend fun getFixtures(query: FixtureQuery, forceRefresh: Boolean): Fixtures = Fixtures()
        override suspend fun getFixtureDetail(query: FixtureQuery): FixtureDetail = FixtureDetail()
        override suspend fun getWidgetDetail(query: FixtureQuery): FixtureDetail = FixtureDetail()
        override suspend fun getPredictions(id: String): FixturePredictions = FixturePredictions()
        override suspend fun getHeadToHead(query: H2HQuery): FixtureH2H = FixtureH2H()
        override suspend fun getH2hUnit(): Flow<AdUnit?> = flowOf(null)
        override suspend fun getListingAdUnit(): Flow<AdUnit?> = flowOf(null)
        override suspend fun getDetailAdUnit(): Flow<AdUnit?> = flowOf(null)
        override suspend fun getRewardedAdUnit(): Flow<AdUnit?> = flowOf(null)
        override suspend fun getHomeAdUnit(): Flow<AdUnit?> = flowOf(null)
        override suspend fun getInterstitialAdUnit(): Flow<AdUnit?> = flowOf(null)
        override suspend fun getOdds(query: OddsQuery): Odds = Odds()
        override suspend fun getOddsLive(query: OddsQuery): Odds = Odds()
        override suspend fun getInjuries(query: FixtureQuery): com.football.model.Injuries = com.football.model.Injuries()
        override fun observeLiveMatch(fixtureId: Long): Flow<com.football.model.LiveMatchUpdate> = flowOf()
        override suspend fun syncAdUnits() {}
        override suspend fun saveFallbackAdUnits(adUnits: List<AdUnitsItem>) {}
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_loadsFixturesSuccessfully() = runTest(testDispatcher) {
        val useCase = GetPaginatedFixturesUseCase(matchRepository)
        val viewModel = FixturesMviViewModel(useCase, analyticsHelper)

        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state).isInstanceOf(FixturesUiState.Success::class.java)
        val success = state as FixturesUiState.Success
        assertThat(success.selectedLeagueId).isNull()
        assertThat(success.userMessage).isNull()
    }

    @Test
    fun selectLeagueIntent_updatesSelectedLeagueAndLogsAnalytics() = runTest(testDispatcher) {
        val useCase = GetPaginatedFixturesUseCase(matchRepository)
        val viewModel = FixturesMviViewModel(useCase, analyticsHelper)

        testScheduler.advanceUntilIdle()

        viewModel.onIntent(FixturesUiIntent.SelectLeague("39"))
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value as FixturesUiState.Success
        assertThat(state.selectedLeagueId).isEqualTo("39")
        assertThat(analyticsHelper.loggedEvents).hasSize(1)
        assertThat(analyticsHelper.loggedEvents[0].type).isEqualTo(AnalyticsEvent.Types.COMMON_ACTION)
    }

    @Test
    fun messageShownIntent_clearsUserMessage() = runTest(testDispatcher) {
        val useCase = GetPaginatedFixturesUseCase(matchRepository)
        val viewModel = FixturesMviViewModel(useCase, analyticsHelper)

        testScheduler.advanceUntilIdle()

        viewModel.onIntent(FixturesUiIntent.MessageShown)
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value as FixturesUiState.Success
        assertThat(state.userMessage).isNull()
    }
}
