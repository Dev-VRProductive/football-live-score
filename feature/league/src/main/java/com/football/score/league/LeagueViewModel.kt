package com.football.score.league

import androidx.lifecycle.ViewModel
import com.football.domain.domain.LeagueUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LeagueViewModel @Inject constructor(private val leagueUseCase: LeagueUseCase): ViewModel() {

    fun getLeagues() = leagueUseCase.getLeagues(hashMapOf())


}