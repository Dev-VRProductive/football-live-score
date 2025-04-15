package com.football.score.home.ui

import androidx.lifecycle.ViewModel
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.data.repository.match.MatchRepository
import com.football.score.database.model.AdUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class NiaAppViewModel @Inject constructor(
    private val analyticsHelper: AnalyticsHelper,
    private val matchRepository: MatchRepository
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

    suspend fun getHomeAdUnit(): Flow<AdUnit?> {
        return matchRepository.getHomeAdUnit()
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