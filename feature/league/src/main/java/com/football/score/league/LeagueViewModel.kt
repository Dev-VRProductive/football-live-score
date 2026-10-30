package com.football.score.league

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.extensions.toStringOrEmpty
import com.football.common.network.Dispatcher
import com.football.common.network.NiaDispatchers
import com.football.common.result.Result
import com.football.domain.domain.FavoriteUseCase
import com.football.domain.domain.LeagueUseCase
import com.football.model.League
import com.football.model.ListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface LeagueUiIntent {
    data object FetchLeagues : LeagueUiIntent
    data class CheckLeagueFavorite(val leagueId: String) : LeagueUiIntent
    data class AddLeagueToFollowing(val league: League) : LeagueUiIntent
    data class RemoveLeagueFromFollowing(val league: League) : LeagueUiIntent
}

@HiltViewModel
class LeagueViewModel @Inject constructor(
    private val leagueUseCase: LeagueUseCase,
    private val followingUseCase: FavoriteUseCase,
    analyticsHelper: AnalyticsHelper,
    @param:Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "LeagueViewModel unhandled coroutine exception")
    }

    private var cachedLeagues: Pair<List<ListItem>, List<ListItem>>? = null

    private val _favoriteLeagues = MutableStateFlow<Set<String>>(emptySet())
    val favoriteLeagues: StateFlow<Set<String>> = _favoriteLeagues.asStateFlow()

    private val _followingLeagues = MutableStateFlow<List<League>>(emptyList())
    val followingLeagues: StateFlow<List<League>> = _followingLeagues.asStateFlow()

    private val _leagues =
        MutableStateFlow<Result<Pair<List<ListItem>, List<ListItem>>>>(Result.Loading())
    val leagues: StateFlow<Result<Pair<List<ListItem>, List<ListItem>>>> = _leagues

    init {
        fetchLeagues()
        observeFollowingLeagues()
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_TAB,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "leagues"))
            )
        )
    }

    private fun observeFollowingLeagues() {
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            followingUseCase.getAllLeagues().collect { leagues ->
                _favoriteLeagues.value = leagues.map { it.id.toStringOrEmpty() }.toSet()
                _followingLeagues.value = leagues
            }
        }
    }

    fun dispatch(intent: LeagueUiIntent) {
        when (intent) {
            is LeagueUiIntent.FetchLeagues -> fetchLeagues()
            is LeagueUiIntent.CheckLeagueFavorite -> checkLeagueFavorite(intent.leagueId)
            is LeagueUiIntent.AddLeagueToFollowing -> addLeagueToFollowing(intent.league)
            is LeagueUiIntent.RemoveLeagueFromFollowing -> removeLeagueFromFollowing(intent.league)
        }
    }

    fun fetchLeagues() {
        val cached = cachedLeagues
        if (cached != null) {
            _leagues.value = Result.Success(cached)
            return
        }
        viewModelScope.launch(exceptionHandler) {
            leagueUseCase.getLeaguesData().collectLatest { result ->
                if (result is Result.Success) {
                    cachedLeagues = result.data
                }
                _leagues.value = result
            }
        }
    }

    fun checkLeagueFavorite(leagueId: String) {
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            followingUseCase.isLeagueFavorite(leagueId).collectLatest { favoriteLeague ->
                val updatedFavorites = _favoriteLeagues.value.toMutableSet()
                if (favoriteLeague?.id != null) {
                    updatedFavorites.add(favoriteLeague.id.toStringOrEmpty())
                } else {
                    updatedFavorites.remove(leagueId)
                }
                _favoriteLeagues.value = updatedFavorites
            }
        }
    }

    fun addLeagueToFollowing(league: League) {
        viewModelScope.launch(ioDispatcher + exceptionHandler) {
            followingUseCase.addLeagueToFavorite(league)
            val updatedFavorites = _favoriteLeagues.value.toMutableSet().apply {
                add(league.id.toStringOrEmpty())
            }
            _favoriteLeagues.value = updatedFavorites

            val updatedFollowing = _followingLeagues.value.toMutableList().apply {
                add(league)
            }
            _followingLeagues.value = updatedFollowing
        }
    }

    fun removeLeagueFromFollowing(league: League) {
        viewModelScope.launch(exceptionHandler) {
            followingUseCase.removeLeagueToFavorite(league)
            delay(100)
            followingUseCase.getAllLeagues().collectLatest { leagues ->
                _favoriteLeagues.value = leagues.map { it.id.toStringOrEmpty() }.toSet()
                _followingLeagues.value = leagues
            }
        }
    }

    suspend fun getLeaguesAdUnit() = leagueUseCase.getLeaguesAdUnit()
}
