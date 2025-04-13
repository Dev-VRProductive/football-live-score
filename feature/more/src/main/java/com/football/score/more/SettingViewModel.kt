package com.football.score.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.data.repository.datastore.DataStoreRepository
import com.football.datastore.keys.PreferencesKeys
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val dataStoreRepository: DataStoreRepository,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {


    init {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_TAB,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "settings"))
            )
        )
    }

    fun saveLanguage(en: String) = viewModelScope.launch {
        dataStoreRepository.saveLanguage(en)
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.MORE_INTERACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.SELECT_LANGUAGE
                    ),
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.LANGUAGE,
                        en
                    )
                )
            )
        )
    }

    fun logEventForShareFeedback() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.MORE_INTERACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.SHARE_FEEDBACK
                    )
                )
            )
        )
    }

    fun logEventForShareApp() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.MORE_INTERACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.SHARE_APP
                    )
                )
            )
        )
    }

    fun logEventForRating() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.MORE_INTERACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.RATING_REVIEW
                    )
                )
            )
        )
    }

    fun logEventForPrivacyPolicy() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.MORE_INTERACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.PRIVACY_POLICY
                    )
                )
            )
        )
    }

    fun logEventForTheme() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.MORE_INTERACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.THEME
                    )
                )
            )
        )
    }

    fun logEventForLanguage() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.MORE_INTERACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.LANGUAGE
                    )
                )
            )
        )
    }

    fun logEventForTermsOfUse() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.MORE_INTERACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.TERMS_OF_USE
                    )
                )
            )
        )
    }

    fun saveTheme(theme: String) = viewModelScope.launch {
        dataStoreRepository.saveTheme(theme)
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.MORE_INTERACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.CHANGE_THEME
                    ),
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.THEME,
                        theme
                    )
                )
            )
        )
    }

    suspend fun getAppConfiguration() = dataStoreRepository.getAppConfiguration()

    suspend fun getPrivacyPolicyUrl() =
        dataStoreRepository.getString(PreferencesKeys.PRIVACY_POLICY_URL)

    suspend fun getTermsOfUse() = dataStoreRepository.getString(PreferencesKeys.TERMS_USE_URL)
}