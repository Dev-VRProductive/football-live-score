package com.football.score.teams.ui.compare

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.football.common.extensions.SelectTeamForCompareRoute
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.domain.domain.FavoriteUseCase
import com.football.domain.domain.TeamCompareUseCase
import com.football.model.Team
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

data class TeamSelectUiState(
    val teams: List<Team> = emptyList(),
    val favoriteTeamIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val searchQuery: String = ""
)

sealed interface TeamSelectUiIntent {
    data class Search(val query: String) : TeamSelectUiIntent
    data class ToggleFollow(val team: Team) : TeamSelectUiIntent
}

@HiltViewModel
class TeamSelectViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val teamCompareUseCase: TeamCompareUseCase,
    private val favoriteUseCase: FavoriteUseCase
) : ViewModel() {

    val navArgs = savedStateHandle.toRoute<SelectTeamForCompareRoute>()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "Unhandled exception in TeamSelectViewModel")
        _uiState.update { it.copy(isLoading = false) }
    }

    private val _uiState = MutableStateFlow(TeamSelectUiState(isLoading = true))
    val uiState: StateFlow<TeamSelectUiState> = _uiState.asStateFlow()

    private var defaultTeams: List<Team> = emptyList()

    init {
        loadInitialTeams()
        observeFavorites()
    }

    fun onIntent(intent: TeamSelectUiIntent) {
        when (intent) {
            is TeamSelectUiIntent.Search -> onSearchQueryChange(intent.query)
            is TeamSelectUiIntent.ToggleFollow -> toggleFollow(intent.team)
        }
    }

    private fun observeFavorites() {
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            favoriteUseCase.getAllTeams().collectLatest { favList ->
                val favIds = favList.mapNotNull { it.id?.toString() }.toSet()
                _uiState.value = _uiState.value.copy(favoriteTeamIds = favIds)
            }
        }
    }

    private fun loadInitialTeams() {
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            teamCompareUseCase.getSuggestedTeams().collectLatest { result ->
                if (result is Result.Success) {
                    val filtered = result.data.filter { it.id.toStringOrEmpty() != navArgs.currentTeamId }
                    defaultTeams = filtered
                    _uiState.value = _uiState.value.copy(
                        teams = filtered,
                        isLoading = false
                    )
                } else if (result is Result.Error) {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        if (query.trim().length >= 2) {
            viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
                _uiState.value = _uiState.value.copy(isLoading = true)
                teamCompareUseCase.searchTeams(query.trim()).collectLatest { result ->
                    if (result is Result.Success) {
                        val filtered = result.data.filter { it.id.toStringOrEmpty() != navArgs.currentTeamId }
                        _uiState.value = _uiState.value.copy(
                            teams = filtered,
                            isLoading = false
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                    }
                }
            }
        } else {
            _uiState.value = _uiState.value.copy(
                teams = defaultTeams,
                isLoading = false
            )
        }
    }

    fun toggleFollow(team: Team) {
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            val isFav = _uiState.value.favoriteTeamIds.contains(team.id.toStringOrEmpty())
            if (isFav) {
                favoriteUseCase.removeTeamToFollowing(team)
            } else {
                favoriteUseCase.addTeamToFavorite(team)
            }
        }
    }
}
