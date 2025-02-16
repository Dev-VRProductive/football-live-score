package com.football.score.favorites.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.network.Dispatcher
import com.football.common.network.NiaDispatchers
import com.football.domain.domain.FavoriteUseCase
import com.football.model.League
import com.football.model.Player
import com.football.model.Team
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val followingUseCase: FavoriteUseCase, private val analyticsHelper: AnalyticsHelper,
    @Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,

    ) : ViewModel() {

    suspend fun getAllLeagues() = followingUseCase.getAllLeagues()
    suspend fun getAllTeams() = followingUseCase.getAllTeams()
    suspend fun getAllPlayers() = followingUseCase.getAllPlayers()


    fun removeLeagueToFollowing(league: League) {
        viewModelScope.launch(ioDispatcher) {
            followingUseCase.removeLeagueToFavorite(league)
        }
    }


    fun removePlayerToFollowing(player: Player) {
        viewModelScope.launch(ioDispatcher) {
            followingUseCase.removePlayerToFavorite(player)
        }
    }


    fun removeTeamToFollowing(team: Team) {
        viewModelScope.launch(ioDispatcher) {
            followingUseCase.removeTeamToFollowing(team)
        }
    }

    init {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "my_favourites"))
            )
        )
    }
}