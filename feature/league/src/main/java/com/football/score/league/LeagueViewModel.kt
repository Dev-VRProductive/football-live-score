package com.football.score.league

import androidx.lifecycle.ViewModel
import com.football.common.result.Result
import com.football.domain.domain.LeagueUseCase
import com.football.model.Leagues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class LeagueViewModel @Inject constructor(leagueUseCase: LeagueUseCase) : ViewModel() {

    val leagues: Flow<Result<List<Leagues.Response?>>> = leagueUseCase.getHomeLeagues()


}