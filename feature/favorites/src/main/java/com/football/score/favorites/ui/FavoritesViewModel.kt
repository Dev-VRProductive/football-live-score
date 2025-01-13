package com.football.score.favorites.ui

import androidx.lifecycle.ViewModel
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.domain.domain.FavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val followingUseCase: FavoriteUseCase, private val analyticsHelper: AnalyticsHelper
) : ViewModel() {
    suspend fun getAllLeagues() = followingUseCase.getAllLeagues()
    suspend fun getAllTeams() = followingUseCase.getAllTeams()
    suspend fun getAllPlayers() = followingUseCase.getAllPlayers()


    init {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "my_favourites"))
            )
        )
    }
}