package com.football.score.app

import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.SettingsUseCase
import com.football.domain.fake.FakeDataStoreRepository
import com.football.domain.fake.FakeFavoriteRepository
import com.football.domain.fake.FakeMatchRepository
import com.football.domain.fake.FakePollRepository
import com.football.model.AdUnit
import com.football.model.AppConfiguration
import com.football.model.InAppUpdateConfig
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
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
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var dataStoreRepository: FakeDataStoreRepository
    private lateinit var matchRepository: FakeMatchRepository
    private lateinit var favoriteRepository: FakeFavoriteRepository
    private lateinit var pollRepository: FakePollRepository
    private lateinit var analyticsHelper: TestAnalyticsHelper
    private lateinit var settingsUseCase: SettingsUseCase
    private lateinit var matchUseCase: MatchUseCase
    private lateinit var viewModel: MainViewModel

    @Before
    fun setup() {
        dataStoreRepository = FakeDataStoreRepository()
        matchRepository = FakeMatchRepository()
        favoriteRepository = FakeFavoriteRepository()
        pollRepository = FakePollRepository()
        analyticsHelper = TestAnalyticsHelper()

        settingsUseCase = SettingsUseCase(dataStoreRepository)
        matchUseCase = MatchUseCase(
            matchRepository = matchRepository,
            favoriteRepository = favoriteRepository,
            dataStoreRepository = dataStoreRepository,
            pollRepository = pollRepository
        )

        viewModel = MainViewModel(
            settingsUseCase = settingsUseCase,
            matchUseCase = matchUseCase,
            analyticsHelper = analyticsHelper
        )
    }

    @Test
    fun `isDarkMode calculates dark mode correctly based on system theme and preference`() {
        // System preference follows isSystemInDarkTheme
        assertThat(viewModel.isDarkMode(bool = true, string = com.football.common.AppTheme.APP_THEME.name)).isTrue()
        assertThat(viewModel.isDarkMode(bool = false, string = com.football.common.AppTheme.APP_THEME.name)).isFalse()

        // Explicit dark/light overrides system
        assertThat(viewModel.isDarkMode(bool = false, string = com.football.common.AppTheme.DARK.name)).isTrue()
        assertThat(viewModel.isDarkMode(bool = true, string = com.football.common.AppTheme.LIGHT.name)).isFalse()
    }

    @Test
    fun `userConfig stateflow emits configuration from settingsUseCase`() = runTest {
        val success = viewModel.userConfig.filterIsInstance<MainViewModel.MainActivityUiState.Success>().first()
        assertThat(success.language).isEqualTo("en")
        assertThat(success.theme).isEqualTo("system")
        assertThat(success.onBoardingDone).isFalse()
    }

    @Test
    fun `showAppUpdateCompleted emits true to appUpdateComplete`() {
        assertThat(viewModel.appUpdateComplete.value).isFalse()

        viewModel.onIntent(MainUiIntent.ShowAppUpdateCompleted)

        assertThat(viewModel.appUpdateComplete.value).isTrue()
    }

    @Test
    fun `logReferral intent parses referral URL and records analytics event`() {
        val referrer = "utm_source=google-play&utm_medium=organic&utm_campaign=winter_promo"

        viewModel.onIntent(MainUiIntent.LogReferral(referrer))

        assertThat(analyticsHelper.loggedEvents).hasSize(1)
        val event = analyticsHelper.loggedEvents.first()
        assertThat(event.type).isEqualTo(AnalyticsEvent.Types.F11_REFERRAL)

        val params = event.extras.associate { it.key to it.value }
        assertThat(params[AnalyticsEvent.ParamKeys.UTM_SOURCE]).isEqualTo("google-play")
        assertThat(params[AnalyticsEvent.ParamKeys.UTM_MEDIUM]).isEqualTo("organic")
        assertThat(params[AnalyticsEvent.ParamKeys.UTM_CAMPAIGN]).isEqualTo("winter_promo")
    }

    @Test
    fun `logAppWidgetSelected records widget selection event`() {
        viewModel.onIntent(
            MainUiIntent.LogAppWidgetSelected(widgetType = "scores_widget", matchId = "1001")
        )

        assertThat(analyticsHelper.loggedEvents).hasSize(1)
        val event = analyticsHelper.loggedEvents.first()
        assertThat(event.type).isEqualTo(AnalyticsEvent.Types.COMMON_ACTION)

        val params = event.extras.associate { it.key to it.value }
        assertThat(params[AnalyticsEvent.Action.APP_WIDGET_SELECTED]).isEqualTo("scores_widget")
        assertThat(params[AnalyticsEvent.ParamKeys.PIN_MATCH]).isEqualTo("1001")
    }

    @Test
    fun `getInterstitialAdUnit delegates to matchUseCase`() = runTest {
        val flow = viewModel.getInterstitialAdUnit()
        val adUnit = flow.first()
        assertThat(adUnit).isNull()
    }
}
