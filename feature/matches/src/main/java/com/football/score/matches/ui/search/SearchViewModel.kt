package com.football.score.matches.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SEARCH_TYPE
import com.football.analytics.AnalyticsHelper
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.domain.domain.SearchUseCase
import com.football.model.FixtureQuery
import com.football.model.Fixtures
import com.football.model.ListItem
import com.football.model.Player
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.ZoneId
import javax.inject.Inject

sealed interface SearchUiIntent {
    data class SearchLeague(val query: String) : SearchUiIntent
    data class SearchTeam(val query: String) : SearchUiIntent
    data class SearchPlayer(val query: String) : SearchUiIntent
    data class SearchInMatches(val query: String) : SearchUiIntent
    data class LoadMatchesForDate(val date: String) : SearchUiIntent
    data class UpdateDate(val date: String) : SearchUiIntent
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val searchUseCase: SearchUseCase,
    private val analyticsHelper: AnalyticsHelper,
    private val analyticsManager: com.football.analytics.AnalyticsManager = com.football.analytics.AnalyticsManager(analyticsHelper),
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "SearchViewModel unhandled coroutine exception")
        _items.value = Result.Error(Exception(throwable.message ?: "An unexpected error occurred"))
    }

    private val _items = MutableStateFlow<Result<List<ListItem?>>>(Result.Loading())
    val items: Flow<Result<List<ListItem?>>> get() = _items

    private var matchItems: List<Fixtures.Response> = emptyList()

    private val _selectedDate = MutableStateFlow(savedStateHandle.get<String>("date") ?: "")
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private var searchType: String = ""

    private val _trendingPlayers = MutableStateFlow<List<Player>>(emptyList())
    val trendingPlayers: StateFlow<List<Player>> = _trendingPlayers.asStateFlow()

    init {
        loadTrendingPlayers()
    }

    private fun loadTrendingPlayers() {
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            searchUseCase.getSuggestedPlayers().collectLatest { result ->
                if (result is Result.Success) {
                    _trendingPlayers.value = result.data
                }
            }
        }
    }

    fun dispatch(intent: SearchUiIntent) {
        when (intent) {
            is SearchUiIntent.SearchLeague -> searchLeague(intent.query)
            is SearchUiIntent.SearchTeam -> searchTeam(intent.query)
            is SearchUiIntent.SearchPlayer -> searchPlayer(intent.query)
            is SearchUiIntent.SearchInMatches -> searchInMatch(intent.query)
            is SearchUiIntent.LoadMatchesForDate -> getMatchForToday(intent.date)
            is SearchUiIntent.UpdateDate -> updateDate(intent.date)
        }
    }

    fun searchLeague(league: String) {
        trackSearchType(SearchType.Leagues.name, "leagues")
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            searchUseCase.searchLeagues(league).collectLatest { result ->
                _items.value = result
                if (result is Result.Success) {
                    logSearchExecuted(league, result.data.size)
                }
            }
        }
    }

    fun searchTeam(team: String) {
        trackSearchType(SearchType.Teams.name, "teams")
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            searchUseCase.searchTeams(team).collectLatest { result ->
                _items.value = result
                if (result is Result.Success) {
                    logSearchExecuted(team, result.data.size)
                }
            }
        }
    }

    fun searchPlayer(player: String) {
        trackSearchType(SearchType.Players.name, "players")
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            searchUseCase.searchPlayers(player).collectLatest { result ->
                _items.value = result
                if (result is Result.Success) {
                    logSearchExecuted(player, result.data.size)
                }
            }
        }
    }

    fun getMatchForToday(date: String) {
        trackSearchType(SearchType.Matches.name, "matches")
        val query = FixtureQuery(date = date, timezone = ZoneId.systemDefault().toString())
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            searchUseCase.getMatchesByDate(query).collectLatest { result ->
                when (result) {
                    is Result.Success -> {
                        matchItems = result.data
                        _items.value = Result.Success(result.data)
                    }
                    is Result.Error -> _items.value = Result.Error(result.exception)
                    is Result.Loading -> _items.value = Result.Loading()
                }
            }
        }
    }

    fun searchInMatch(query: String) {
        val filtered = searchUseCase.filterMatches(matchItems, query)
        _items.value = Result.Success(filtered)
        logSearchExecuted(query, filtered.size)
    }

    fun logSearchExecuted(query: String, resultsCount: Int) {
        analyticsManager.trackSearchExecuted(searchQuery = query, resultsCount = resultsCount)
    }

    fun logSearchResultClicked(query: String, resultType: String, resultId: String, position: Int) {
        analyticsManager.trackSearchResultClicked(
            searchQuery = query,
            resultType = resultType,
            resultId = resultId,
            position = position
        )
    }

    fun updateDate(newDate: String?) {
        val cleanDate = newDate.toStringOrEmpty()
        _selectedDate.value = cleanDate
        savedStateHandle["date"] = cleanDate
    }

    fun getType(type: String, chipItems: List<String>): String {
        return when (type) {
            "Teams" -> chipItems.first()
            "Leagues" -> chipItems[1]
            "Players" -> chipItems[2]
            else -> chipItems[3]
        }
    }

    private fun trackSearchType(type: String, analyticsValue: String) {
        if (searchType != type) {
            analyticsHelper.logEvent(
                AnalyticsEvent(
                    AnalyticsEvent.Types.SEARCH_TYPE,
                    listOf(AnalyticsEvent.Param(key = SEARCH_TYPE, analyticsValue))
                )
            )
            searchType = type
        }
    }

    enum class SearchType {
        Teams,
        Leagues,
        Players,
        Matches
    }
}
