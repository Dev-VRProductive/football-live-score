package com.football.score.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.Action.Companion.APP_WIDGET_SELECTED
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.PIN_MATCH
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.UTM_CAMPAIGN
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.UTM_MEDIUM
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.UTM_SOURCE
import com.football.analytics.AnalyticsHelper
import com.football.common.AppTheme
import com.football.common.extensions.recordException
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.SettingsUseCase
import com.football.model.AdUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface MainUiIntent {
    data class LogReferral(val referrerUrl: String) : MainUiIntent
    data class LogAppWidgetSelected(val widgetType: String, val matchId: String) : MainUiIntent
    data object ShowAppUpdateCompleted : MainUiIntent
    data object InAppReviewShown : MainUiIntent
    data object SaveInstallTime : MainUiIntent
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsUseCase: SettingsUseCase,
    private val matchUseCase: MatchUseCase,
    private val analyticsHelper: AnalyticsHelper,
    private val analyticsManager: com.football.analytics.AnalyticsManager = com.football.analytics.AnalyticsManager(analyticsHelper),
) : ViewModel() {

    private val errorHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "MainViewModel coroutine failed")
        throwable.recordException()
    }

    fun isDarkMode(bool: Boolean, string: String): Boolean {
        return settingsUseCase.isDarkMode(bool, string)
    }

    val userConfig: StateFlow<MainActivityUiState> = settingsUseCase.getAppConfiguration().map {
        MainActivityUiState.Success(it.language, it.appTheme, it.isOnboardingDone)
    }.stateIn(
        scope = viewModelScope,
        initialValue = MainActivityUiState.Loading,
        started = SharingStarted.WhileSubscribed(2_000),
    )

    val inAppUpdateConfig = settingsUseCase.getInAppUpdateConfiguration().map {
        it
    }.stateIn(
        scope = viewModelScope,
        initialValue = null,
        started = SharingStarted.WhileSubscribed(4_000),
    )

    private val _hasUsedFor7Days = MutableStateFlow(false)
    val hasUsedFor7Days: StateFlow<Boolean> = _hasUsedFor7Days

    suspend fun isInAppReviewShown() = settingsUseCase.isInAppReviewShown()

    suspend fun getInterstitialAdUnit(): Flow<AdUnit?> {
        return matchUseCase.getInterstitialAdUnit()
    }

    fun inAppReviewShown() {
        viewModelScope.launch(Dispatchers.IO + errorHandler) {
            settingsUseCase.inAppReviewShown()
        }
    }

    private val _appUpdateComplete = MutableStateFlow(false)
    val appUpdateComplete: StateFlow<Boolean> = _appUpdateComplete

    init {
        viewModelScope.launch(errorHandler) {
            isInAppReviewShown().collectLatest { shown ->
                if (!shown) {
                    settingsUseCase.hasUserUsedFor7Days().collect { isEligible ->
                        _hasUsedFor7Days.value = isEligible
                    }
                }
            }
        }
    }

    fun saveInstallTime() {
        viewModelScope.launch(Dispatchers.IO + errorHandler) {
            settingsUseCase.isAppInstalledSaved().collectLatest { saved ->
                if (!saved) {
                    settingsUseCase.saveInstallTime()
                }
            }
        }
    }

    fun showAppUpdateCompleted() {
        viewModelScope.launch(errorHandler) {
            _appUpdateComplete.emit(true)
        }
    }

    fun logEventForReferral(referrerUrl: String) {
        try {
            val params = settingsUseCase.parseReferralParams(referrerUrl)
            analyticsHelper.logEvent(
                AnalyticsEvent(
                    AnalyticsEvent.Types.F11_REFERRAL,
                    listOf(
                        AnalyticsEvent.Param(key = UTM_SOURCE, params.source),
                        AnalyticsEvent.Param(key = UTM_CAMPAIGN, params.campaign),
                        AnalyticsEvent.Param(key = UTM_MEDIUM, params.medium),
                    )
                )
            )
        } catch (e: Exception) {
            e.recordException()
        }
    }

    fun logEventForAppWidgetSelected(widgetType: String, matchId: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.COMMON_ACTION,
                listOf(
                    AnalyticsEvent.Param(key = APP_WIDGET_SELECTED, widgetType),
                    AnalyticsEvent.Param(key = PIN_MATCH, matchId),
                )
            )
        )
    }

    fun trackPushNotificationTapped(notificationType: String, fixtureId: String, alertType: String) {
        analyticsManager.trackPushNotificationTapped(
            notificationType = notificationType,
            fixtureId = fixtureId,
            alertType = alertType
        )
    }

    fun trackOfflineModeTriggered(currentScreen: String) {
        analyticsManager.trackOfflineModeTriggered(currentScreen)
    }

    fun onIntent(intent: MainUiIntent) {
        when (intent) {
            is MainUiIntent.LogReferral -> logEventForReferral(intent.referrerUrl)
            is MainUiIntent.LogAppWidgetSelected -> logEventForAppWidgetSelected(intent.widgetType, intent.matchId)
            is MainUiIntent.ShowAppUpdateCompleted -> showAppUpdateCompleted()
            is MainUiIntent.InAppReviewShown -> inAppReviewShown()
            is MainUiIntent.SaveInstallTime -> saveInstallTime()
        }
    }

    sealed interface MainActivityUiState {
        data object Loading : MainActivityUiState

        data class Success(val language: String, val theme: String, val onBoardingDone: Boolean?) :
            MainActivityUiState {
            override val shouldDisableDynamicTheming = true

            override val shouldUseAndroidTheme: Boolean = true

            override val appLanguage: String
                get() = language

            override val appTheme: String
                get() = theme

            override val isOnboardingDone: Boolean?
                get() = onBoardingDone

            override fun appTheme(appTheme: String): String {
                return when (appTheme) {
                    AppTheme.DARK.name -> AppTheme.DARK.name
                    AppTheme.LIGHT.name -> AppTheme.LIGHT.name
                    else -> AppTheme.APP_THEME.name
                }
            }
        }

        /**
         * Returns `true` if the state wasn't loaded yet and it should keep showing the splash screen.
         */
        fun shouldKeepSplashScreen() = this is Loading

        /**
         * Returns `true` if the dynamic color is disabled.
         */
        val shouldDisableDynamicTheming: Boolean get() = true

        /**
         * Returns `true` if the Android theme should be used.
         */
        val shouldUseAndroidTheme: Boolean get() = false

        val appLanguage: String get() = ""
        val appTheme: String get() = ""
        val isOnboardingDone: Boolean? get() = null

        /**
         * Returns `true` if dark theme should be used.
         */
        fun getAppLanguage(appLanguage: String) = appLanguage

        fun appTheme(appTheme: String) = appTheme
    }
}