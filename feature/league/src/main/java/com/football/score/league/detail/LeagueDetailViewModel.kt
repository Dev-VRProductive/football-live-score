package com.football.score.league.detail

import androidx.lifecycle.ViewModel
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.PlayerUseCase
import com.football.domain.domain.StandingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

@HiltViewModel
class LeagueDetailViewModel @Inject constructor(
    private val leagueUseCase: LeagueUseCase,
    private val matchesUseCase: MatchUseCase,
    private val standingUseCase: StandingUseCase,
    private val playerUseCase: PlayerUseCase
) : ViewModel() {

    private var _selectedYear: MutableStateFlow<Int> = MutableStateFlow(0)
    var selectedYear: MutableStateFlow<Int> = _selectedYear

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

}