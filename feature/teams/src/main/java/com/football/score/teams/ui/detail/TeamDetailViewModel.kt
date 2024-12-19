package com.football.score.teams.ui.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.common.result.Result
import com.football.domain.domain.FollowingUseCase
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.TeamUseCase
import com.football.model.FixtureDetail
import com.football.model.Leagues
import com.football.model.Teams
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class TeamDetailViewModel @Inject constructor(private val tesmUseCase: TeamUseCase, private val matchUseCase: MatchUseCase,private val leagueUseCase: LeagueUseCase,private val followingUseCase: FollowingUseCase) :
    ViewModel() {
    private var _teamLeagueSeasons: MutableStateFlow<Result<Leagues>> =
        MutableStateFlow(Result.Loading())
    val teamLeagueSeasons: Flow<Result<Leagues>> get() = _teamLeagueSeasons

    private var _isFollowing:MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isTeamFollowing:Flow<Boolean> get() = _isFollowing

    fun loadTeamLeagues(teamId: String) {
        viewModelScope.launch {
            leagueUseCase.getLeagues(
                hashMapOf(
                    "team" to teamId,
                )
            ).collectLatest {
                _teamLeagueSeasons.emit(it)
            }
        }
    }
    fun getMatches(teamId:Int)= matchUseCase.getFixtures(hashMapOf("team" to teamId))

    fun getTeam(fixtureId: String) = tesmUseCase.getTeams(hashMapOf("id" to fixtureId))
    fun getTeamStats(teamId: Int,league:Int,season:Int) = tesmUseCase.getTeamStats(hashMapOf("team" to teamId,"league" to league,"season" to season))

    fun getTeamTransfers(teamId: Int) = tesmUseCase.getTeamTransfers(hashMapOf("team" to teamId))
    fun getTeamSquads(teamId: Int) = tesmUseCase.getTeamSquads(hashMapOf("team" to teamId))

    fun checkTeamFollowing(teamId: String) = viewModelScope.launch {
        followingUseCase.isTeamFollowing(teamId).collectLatest {
            if (it!=null && it.teamId!=null){
                _isFollowing.emit(true)
            }else{
                _isFollowing.emit(false)

            }
        }
    }
    fun addTeamToFollowing(team:Teams.Response.Team) = viewModelScope.launch {
        followingUseCase.addTeamToFollowing(team)
        _isFollowing.emit(true)
    }

    fun removeTeamToFollowing(team:Teams.Response.Team) = viewModelScope.launch {
        followingUseCase.removeTeamToFollowing(team)
        _isFollowing.emit(false)
    }

}