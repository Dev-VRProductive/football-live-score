package com.football.score.league

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.extensions.toLeague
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LeagueViewModel @Inject constructor(
    private val leagueUseCase: LeagueUseCase,
    private val followingUseCase: FavoriteUseCase,
    private val analyticsHelper: AnalyticsHelper,
    @Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    init {
        fetchLeagues()
    }

    private var cachedLeagues: Pair<List<ListItem>, List<ListItem>>? = null

    private val _favoriteLeagues = MutableStateFlow<Set<String>>(emptySet())
    val favoriteLeagues: StateFlow<Set<String>> = _favoriteLeagues.asStateFlow()
    private val _followingLeagues =
        MutableStateFlow<List<com.football.score.database.model.League>>(emptyList())
    val followingLeagues: StateFlow<List<com.football.score.database.model.League>> =
        _followingLeagues.asStateFlow()

    private val _leagues =
        MutableStateFlow<Result<Pair<List<ListItem>, List<ListItem>>>>(Result.Loading())
    val leagues: StateFlow<Result<Pair<List<ListItem>, List<ListItem>>>> = _leagues

    init {
        viewModelScope.launch(ioDispatcher) {
            followingUseCase.getAllLeagues().collect { leagues ->
                _favoriteLeagues.value = leagues.map { it.id.toStringOrEmpty() }.toSet()
                _followingLeagues.value = leagues
            }
        }

        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_TAB,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "leagues"))
            )
        )
    }

    fun fetchLeagues() {
        if (cachedLeagues != null) {
            _leagues.value = Result.Success(cachedLeagues!!)
            return
        }
        viewModelScope.launch {
            leagueUseCase.getLeaguesData().collectLatest { result ->
                if (result is Result.Success) {
                    cachedLeagues = result.data
                }
                _leagues.value = result
            }
        }
    }

    fun checkLeagueFavorite(leagueId: String) {
        viewModelScope.launch(ioDispatcher) {
            followingUseCase.isLeagueFavorite(leagueId).collectLatest { favoriteLeague ->
                val updatedFavorites = _favoriteLeagues.value.toMutableSet()
                if (favoriteLeague?.id != null) {
                    updatedFavorites.add(favoriteLeague.id.toStringOrEmpty())
                } else {
                    updatedFavorites.remove(leagueId)
                }
                _favoriteLeagues.value = updatedFavorites // ✅ Directly update value
            }
        }
    }

    fun addLeagueToFollowing(league: League) {
        viewModelScope.launch(ioDispatcher) {
            followingUseCase.addLeagueToFavorite(league)

            val updatedFavorites = _favoriteLeagues.value.toMutableSet().apply {
                add(league.id.toStringOrEmpty())
            }
            _favoriteLeagues.value = updatedFavorites // ✅ Ensure UI updates

            val updatedFollowing = _followingLeagues.value.toMutableList().apply {
                add(league.toLeague(true))
            }
            _followingLeagues.value = updatedFollowing
        }
    }

    fun removeLeagueFromFollowing(league: League) {
        viewModelScope.launch {
            followingUseCase.removeLeagueToFavorite(league)

            delay(100) // 🔥 Allow Firestore time to update before reloading

            followingUseCase.getAllLeagues().collectLatest { leagues ->
                _favoriteLeagues.value = leagues.map { it.id.toStringOrEmpty() }.toSet()
                _followingLeagues.value = leagues
            }
        }
    }


    suspend fun getLeaguesAdUnit() = leagueUseCase.getLeaguesAdUnit()
}
