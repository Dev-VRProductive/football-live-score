package com.football.score.teams.ui.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.common.result.Result
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.TeamUseCase
import com.football.model.FixtureDetail
import com.football.model.Leagues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class TeamDetailViewModel @Inject constructor(private val tesmUseCase: TeamUseCase, private val matchUseCase: MatchUseCase,private val leagueUseCase: LeagueUseCase) :
    ViewModel() {
    private var _teamLeagueSeasons: MutableStateFlow<Result<Leagues>> =
        MutableStateFlow(Result.Loading())
    val teamLeagueSeasons: Flow<Result<Leagues>> get() = _teamLeagueSeasons

    fun loadTeamLeagues(teamId: String) {
        viewModelScope.launch {
            leagueUseCase.getLeagues(
                hashMapOf(
                    "team" to teamId,
                    "Timezone" to ZoneId.systemDefault()
                )
            ).collectLatest {
                Log.e("loadMatchDetails: ", it.toString())
                _teamLeagueSeasons.emit(it)
            }
        }
    }
    fun getMatches(teamId:Int)= matchUseCase.getFixtures(hashMapOf("team" to teamId))

    fun getTeam(fixtureId: String) = tesmUseCase.getTeams(hashMapOf("id" to fixtureId))
    fun getTeamStats(teamId: Int,league:Int,season:Int) = tesmUseCase.getTeamStats(hashMapOf("team" to teamId,"league" to league,"season" to season))

    fun getTeamTransfers(teamId: Int) = tesmUseCase.getTeamTransfers(hashMapOf("team" to teamId))
    fun getTeamSquads(teamId: Int) = tesmUseCase.getTeamSquads(hashMapOf("team" to teamId))

}