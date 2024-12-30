package com.football.score.player.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.common.result.Result
import com.football.domain.domain.FollowingUseCase
import com.football.domain.domain.PlayerUseCase
import com.football.model.PlayerStatistics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerDetailViewModel @Inject constructor(
    private val playerUseCase: PlayerUseCase,
    private val followingUseCase: FollowingUseCase
) : ViewModel() {
    private var _selectedYear: MutableStateFlow<Int?> = MutableStateFlow(null)
    var selectedYear: MutableStateFlow<Int?> = _selectedYear


    private var _seasons:MutableStateFlow<List<Int?>?> = MutableStateFlow(arrayListOf())

    val seasons: Flow<List<Int?>?> get() =  _seasons
    private var _isFollowing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isPlayerFollowing: Flow<Boolean> get() = _isFollowing

    private val _profileState = MutableStateFlow<PlayerStatistics.Response?>(null)
    val profileState: Flow<PlayerStatistics.Response?> get() = _profileState


    fun loadPlayerSeasons(playerId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            playerUseCase.getPlayerSeason(playerId).collectLatest {
                when(it){
                    is Result.Error -> {

                    }
                    is Result.Loading ->{

                    }
                    is Result.Success -> {
                        _seasons.emit(it.data.response?.reversed())
                        _selectedYear.emit(it.data.response?.last())
                    }
                }
            }
        }
    }

    fun loadProfileStats(playerId: Int, season: Int){
        viewModelScope.launch(Dispatchers.IO) {
            playerUseCase.getPlayerStatistics(hashMapOf("id" to playerId,"season" to season)).collectLatest {
                when(it){
                    is Result.Error -> {
                        }
                    is Result.Loading ->{

                    }
                    is Result.Success -> {
                        it.data.response?.firstOrNull()?.let { it1 -> _profileState.emit(it1) }
                    }
                }
            }
        }
    }


    fun getPlayerTransfers(teamId: Int) =
        playerUseCase.getPlayerTransfers(hashMapOf("player" to teamId))

    fun getTeamSquads(teamId: Int) = playerUseCase.getPlayerSquad(hashMapOf("player" to teamId))
    fun checkPlayerFollowing(teamId: String) = viewModelScope.launch {
        followingUseCase.isPlayerFollowing(teamId).collectLatest {
            if (it != null && it.playerId != null) {
                _isFollowing.emit(true)
            } else {
                _isFollowing.emit(false)

            }
        }
    }

    fun addPlayerToFollowing(player: PlayerStatistics.Response.Player) = viewModelScope.launch {
        followingUseCase.addPlayerToFollowing(player)
        _isFollowing.emit(true)
    }

    fun removePlayerToFollowing(player: PlayerStatistics.Response.Player) = viewModelScope.launch {
        followingUseCase.removePlayerToFollowing(player)
        _isFollowing.emit(false)
    }

    fun updateSelectedYear(item: Int) {
        viewModelScope.launch {
            _selectedYear.emit(item)
        }
    }

}