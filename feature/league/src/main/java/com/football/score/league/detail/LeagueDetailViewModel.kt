package com.football.score.league.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.domain.domain.FollowingUseCase
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.PlayerUseCase
import com.football.domain.domain.StandingUseCase
import com.football.model.Leagues
import com.football.model.Teams
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LeagueDetailViewModel @Inject constructor(
    private val leagueUseCase: LeagueUseCase,
    private val matchesUseCase: MatchUseCase,
    private val standingUseCase: StandingUseCase,
    private val playerUseCase: PlayerUseCase,
    private val followingUseCase: FollowingUseCase
) : ViewModel() {

    private var _selectedYear: MutableStateFlow<Int> = MutableStateFlow(0)
    var selectedYear: MutableStateFlow<Int> = _selectedYear
    private var _isFollowing:MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isTeamFollowing: Flow<Boolean> get() = _isFollowing

    fun getLeagueById(leagueId: Int) = leagueUseCase.getLeagueById(leagueId)
    fun getInjuries(leagueId: Int, season: Int) =
        leagueUseCase.getInjuries(hashMapOf("league" to leagueId, "season" to season))

    fun getStanding(leagueId: Int, season: Int) =
        standingUseCase.getStandings(hashMapOf("league" to leagueId, "season" to season))

    fun getMatches(leagueId: Int, season: Int) =
        matchesUseCase.getFixtures(hashMapOf("league" to leagueId, "season" to season))

    fun getPlayers(leagueId: Int, season: Int) =
        playerUseCase.getPlayerStatistics(hashMapOf("league" to leagueId, "season" to season))

    fun updateSelectedYear(year: Int) {
        _selectedYear.value = year
        leagueUseCase.updateSelectYear(year)
    }

    fun getLeagueTabs() = leagueUseCase.getLeagueTabs()
    fun checkTeamFollowing(teamId: String) = viewModelScope.launch {
        followingUseCase.isLeagueFollowing(teamId).collectLatest {
            if (it!=null && it.leagueId!=null){
                _isFollowing.emit(true)
            }else{
                _isFollowing.emit(false)

            }
        }
    }
    fun addLeagueToFollowing(team: Leagues.Response.League) = viewModelScope.launch {
        followingUseCase.addLeagueToFollowing(team)
        _isFollowing.emit(true)
    }

    fun removeLeagueToFollowing(team: Leagues.Response.League) = viewModelScope.launch {
        followingUseCase.removeLeagueToFollowing(team)
        _isFollowing.emit(false)
    }
}