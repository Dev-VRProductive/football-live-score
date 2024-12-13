package com.football.score.player.ui.detail

import androidx.lifecycle.ViewModel
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.PlayerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PlayerDetailViewModel @Inject constructor(private val playerUseCase: PlayerUseCase,private val matchUseCase: MatchUseCase) :
    ViewModel() {

    fun getMatches(teamId:Int)= matchUseCase.getFixtures(hashMapOf("player" to teamId))

    fun getProfile(playerId: Int) = playerUseCase.getProfile(hashMapOf("id" to playerId))
    fun getPlayerStats(playerId: Int) = playerUseCase.getPlayerStatistics(hashMapOf("id" to playerId))

    fun getPlayerTransfers(teamId: Int) = playerUseCase.getPlayerTransfers(hashMapOf("player" to teamId))
    fun getTeamSquads(teamId: Int) = playerUseCase.getPlayerSquad(hashMapOf("player" to teamId))

}