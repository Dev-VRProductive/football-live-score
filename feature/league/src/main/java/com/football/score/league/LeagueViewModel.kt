package com.football.score.league

import androidx.lifecycle.ViewModel
import com.football.domain.domain.FollowingUseCase
import com.football.domain.domain.LeagueUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LeagueViewModel @Inject constructor(leagueUseCase: LeagueUseCase,private val followingUseCase: FollowingUseCase) : ViewModel() {

    val leaguesByCountry = leagueUseCase.getLeaguesByCountry()
    val leagues = leagueUseCase.getHomeLeagues()
    suspend fun followingLeagues() = followingUseCase.getAllLeagues()

}