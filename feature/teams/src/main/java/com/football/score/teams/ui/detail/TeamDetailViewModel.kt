package com.football.score.teams.ui.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.football.common.result.Result
import com.football.domain.domain.FollowingUseCase
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.TeamUseCase
import com.football.model.Leagues
import com.football.model.Team
import com.football.model.Teams
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TeamDetailViewModel @Inject constructor(private val tesmUseCase: TeamUseCase, private val matchUseCase: MatchUseCase,private val leagueUseCase: LeagueUseCase,private val followingUseCase: FollowingUseCase) :
    ViewModel() {
    private var _teamLeagueSeasons: MutableStateFlow<Leagues?> = MutableStateFlow(null)
    val teamLeagueSeasons: Flow<Leagues?> get() = _teamLeagueSeasons

    private var _isFollowing:MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isTeamFollowing:Flow<Boolean> get() = _isFollowing

    private var _seasons:MutableStateFlow<List<Int>?> = MutableStateFlow(null)
    val seasons: Flow<List<Int>?> get() = _seasons

    private var _selectedYear:MutableStateFlow<Int?> = MutableStateFlow(null)
    val selectedYear: Flow<Int?> get() = _selectedYear

    private var _teamInfo:MutableStateFlow<Teams.Response?> = MutableStateFlow(null)
    val teamInfo: Flow<Teams.Response?> get() = _teamInfo

    init {


    }
     fun loadTeamInfo(teamId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            tesmUseCase.getTeamsById(hashMapOf("id" to teamId)).collectLatest {
                when(it){
                    is Result.Success -> {
                        _teamInfo.emit(it.data.response.firstOrNull())
                    }

                    is Result.Error -> {

                    }
                    is Result.Loading ->{

                    }
                }
            }
        }
    }

    fun loadTeamLeagues(teamId: String) {
        loadTeamInfo(teamId)
        viewModelScope.launch {
            Log.e("loadTeamLeagues: ","" )
            leagueUseCase.getLeagues(
                hashMapOf(
                    "team" to teamId,
                )
            ).collectLatest {
                when(it){
                    is Result.Error -> {

                    }
                    is Result.Loading -> {

                    }
                    is Result.Success ->{
                        _teamLeagueSeasons.emit(it.data)
                        val uniqueSeasons = mutableSetOf<Int>()
                        val league = it.data.response
                        league?.forEach {
                            it?.seasons?.forEach {
                                uniqueSeasons.add(it?.year?:0)
                            }
                        }
                        uniqueSeasons.addAll(uniqueSeasons.sorted().sortedDescending())
                        _seasons.emit(uniqueSeasons.toList())
                        _selectedYear.emit(uniqueSeasons.toList().first())

                    }
                }

            }
        }
    }

    fun updateSelectedYear(year: Int) {
        viewModelScope.launch {
            _selectedYear.emit(year)
            leagueUseCase.updateSelectYear(year)
        }
    }

    fun getMatches(teamId:String,season: Int)= matchUseCase.getFixtures(hashMapOf("team" to teamId,"season" to season))

    fun getTeamStats(teamId: String,league:Int,season:Int) = tesmUseCase.getTeamStats(hashMapOf("team" to teamId,"league" to league,"season" to season))

    fun getTeamTransfers(teamId: String) = tesmUseCase.getTeamTransfers(hashMapOf("team" to teamId))
    fun getTeamSquads(teamId: String) = tesmUseCase.getTeamSquads(hashMapOf("team" to teamId))

    fun checkTeamFollowing(teamId: String) = viewModelScope.launch {
        followingUseCase.isTeamFollowing(teamId).collectLatest {
            if (it!=null && it.teamId!=null){
                _isFollowing.emit(true)
            }else{
                _isFollowing.emit(false)

            }
        }
    }
    fun addTeamToFollowing(team: Team) = viewModelScope.launch {
        followingUseCase.addTeamToFollowing(team)
        _isFollowing.emit(true)
    }

    fun removeTeamToFollowing(team: Team) = viewModelScope.launch {
        followingUseCase.removeTeamToFollowing(team)
        _isFollowing.emit(false)
    }

}