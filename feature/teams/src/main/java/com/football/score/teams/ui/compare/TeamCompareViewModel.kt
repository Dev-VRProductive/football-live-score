package com.football.score.teams.ui.compare

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.football.common.extensions.CompareTeamRoute
import com.football.common.result.Result
import com.football.domain.domain.TeamCompareUseCase
import com.football.model.Leagues
import com.football.model.TeamStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface TeamCompareUiIntent {
    data class SetTeam(val slot: Int, val id: String, val name: String, val logo: String) : TeamCompareUiIntent
    data class SelectLeagueSeason(val slot: Int, val league: Leagues.Response, val season: Leagues.Response.Season) : TeamCompareUiIntent
}

@HiltViewModel
class TeamCompareViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val teamCompareUseCase: TeamCompareUseCase
) : ViewModel() {

    private val compareRoute = savedStateHandle.toRoute<CompareTeamRoute>()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "Unhandled exception in TeamCompareViewModel")
        _uiState.update { it.copy(isLoading = false) }
    }

    private val _uiState = MutableStateFlow(
        TeamCompareUiState(
            team1 = ComparableTeam(
                id = compareRoute.teamId1,
                name = compareRoute.team1Name,
                logo = compareRoute.team1Logo
            )
        )
    )
    val uiState: StateFlow<TeamCompareUiState> = _uiState.asStateFlow()

    init {
        loadTeamData(1, compareRoute.teamId1, compareRoute.team1Name, compareRoute.team1Logo)
        if (compareRoute.teamId2.isNotEmpty()) {
            loadTeamData(2, compareRoute.teamId2, compareRoute.team2Name, compareRoute.team2Logo)
        }
        observeSelectedTeamFromBackStack()
    }

    fun onIntent(intent: TeamCompareUiIntent) {
        when (intent) {
            is TeamCompareUiIntent.SetTeam -> setTeam(intent.slot, intent.id, intent.name, intent.logo)
            is TeamCompareUiIntent.SelectLeagueSeason -> selectLeagueSeason(intent.slot, intent.league, intent.season)
        }
    }

    private fun observeSelectedTeamFromBackStack() {
        viewModelScope.launch(exceptionHandler) {
            savedStateHandle.getStateFlow("selected_team_id", "").collectLatest { teamId ->
                if (teamId.isNotEmpty()) {
                    val slot = savedStateHandle.get<Int>("selected_team_slot") ?: 2
                    val name = savedStateHandle.get<String>("selected_team_name").orEmpty()
                    val logo = savedStateHandle.get<String>("selected_team_logo").orEmpty()
                    setTeam(slot, teamId, name, logo)
                    savedStateHandle["selected_team_id"] = ""
                }
            }
        }
    }

    fun setTeam(slot: Int, id: String, name: String, logo: String) {
        if (id.isEmpty()) return
        loadTeamData(slot, id, name, logo)
    }

    private fun loadTeamData(slot: Int, teamId: String, teamName: String, teamLogo: String) {
        val updatedTeam = (if (slot == 1) _uiState.value.team1 else (_uiState.value.team2 ?: ComparableTeam()))
            .copy(id = teamId, name = teamName, logo = teamLogo)
        _uiState.update {
            if (slot == 1) it.copy(team1 = updatedTeam) else it.copy(team2 = updatedTeam)
        }
        checkAndLoadH2H()

        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            val teamIdInt = teamId.toIntOrNull() ?: return@launch
            val preferredLeagueId = if (slot == 2) _uiState.value.team1.selectedLeague?.league?.id else null
            val preferredSeasonYear = if (slot == 2) _uiState.value.team1.selectedSeason?.year else null

            teamCompareUseCase.loadTeamLeaguesAndResolve(teamIdInt, preferredLeagueId, preferredSeasonYear).collectLatest { result ->
                if (result is Result.Success) {
                    val resolved = result.data
                    _uiState.update { state ->
                        val cur = if (slot == 1) state.team1 else (state.team2 ?: ComparableTeam())
                        val updated = cur.copy(
                            leagues = resolved.leagues,
                            selectedLeague = resolved.selectedLeague,
                            selectedSeason = resolved.selectedSeason
                        )
                        if (slot == 1) state.copy(team1 = updated) else state.copy(team2 = updated)
                    }

                    val league = resolved.selectedLeague
                    val season = resolved.selectedSeason
                    if (league != null && season != null) {
                        loadStats(slot, teamIdInt, league.league?.id ?: 0, season.year ?: 0)
                    }
                }
            }
        }
    }

    fun selectLeagueSeason(slot: Int, league: Leagues.Response, season: Leagues.Response.Season) {
        val teamId = if (slot == 1) _uiState.value.team1.id else _uiState.value.team2?.id ?: ""
        val teamIdInt = teamId.toIntOrNull() ?: return

        _uiState.update { state ->
            val cur = if (slot == 1) state.team1 else (state.team2 ?: return@update state)
            val updated = cur.copy(
                selectedLeague = league,
                selectedSeason = season,
                statsResult = Result.Loading()
            )
            if (slot == 1) state.copy(team1 = updated) else state.copy(team2 = updated)
        }

        loadStats(slot, teamIdInt, league.league?.id ?: 0, season.year ?: 0)
    }

    private fun loadStats(slot: Int, teamId: Int, leagueId: Int, season: Int) {
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            teamCompareUseCase.getTeamStatsWithForm(teamId, leagueId, season).collectLatest { summary ->
                _uiState.update { state ->
                    val cur = if (slot == 1) state.team1 else (state.team2 ?: return@update state)
                    val updated = cur.copy(
                        statsResult = summary.statsResult,
                        form = summary.recentForm
                    )
                    if (slot == 1) state.copy(team1 = updated) else state.copy(team2 = updated)
                }
                recalculateComparison()
                checkAndLoadH2H()
            }
        }
    }

    private fun checkAndLoadH2H() {
        val t1 = _uiState.value.team1.id
        val t2 = _uiState.value.team2?.id ?: ""
        if (t1.isNotEmpty() && t2.isNotEmpty()) {
            viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
                teamCompareUseCase.getHeadToHeadSummary(t1, t2).collectLatest { summary ->
                    _uiState.update {
                        it.copy(
                            h2hResult = summary.h2hResult,
                            upcomingMatches = summary.upcomingMatches
                        )
                    }
                }
            }
        }
    }

    private fun recalculateComparison() {
        val t1Stats = (_uiState.value.team1.statsResult as? Result.Success)?.data?.response
        val t2Stats = (_uiState.value.team2?.statsResult as? Result.Success)?.data?.response
        val hasT2 = _uiState.value.team2 != null && _uiState.value.team2?.id?.isNotEmpty() == true

        val bundle = teamCompareUseCase.calculateComparisonBundle(t1Stats, t2Stats, hasT2)
        _uiState.update {
            it.copy(
                topStats = bundle.topStats,
                attackStats = bundle.attackStats,
                defenceStats = bundle.defenceStats,
                disciplineStats = bundle.disciplineStats
            )
        }
    }
}
