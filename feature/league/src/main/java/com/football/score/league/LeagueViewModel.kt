package com.football.score.league

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.domain.domain.FavoriteUseCase
import com.football.domain.domain.LeagueUseCase
import com.football.model.League
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LeagueViewModel @Inject constructor(
    private val leagueUseCase: LeagueUseCase,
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
    fun addLeagueToFollowing(team: League) = viewModelScope.launch {
        followingUseCase.addLeagueToFavorite(team)
    }

    suspend fun getLeaguesAdUnit() = leagueUseCase.getLeaguesAdUnit()


    fun removeLeagueToFollowing(team: League) = viewModelScope.launch {
        followingUseCase.removeLeagueToFavorite(team)
    }


    suspend fun checkLeagueFavorite(leagueId: String) = followingUseCase.isLeagueFavorite(leagueId)

}