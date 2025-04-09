package com.football.score.home.ui

import androidx.lifecycle.ViewModel
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NiaAppViewModel @Inject constructor(
    private val analyticsHelper: AnalyticsHelper
) :
    ViewModel() {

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
}