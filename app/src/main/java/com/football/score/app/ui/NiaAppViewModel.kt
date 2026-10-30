package com.football.score.app.ui

import androidx.lifecycle.ViewModel
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.domain.domain.MatchUseCase
import com.football.model.AdUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

sealed interface NiaAppUiIntent {
    data object CalendarActionClicked : NiaAppUiIntent
    data object SearchActionClicked : NiaAppUiIntent
}

@HiltViewModel
class NiaAppViewModel @Inject constructor(
    private val analyticsHelper: AnalyticsHelper,
    private val matchUseCase: MatchUseCase,
    private val analyticsManager: com.football.analytics.AnalyticsManager = com.football.analytics.AnalyticsManager(analyticsHelper),
) : ViewModel() {

    fun trackOfflineModeTriggered(currentScreen: String) {
        analyticsManager.trackOfflineModeTriggered(currentScreen)
    }

    fun logEventForCalenderAction() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.COMMON_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.MATCH_CALENDAR
                    )
                )
            )
        )
    }

    suspend fun getHomeAdUnit(): Flow<AdUnit?> {
        return matchUseCase.getHomeAdUnit()
    }

    fun logEventForSearchAction() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.COMMON_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.SEARCH_ITEM
                    )
                )
            )
        )
    }

    fun onIntent(intent: NiaAppUiIntent) {
        when (intent) {
            is NiaAppUiIntent.CalendarActionClicked -> logEventForCalenderAction()
            is NiaAppUiIntent.SearchActionClicked -> logEventForSearchAction()
        }
    }
}