package com.football.score.home.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.football.common.Utils
import com.football.common.result.Result
import com.football.data.Param
import com.football.domain.domain.FavoriteUseCase
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.PlayerUseCase
import com.football.domain.domain.TeamUseCase
import com.football.model.League
import com.football.model.ListItem
import com.football.model.Player
import com.football.model.PlayerSquad
import com.football.model.Team
import com.football.model.Teams
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val followingUseCase: FavoriteUseCase,
    private val leagueUseCase: LeagueUseCase,
    private val teamUseCase: TeamUseCase,
    private val playerUseCase: PlayerUseCase,
) : ViewModel() {

    private val _leagues =
        MutableStateFlow<Result<Pair<List<ListItem>, List<ListItem>>>>(Result.Loading())
    val leagues: StateFlow<Result<Pair<List<ListItem>, List<ListItem>>>> = _leagues.asStateFlow()
    suspend fun followingTeams() = followingUseCase.getAllTeams()
    fun addLeagueToFollowing(team: League) = viewModelScope.launch {
        followingUseCase.addLeagueToFavorite(team)
    }
    fun fetchLeagues() {
        viewModelScope.launch {
            leagueUseCase.getLeaguesData().collectLatest { result ->
                _leagues.value = result
            }
        }
    }
    suspend fun isLeagueFollowed(leagueId: String) = followingUseCase.isLeagueFavorite(leagueId)
    suspend fun isTeamFollowed(teamId: String) = followingUseCase.isTeamFollowing(teamId)
    fun addTeamToFollowing(team: Team) = viewModelScope.launch {
        followingUseCase.addTeamToFavorite(team)
    }

    fun addPlayerToFollowing(player: Player) = viewModelScope.launch {
        followingUseCase.addPlayerToFavorite(player)
    }

    suspend fun getSuggestedCountries() = leagueUseCase.getSuggestedCountries()

    fun getCurrentTeams(): Flow<Result<Teams>> =
        teamUseCase.getTeams(hashMapOf(Param.COUNTRY to Utils.getLocalCountry()))

    fun getSuggestedTeams(countries: List<String>) = teamUseCase.getCurrentTeams(countries)
    fun getPlayersForTeams(leagueIds: List<Int>): Flow<PagingData<PlayerSquad.Response>> =
        playerUseCase.getPlayersForTeams(leagueIds).cachedIn(viewModelScope)

    fun onboardingCompleted() = viewModelScope.launch {
        followingUseCase.onBoardingCompleted()
    }
}