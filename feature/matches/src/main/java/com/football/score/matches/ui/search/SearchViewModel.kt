package com.football.score.matches.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SEARCH_TYPE
import com.football.analytics.AnalyticsHelper
import com.football.common.extensions.SearchRoute
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.PlayerUseCase
import com.football.domain.domain.TeamUseCase
import com.football.model.FixtureQuery
import com.football.model.Fixtures
import com.football.model.Leagues
import com.football.model.ListItem
import com.football.model.Player
import com.football.model.PlayerQuery
import com.football.model.TeamQuery
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    val savedStateHandle: SavedStateHandle,
    private val leagueUseCase: LeagueUseCase,
    private val teamUseCase: TeamUseCase,
    private val playerUseCase: PlayerUseCase,
    private val matchUseCase: MatchUseCase,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {
    private var _items = MutableStateFlow<Result<List<ListItem?>>>(Result.Loading())
    val items: Flow<Result<List<ListItem?>>> get() = _items
    private var matchItems: ArrayList<Fixtures.Response?> = arrayListOf()
    private val _selectedDate = MutableStateFlow(savedStateHandle.get<String>("date") ?: "")
    val selectedDate: StateFlow<String> = _selectedDate
    private var searchType: String = ""

    val search = savedStateHandle.toRoute<SearchRoute>()

    // Backs the "trending" chip row shown on the empty Players search state — reuses the
    // same suggested-players source the onboarding flow already uses, rather than a
    // search-specific "popular" endpoint the API doesn't have.
    private val _trendingPlayers = MutableStateFlow<List<Player>>(emptyList())
    val trendingPlayers: StateFlow<List<Player>> = _trendingPlayers

    init {
        viewModelScope.launch(Dispatchers.IO) {
            playerUseCase.getSuggestedPlayers().collectLatest { result ->
                if (result is Result.Success) {
                    _trendingPlayers.value = result.data.players.filterNotNull()
                }
            }
        }
    }

    private var cachedLeagues: Pair<List<ListItem>, List<ListItem>>? = null
    fun searchLeague(league: String) {

        viewModelScope.launch(Dispatchers.IO) {
            if (searchType != SearchType.Leagues.name) {

                analyticsHelper.logEvent(
                    AnalyticsEvent(
                        AnalyticsEvent.Types.SEARCH_TYPE,
                        listOf(AnalyticsEvent.Param(key = SEARCH_TYPE, "leagues"))
                    )
                )
                searchType = SearchType.Leagues.name
            }
            if (cachedLeagues != null) {
                cachedLeagues?.second?.filter {
                    it is Leagues.Response && (it.league?.name?.contains(
                        league,
                        true
                    ) == true || it.country?.name?.contains(
                        league,
                        true
                    ) == true)
                }?.let {
                    _items.value = Result.Success(it)
                }
            } else {
                leagueUseCase.getLeaguesData().collectLatest { result ->
                    if (result is Result.Success) {
                        cachedLeagues = result.data
                        cachedLeagues?.second?.filter {
                            it is Leagues.Response && (it.league?.name?.contains(
                                league,
                                true
                            ) == true || it.country?.name?.contains(
                                league,
                                true
                            ) == true)
                        }?.let {
                            _items.value = Result.Success(it)
                        }

                    }
                }
            }


        }

    }

    fun searchTeam(team: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (searchType != SearchType.Leagues.name) {

                analyticsHelper.logEvent(
                    AnalyticsEvent(
                        AnalyticsEvent.Types.SEARCH_TYPE,
                        listOf(AnalyticsEvent.Param(key = SEARCH_TYPE, "teams"))
                    )
                )
                searchType = SearchType.Teams.name

            }
            if (team.isNotEmpty() && team.length > 3) {
                teamUseCase.getTeams(TeamQuery(search = team)).collectLatest {
                    when (it) {
                        is Result.Success -> {
                            val response = it.data.response
                            if (response.isEmpty() == true) {
                                _items.emit(Result.Error(Exception("No Data found")))

                            } else {
                                _items.emit(Result.Success(response))
                            }

                        }

                        is Result.Error -> {
                            _items.emit(Result.Error(it.exception))
                        }

                        is Result.Loading -> {
                            _items.emit(Result.Loading())

                        }
                    }
                }
            } else {
                _items.emit(Result.Success(emptyList()))

            }

        }

    }

    fun searchPlayer(player: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (searchType != SearchType.Players.name) {

                analyticsHelper.logEvent(
                    AnalyticsEvent(
                        AnalyticsEvent.Types.SEARCH_TYPE,
                        listOf(AnalyticsEvent.Param(key = SEARCH_TYPE, "players"))
                    )
                )
                searchType = SearchType.Players.name

            }
            if (player.isNotEmpty() && player.length > 3) {

                playerUseCase.getProfile(PlayerQuery(search = player)).collectLatest {
                    when (it) {
                        is Result.Success -> {
                            val response = it.data.response
                            if (response?.isEmpty() == true) {
                                _items.emit(Result.Error(Exception("No Data found")))

                            } else {
                                _items.emit(Result.Success(response!!))
                            }

                        }

                        is Result.Error -> {
                            _items.emit(Result.Error(it.exception))
                        }

                        is Result.Loading -> {
                            _items.emit(Result.Loading())

                        }
                    }
                }
            } else {
                _items.emit(Result.Success(emptyList()))
                //  _error.emit(false)
            }

        }

    }

    fun getType(type: String, chipItems: List<String>): String {
        return when (type) {
            "Teams" -> chipItems.first()
            "Leagues" -> chipItems[1]
            "Players" -> chipItems[2]
            else -> chipItems[3]
        }
    }

    fun getMatchForToday(date: String) {
        val query = FixtureQuery(date = date, timezone = ZoneId.systemDefault().toString())

        viewModelScope.launch(Dispatchers.IO) {
            if (searchType != SearchType.Matches.name) {

                analyticsHelper.logEvent(
                    AnalyticsEvent(
                        AnalyticsEvent.Types.SEARCH_TYPE,
                        listOf(AnalyticsEvent.Param(key = SEARCH_TYPE, "matches"))
                    )
                )
                searchType = SearchType.Matches.name

            }
            _items.emit(Result.Loading())
            matchUseCase.getSearchMatches(
                query
            ).collectLatest {
                when (it) {
                    is Result.Error -> {
                        _items.emit(Result.Error(it.exception))
                    }

                    is Result.Loading<*> -> {
                    }

                    is Result.Success<*> -> {
                        _items.emit(it as Result<List<ListItem?>>)

                        val ii = it as Result.Success<List<ListItem>>
                        matchItems.clear()
                        ii.data.map {
                            if (it is Fixtures.Response) {
                                matchItems.add(it)
                            }
                        }


                    }
                }
            }
        }
    }

    fun searchInMatch(query: String) {
        val normalizedQuery = query.trim().lowercase()

        val items = matchItems.filterNotNull().filter { item ->
            val leagueName = item.league?.name.orEmpty().lowercase()
            val homeTeam = item.teams?.home?.name.orEmpty().lowercase()
            val awayTeam = item.teams?.away?.name.orEmpty().lowercase()
            val country = item.league?.country.orEmpty().lowercase()

            leagueName.contains(normalizedQuery) ||
                    homeTeam.contains(normalizedQuery) ||
                    awayTeam.contains(normalizedQuery) ||
                    country.contains(normalizedQuery)
        }
        viewModelScope.launch {
            _items.emit(Result.Success(items))
        }
    }

    fun updateDate(newDate: String?) {
        _selectedDate.value = newDate.toStringOrEmpty()
        savedStateHandle["date"] = newDate
    }

    enum class SearchType {
        Teams,
        Leagues,
        Players,
        Matches
    }
}
