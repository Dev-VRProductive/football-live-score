package com.football.score.app

import android.net.Uri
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
import com.football.common.extensions.toStringOrEmpty
import com.football.data.repository.datastore.DataStoreRepository
import com.football.datastore.keys.PreferencesKeys
import com.football.score.database.FootKickDatabase
import com.football.score.database.model.AdUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.core.net.toUri

@HiltViewModel
class MainViewModel @Inject constructor(
    private val dataStoreRepository: DataStoreRepository,
    private val analyticsHelper: AnalyticsHelper,
    private val footKickDatabase: FootKickDatabase
) :
    ViewModel() {
    fun isDarkMode(bool: Boolean, string: String): Boolean {
        return when (string) {
            AppTheme.DARK.name -> true
            AppTheme.LIGHT.name -> false
            else -> bool
        }
    }

    val userConfig = dataStoreRepository.getAppConfiguration().map {
        MainActivityUiState.Success(it.language, it.appTheme, it.isOnboardingDone)
    }.stateIn(
        scope = viewModelScope,
        initialValue = MainActivityUiState.Loading,
        started = SharingStarted.WhileSubscribed(2_000),
    )


    val inAppUpdateConfig = dataStoreRepository.getInAppUpdateConfiguration().map {
        it
    }.stateIn(
        scope = viewModelScope,
        initialValue = null,
        started = SharingStarted.WhileSubscribed(4_000),
    )

    private val _hasUsedFor7Days = MutableStateFlow(false)
    val hasUsedFor7Days: StateFlow<Boolean> = _hasUsedFor7Days

    suspend fun isInAppReviewShown() = dataStoreRepository.isInAppReviewShown()
    suspend fun getInterstitialAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.INTERSTITIAL_AD_UNIT)
    }

    fun inAppReviewShown() {
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreRepository.inAppReviewShown()
        }
    }

    private val _appUpdateComplete = MutableStateFlow(false)
    val appUpdateComplete: StateFlow<Boolean> = _appUpdateComplete

    init {
        viewModelScope.launch {
            isInAppReviewShown().collectLatest {
                if (!it) {
                    dataStoreRepository.hasUserUsedFor7Days()
                        .collect { isEligible ->
                            _hasUsedFor7Days.value = isEligible
                        }
                }
            }
        }
    }

    fun saveInstallTime() {
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreRepository.isAppInstalledSaved().collectLatest {
                if (!it) {
                    dataStoreRepository.saveInstallTime()
                }
            }
        }
    }


    fun showAppUpdateCompleted() {
        viewModelScope.launch {
            _appUpdateComplete.emit(true)
        }
    }

    fun logEventForReferral(referrerUrl: String) {

        try {
            val uri = "https://format11.com?$referrerUrl".toUri()
            val source = uri.getQueryParameter("utm_source")
            val medium = uri.getQueryParameter("utm_medium")
            val campaign = uri.getQueryParameter("utm_campaign")

            analyticsHelper.logEvent(
                AnalyticsEvent(
                    AnalyticsEvent.Types.F11_REFERRAL,
                    listOf(
                        AnalyticsEvent.Param(key = UTM_SOURCE, source.toStringOrEmpty()),
                        AnalyticsEvent.Param(key = UTM_CAMPAIGN, campaign.toStringOrEmpty()),
                        AnalyticsEvent.Param(key = UTM_MEDIUM, medium.toStringOrEmpty()),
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