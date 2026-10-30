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
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface FavoritesUiIntent {
    data class RemoveLeague(val league: League) : FavoritesUiIntent
    data class RemovePlayer(val player: Player) : FavoritesUiIntent
    data class RemoveTeam(val team: Team) : FavoritesUiIntent
}

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val followingUseCase: FavoriteUseCase,
    private val analyticsHelper: AnalyticsHelper,
    @Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    private val analyticsManager: com.football.analytics.AnalyticsManager = com.football.analytics.AnalyticsManager(analyticsHelper),
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "FavoritesViewModel unhandled coroutine exception")
    }

    init {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_TAB,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "my_favourites"))
            )
        )
    }

    fun dispatch(intent: FavoritesUiIntent) {
        when (intent) {
            is FavoritesUiIntent.RemoveLeague -> removeLeagueToFollowing(intent.league)
            is FavoritesUiIntent.RemovePlayer -> removePlayerToFollowing(intent.player)
            is FavoritesUiIntent.RemoveTeam -> removeTeamToFollowing(intent.team)
        }
    }

    suspend fun getAllLeagues() = followingUseCase.getAllLeagues()
    suspend fun getAllTeams() = followingUseCase.getAllTeams()
    suspend fun getAllPlayers() = followingUseCase.getAllPlayers()

    fun removeLeagueToFollowing(league: League) {
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            followingUseCase.removeLeagueToFavorite(league)
            analyticsManager.trackFavoriteRemoved(
                entityType = "league",
                entityId = league.id.toString(),
                entityName = league.name ?: ""
            )
        }
    }

    fun removePlayerToFollowing(player: Player) {
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            followingUseCase.removePlayerToFavorite(player)
            analyticsManager.trackFavoriteRemoved(
                entityType = "player",
                entityId = player.id.toString(),
                entityName = player.name ?: ""
            )
        }
    }

    fun removeTeamToFollowing(team: Team) {
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            followingUseCase.removeTeamToFollowing(team)
            analyticsManager.trackFavoriteRemoved(
                entityType = "team",
                entityId = team.id.toString(),
                entityName = team.name ?: ""
            )
        }
    }
}