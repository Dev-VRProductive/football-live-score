package com.football.score.following.ui

import androidx.lifecycle.ViewModel
import com.football.domain.domain.FollowingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FollowingViewModel @Inject constructor(private val followingUseCase: FollowingUseCase): ViewModel() {
    suspend fun getAllLeagues()= followingUseCase.getAllLeagues()
    suspend fun getAllTeams()= followingUseCase.getAllTeams()
    suspend fun getAllPlayers()= followingUseCase.getAllPlayers()

}