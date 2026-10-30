package com.football.score.more

import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import com.football.model.alerts.AlertPresets
import com.football.model.alerts.AlertEntity
import com.football.domain.domain.AlertPreferenceUseCase
import com.football.analytics.AnalyticsManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.domain.domain.SettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface SettingUiIntent {
    data class SaveLanguage(val language: String) : SettingUiIntent
    data class SaveTheme(val theme: String) : SettingUiIntent
    data object ShareFeedback : SettingUiIntent
    data object ShareApp : SettingUiIntent
    data object Rating : SettingUiIntent
    data object PrivacyPolicy : SettingUiIntent
    data object TermsOfUse : SettingUiIntent
    data object ThemeSetting : SettingUiIntent
    data object LanguageSetting : SettingUiIntent
    data object Videos : SettingUiIntent
}

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val settingsUseCase: SettingsUseCase,
    private val alertPreferenceUseCase: AlertPreferenceUseCase,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "SettingViewModel unhandled coroutine exception")
    }

    private val analyticsManager = AnalyticsManager(analyticsHelper)

    /** Preset each new follow starts with, per entity */
    val alertDefaults: StateFlow<Map<AlertEntity, String>> = combine(
        AlertEntity.entries.map { entity -> alertPreferenceUseCase.observeDefaultPreset(entity).map { entity to it } }
    ) { it.toMap() }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun setAlertDefault(entity: AlertEntity, presetId: String) = viewModelScope.launch(exceptionHandler) {
        alertPreferenceUseCase.setDefaultPreset(entity, presetId)
        analyticsManager.trackNotificationSettingsChanged(
            alertType = "default_${entity.topic}:$presetId",
            isEnabled = presetId != AlertPresets.OFF,
        )
    }


    init {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_TAB,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "more"))
            )
        )
    }

    fun dispatch(intent: SettingUiIntent) {
        when (intent) {
            is SettingUiIntent.SaveLanguage -> saveLanguage(intent.language)
            is SettingUiIntent.SaveTheme -> saveTheme(intent.theme)
            is SettingUiIntent.ShareFeedback -> logEventForShareFeedback()
            is SettingUiIntent.ShareApp -> logEventForShareApp()
            is SettingUiIntent.Rating -> logEventForRating()
            is SettingUiIntent.PrivacyPolicy -> logEventForPrivacyPolicy()
            is SettingUiIntent.TermsOfUse -> logEventForTermsOfUse()
            is SettingUiIntent.ThemeSetting -> logEventForTheme()
            is SettingUiIntent.LanguageSetting -> logEventForLanguage()
            is SettingUiIntent.Videos -> logEventForVideos()
        }
    }

    fun saveLanguage(en: String) = viewModelScope.launch(exceptionHandler) {
        settingsUseCase.saveLanguage(en)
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

    fun logEventForVideos() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.MORE_INTERACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        "videos"
                    )
                )
            )
        )
    }

    fun saveTheme(theme: String) = viewModelScope.launch(exceptionHandler) {
        settingsUseCase.saveTheme(theme)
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

    suspend fun getAppConfiguration() = settingsUseCase.getAppConfiguration()

    suspend fun getPrivacyPolicyUrl() = settingsUseCase.getPrivacyPolicyUrl()

    suspend fun getTermsOfUse() = settingsUseCase.getTermsOfUseUrl()
}