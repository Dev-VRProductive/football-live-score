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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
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
    private var _isFollowing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isLeagueFollowing: Flow<Boolean> get() = _isFollowing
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
        _isFollowing.emit(true)
    }

    fun removeLeagueToFollowing(team: League) = viewModelScope.launch {
        followingUseCase.removeLeagueToFavorite(team)
        _isFollowing.emit(false)
    }
    fun checkLeagueFavorite(leagueId: String) = viewModelScope.launch {
        followingUseCase.isLeagueFavorite(leagueId).collectLatest {
            if (it != null && it.leagueId != null) {
                _isFollowing.emit(true)
            } else {
                _isFollowing.emit(false)

            }
        }
    }
}