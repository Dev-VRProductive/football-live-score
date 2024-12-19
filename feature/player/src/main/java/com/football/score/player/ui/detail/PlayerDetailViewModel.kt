package com.football.score.player.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.domain.domain.FollowingUseCase
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.PlayerUseCase
import com.football.model.PlayerProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerDetailViewModel @Inject constructor(
    private val playerUseCase: PlayerUseCase,
    private val matchUseCase: MatchUseCase,
    private val followingUseCase: FollowingUseCase
) : ViewModel() {

    private var _isFollowing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isPlayerFollowing: Flow<Boolean> get() = _isFollowing
    fun getMatches(teamId: Int) = matchUseCase.getFixtures(hashMapOf("player" to teamId))

    fun getProfile(playerId: Int) = playerUseCase.getProfile(hashMapOf("id" to playerId))
    fun getPlayerStats(playerId: Int) =
        playerUseCase.getPlayerStatistics(hashMapOf("id" to playerId))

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

    fun addPlayerToFollowing(player: PlayerProfile.Response.Player) = viewModelScope.launch {
        followingUseCase.addPlayerToFollowing(player)
        _isFollowing.emit(true)
    }

    fun removePlayerToFollowing(player: PlayerProfile.Response.Player) = viewModelScope.launch {
        followingUseCase.removePlayerToFollowing(player)
        _isFollowing.emit(false)
    }

}