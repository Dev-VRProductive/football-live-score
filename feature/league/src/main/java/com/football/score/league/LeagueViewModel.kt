package com.football.score.league

import androidx.lifecycle.ViewModel
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.domain.domain.FavoriteUseCase
import com.football.domain.domain.LeagueUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LeagueViewModel @Inject constructor(
    leagueUseCase: LeagueUseCase,
    private val followingUseCase: FavoriteUseCase,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {

    val leaguesByCountry = leagueUseCase.getLeaguesByCountry()
    val leagues = leagueUseCase.getHomeLeagues()
    suspend fun followingLeagues() = followingUseCase.getAllLeagues()

    init {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "league"))
            )
        )
    }
}