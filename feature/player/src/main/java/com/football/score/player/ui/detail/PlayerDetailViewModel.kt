package com.football.score.player.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.FAV_TYPE
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.extensions.PlayerDetailRoute
import com.football.common.result.Result
import com.football.domain.domain.FavoriteUseCase
import com.football.domain.domain.PlayerUseCase
import com.football.model.Player
import com.football.model.PlayerQuery
import com.football.model.PlayerStatistics
import com.football.model.TransferQuery
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerDetailViewModel @Inject constructor(
    val savedStateHandle: SavedStateHandle,
    private val playerUseCase: PlayerUseCase,
    private val favoriteUseCase: FavoriteUseCase,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {
    private var _selectedYear: MutableStateFlow<Int?> = MutableStateFlow(null)
    var selectedYear: Flow<Int?> = _selectedYear

    private var _seasons: MutableStateFlow<List<Int?>?> = MutableStateFlow(arrayListOf())
    val seasons: Flow<List<Int?>?> get() = _seasons

    private var _isFollowing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isPlayerFollowing: Flow<Boolean> get() = _isFollowing

    private val _profileState =
        MutableStateFlow<Result<PlayerStatistics.Response?>>(Result.Loading())
    val profileState: Flow<Result<PlayerStatistics.Response?>> get() = _profileState

    val playerId = savedStateHandle.toRoute<PlayerDetailRoute>().playerId
    val name = savedStateHandle.toRoute<PlayerDetailRoute>().playerName
    val logo = savedStateHandle.toRoute<PlayerDetailRoute>().playerImage
    val teamName = savedStateHandle.toRoute<PlayerDetailRoute>().teamName
    val colorCode = savedStateHandle.toRoute<PlayerDetailRoute>().colorCode
    fun loadPlayerSeasons(playerId: String) {
        // players/seasons is broken server-side: confirmed via a raw curl outside the app
        // entirely that api.format11.com's proxy unconditionally injects its own invalid
        // "season" param into the upstream api-sports.io call for this route, so every request
        // errors regardless of what the client sends — there's no parameter fix on our end that
        // can change that. Generating a client-side year range instead of depending on a call
        // that always fails, so the season picker always has multiple real options rather than
        // being stuck waiting on a network response that can never succeed.
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        val recentSeasons = (currentYear downTo EARLIEST_SEASON_YEAR).toList()
        viewModelScope.launch {
            _seasons.emit(recentSeasons)
            _selectedYear.emit(currentYear)
        }
    }

    fun loadProfileStats(playerId: String, season: Int) {
        try {
            viewModelScope.launch(Dispatchers.IO) {
                playerUseCase.getPlayerStatistics(
                    PlayerQuery(
                        id = playerId.toIntOrNull(),
                        season = season
                    )
                )
                    .collectLatest {
                        when (it) {
                            is Result.Error -> {
                            }

                            is Result.Loading -> {

                            }

                            is Result.Success -> {
                                if (it.data.response?.isNotEmpty() == true) {
                                    it.data.response?.firstOrNull()
                                        .let { it1 -> _profileState.emit(Result.Success(it1)) }
                                } else {
                                    _profileState.emit(Result.Error(Exception()))
                                }
                            }
                        }
                    }
            }
        } catch (e: Exception) {
            viewModelScope.launch {
                _profileState.emit(Result.Error(e))
            }
        }
    }


    fun getPlayerTransfers(teamId: String) =
        playerUseCase.getPlayerTransfers(TransferQuery(player = teamId.toIntOrNull()))

    fun getTrophies(playerId: String) = playerUseCase.getTrophies(playerId)

    fun getTeamSquads(teamId: Int) = playerUseCase.getPlayerSquad(PlayerQuery(id = teamId))


    fun checkPlayerFollowing(teamId: String) = viewModelScope.launch {
        favoriteUseCase.isPlayerFavorite(teamId).collectLatest {
            if (it != null && it.id != null) {
                _isFollowing.emit(true)
            } else {
                _isFollowing.emit(false)

            }
        }
    }

    fun addPlayerToFollowing(player: Player) = viewModelScope.launch {
        favoriteUseCase.addPlayerToFavorite(player)

        _isFollowing.emit(true)
    }

    fun removePlayerToFollowing(player: Player) = viewModelScope.launch {
        favoriteUseCase.removePlayerToFavorite(player)
        _isFollowing.emit(false)
    }

    fun logEvent(tab: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "player|${playerId}|${tab}|${name}"))
            )
        )
    }

    fun logFavoriteAction() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.FAV_ACTION,
                listOf(
                    AnalyticsEvent.Param(key = SCREEN_NAME, "player|${playerId}|${name}"),
                    AnalyticsEvent.Param(key = FAV_TYPE, AnalyticsEvent.FavoriteType.PLAYER)
                )
            )
        )
    }

    fun updateSelectedYear(item: Int) {
        viewModelScope.launch {
            _selectedYear.emit(item)
        }
    }

    suspend fun getAdListing() = playerUseCase.getListingAdUnit()

    private companion object {
        const val EARLIEST_SEASON_YEAR = 2012
    }
}