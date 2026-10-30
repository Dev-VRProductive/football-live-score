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
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface PlayerDetailUiIntent {
    data class LoadSeasons(val playerId: String) : PlayerDetailUiIntent
    data class LoadStats(val playerId: String, val season: Int) : PlayerDetailUiIntent
    data class SelectYear(val year: Int) : PlayerDetailUiIntent
    data class ToggleFollow(val player: Player, val isFollowing: Boolean) : PlayerDetailUiIntent
    data class LogTabEvent(val tab: String) : PlayerDetailUiIntent
}

@HiltViewModel
class PlayerDetailViewModel @Inject constructor(
    val savedStateHandle: SavedStateHandle,
    private val playerUseCase: PlayerUseCase,
    private val favoriteUseCase: FavoriteUseCase,
    private val analyticsHelper: AnalyticsHelper,
    private val analyticsManager: com.football.analytics.AnalyticsManager = com.football.analytics.AnalyticsManager(analyticsHelper),
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "PlayerDetailViewModel unhandled coroutine exception")
        _profileState.value = Result.Error(throwable)
    }

    private val _selectedYear = MutableStateFlow<Int?>(null)
    val selectedYear: Flow<Int?> get() = _selectedYear

    private val _seasons = MutableStateFlow<List<Int?>?>(emptyList())
    val seasons: Flow<List<Int?>?> get() = _seasons

    private val _isFollowing = MutableStateFlow(false)
    val isPlayerFollowing: Flow<Boolean> get() = _isFollowing

    private val _profileState =
        MutableStateFlow<Result<PlayerStatistics.Response?>>(Result.Loading())
    val profileState: Flow<Result<PlayerStatistics.Response?>> get() = _profileState

    val playerId = savedStateHandle.toRoute<PlayerDetailRoute>().playerId
    val name = savedStateHandle.toRoute<PlayerDetailRoute>().playerName
    val logo = savedStateHandle.toRoute<PlayerDetailRoute>().playerImage
    val teamName = savedStateHandle.toRoute<PlayerDetailRoute>().teamName
    val colorCode = savedStateHandle.toRoute<PlayerDetailRoute>().colorCode

    fun dispatch(intent: PlayerDetailUiIntent) {
        when (intent) {
            is PlayerDetailUiIntent.LoadSeasons -> loadPlayerSeasons(intent.playerId)
            is PlayerDetailUiIntent.LoadStats -> loadProfileStats(intent.playerId, intent.season)
            is PlayerDetailUiIntent.SelectYear -> updateSelectedYear(intent.year)
            is PlayerDetailUiIntent.ToggleFollow -> {
                if (intent.isFollowing) removePlayerToFollowing(intent.player) else addPlayerToFollowing(intent.player)
            }
            is PlayerDetailUiIntent.LogTabEvent -> logEvent(intent.tab)
        }
    }

    fun loadPlayerSeasons(playerId: String) {
        val seasonsList = playerUseCase.getAvailablePlayerSeasons()
        val currentYear = seasonsList.firstOrNull()
        viewModelScope.launch(exceptionHandler) {
            _seasons.emit(seasonsList)
            _selectedYear.emit(currentYear)
        }
    }

    fun loadProfileStats(playerId: String, season: Int) {
        val id = playerId.toIntOrNull() ?: return
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            playerUseCase.getPlayerProfileStats(id, season).collectLatest { result ->
                _profileState.emit(result)
            }
        }
    }

    fun getPlayerTransfers(teamId: String) =
        playerUseCase.getPlayerTransfers(TransferQuery(player = teamId.toIntOrNull()))

    fun getTrophies(playerId: String) = playerUseCase.getTrophies(playerId)

    fun getTeamSquads(teamId: Int) = playerUseCase.getPlayerSquad(PlayerQuery(id = teamId))

    fun checkPlayerFollowing(teamId: String) = viewModelScope.launch(exceptionHandler) {
        favoriteUseCase.isPlayerFavorite(teamId).collectLatest {
            _isFollowing.emit(it?.id != null)
        }
    }

    fun addPlayerToFollowing(player: Player) = viewModelScope.launch(exceptionHandler) {
        favoriteUseCase.addPlayerToFavorite(player)
        _isFollowing.emit(true)
        logFavoriteAction()
        analyticsManager.trackFavoriteAdded(
            entityType = "player",
            entityId = player.id.toString(),
            entityName = player.name ?: "",
            sourceScreen = "player_detail"
        )
    }

    fun removePlayerToFollowing(player: Player) = viewModelScope.launch(exceptionHandler) {
        favoriteUseCase.removePlayerToFavorite(player)
        _isFollowing.emit(false)
        logFavoriteAction()
        analyticsManager.trackFavoriteRemoved(
            entityType = "player",
            entityId = player.id.toString(),
            entityName = player.name ?: ""
        )
    }

    fun logEvent(tab: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "player|$playerId|$tab|$name"))
            )
        )
    }

    fun logFavoriteAction() {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.FAV_ACTION,
                listOf(
                    AnalyticsEvent.Param(key = SCREEN_NAME, "player|$playerId|$name"),
                    AnalyticsEvent.Param(key = FAV_TYPE, AnalyticsEvent.FavoriteType.PLAYER)
                )
            )
        )
    }

    fun updateSelectedYear(item: Int) {
        viewModelScope.launch(exceptionHandler) {
            _selectedYear.emit(item)
        }
    }

    suspend fun getAdListing() = playerUseCase.getListingAdUnit()
}
