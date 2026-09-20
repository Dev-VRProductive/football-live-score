package com.football.score.matches.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.extensions.liveMatches
import com.football.common.network.Dispatcher
import com.football.common.network.NiaDispatchers
import com.football.common.result.Result
import com.football.domain.domain.FavoriteUseCase
import com.football.domain.domain.MatchUseCase
import com.football.model.FixtureQuery
import com.football.model.Fixtures
import com.football.model.LeagueHeader
import com.football.model.LeagueResponse
import com.football.model.ListItem
import com.football.ui.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val matchUseCase: MatchUseCase,
    private val favoriteUseCase: FavoriteUseCase,
    private val analyticsHelper: AnalyticsHelper,
    @param:Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    @param:Dispatcher(NiaDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private var _isLive: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val live: Flow<Boolean> get() = _isLive

    // Independent of whatever the LIVE toggle/date tab is currently showing, so the count on the
    // LIVE button itself stays stable instead of flipping between toggle states — each toggle
    // state's own fixtures?status=... query can land on a different upstream cache snapshot (seen
    // elsewhere in this app's API), which would otherwise make the same button show a different
    // count depending on whether the user had already tapped it.
    private val _liveMatchCount = MutableStateFlow(0)
    val liveMatchCount: Flow<Int> get() = _liveMatchCount

    fun refreshLiveMatchCount(date: String) {
        viewModelScope.launch {
            matchUseCase.getFixtures(
                FixtureQuery(date = date, timezone = ZoneId.systemDefault().toString(), status = liveMatches())
            ).collectLatest { result ->
                if (result is Result.Success) {
                    _liveMatchCount.value = result.data
                        .filterIsInstance<LeagueResponse>()
                        .sumOf { it.leagueFixtures?.size ?: 0 }
                }
            }
        }
    }

    // "By time" view mode — flattens the date-grouped-by-league list into one chronological
    // list across all leagues, matching FotMob's "By time" toggle in its overflow menu.
    private val _sortByTime = MutableStateFlow(false)
    val sortByTime: Flow<Boolean> get() = _sortByTime
    fun toggleSortByTime() {
        _sortByTime.value = !_sortByTime.value
    }

    // Collapse-all/expand-all are one-shot commands, not persistent state — each emission is a
    // fresh "do this now" signal (with a counter so repeating the same command twice in a row
    // still re-fires), observed by FixtureItems via LaunchedEffect and applied to its own
    // per-fixtures-list collapsed-state.
    private val _leagueExpansionCommand = MutableStateFlow<LeagueExpansionCommand?>(null)
    val leagueExpansionCommand: Flow<LeagueExpansionCommand?> get() = _leagueExpansionCommand
    fun collapseAllLeagues() {
        _leagueExpansionCommand.value =
            LeagueExpansionCommand(LeagueExpansionCommand.Type.COLLAPSE_ALL)
    }

    fun expandAllLeagues() {
        _leagueExpansionCommand.value =
            LeagueExpansionCommand(LeagueExpansionCommand.Type.EXPAND_ALL)
    }

    data class LeagueExpansionCommand(val type: Type, val id: Long = System.nanoTime()) {
        enum class Type { COLLAPSE_ALL, EXPAND_ALL }
    }

    // Backs the "Following" section pinned above the date-grouped matches list — a reactive
    // set of followed team ids so that list re-filters itself the moment a team is
    // followed/unfollowed elsewhere in the app, without this screen needing to know about it.
    private val _followedTeamIds = MutableStateFlow<Set<Int>>(emptySet())
    val followedTeamIds: Flow<Set<Int>> get() = _followedTeamIds

    init {
        viewModelScope.launch {
            favoriteUseCase.getAllTeams().collectLatest { teams ->
                _followedTeamIds.value = teams.mapNotNull { it.id }.toSet()
            }
        }
    }

    // Not a data cache (the repository owns that) — just a marker of which (date, isLive)
    // queries have resolved at least once, so the pager can decide whether it's cheap to
    // eagerly pre-load an adjacent, not-yet-visible tab.
    private val fetchedQueryKeys = ConcurrentHashMap.newKeySet<String>()

    fun hasFetchedBefore(date: String, isLive: Boolean): Boolean =
        fetchedQueryKeys.contains(fetchedQueryKey(date, isLive))

    private fun fetchedQueryKey(date: String, isLive: Boolean) = "$date-$isLive"

    fun toggleLive() {
        _isLive.value = !_isLive.value
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.COMMON_ACTION,
                listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        AnalyticsEvent.Action.LIVE
                    )
                )
            )
        )

    }

    suspend fun getAdListing() = matchUseCase.getListingAdUnit()
    suspend fun getDetailAdListing() = matchUseCase.getDetailAdUnit()


    fun logScreenEvent(date: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_TAB,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "matches|${date}"))
            )
        )
    }

    fun logErrorReportEvent(date: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.ERROR_REPORT,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "matches|${date}"))
            )
        )
    }

    // Freshness/TTL and offline fallback are owned entirely by MatchRepositoryImp's Room-backed
    // cache now — this ViewModel no longer keeps its own second, uncoordinated cache of the
    // same data (it used to, with a different TTL and a different cache key scheme than the
    // repository's, which could each serve a different answer for the same query).
    fun getMatches(date: String, isLive: Boolean): Flow<Result<List<ListItem>>> = channelFlow {
        val status = if (isLive) liveMatches() else null
        val query = FixtureQuery(
            date = date,
            timezone = ZoneId.systemDefault().toString(),
            status = status
        )

        matchUseCase.getFixtures(query).collectLatest { result ->
            if (result is Result.Success) {
                // Moving heavy mapping to Default as it is CPU bound
                val flattenedList = withContext(defaultDispatcher) {
                    mapToFlattenedList(result.data)
                }
                fetchedQueryKeys.add(fetchedQueryKey(date, isLive))
                send(Result.Success(flattenedList))
            } else {
                send(result)
            }
        }
    }.flowOn(ioDispatcher)


    fun getMatchesWithPullToRefresh(date: String, isLive: Boolean): Flow<Result<List<ListItem>>> =
        channelFlow {
            val status = if (isLive) liveMatches() else null
            val query = FixtureQuery(
                date = date,
                timezone = ZoneId.systemDefault().toString(),
                status = status
            )
            matchUseCase.getFixtures(query).collectLatest { result ->
                if (result is Result.Success) {
                    val flattenedList = withContext(defaultDispatcher) {
                        mapToFlattenedList(result.data)
                    }
                    fetchedQueryKeys.add(fetchedQueryKey(date, isLive))
                    send(Result.Success(flattenedList))
                } else {
                    send(result)
                }
            }
        }.flowOn(ioDispatcher)

    // internal (rather than private) so it's directly unit-testable from this module's test
    // source set without needing to fake the whole MatchUseCase graph just to reach it.
    internal fun mapToFlattenedList(data: List<ListItem>): List<ListItem> {
        return data.flatMap { item ->
            if (item is LeagueResponse) {
                val header = LeagueHeader(
                    league = item.league,
                    matchCount = item.leagueFixtures?.size ?: 0
                )
                val matches = item.leagueFixtures?.map { it.toUiModel() } ?: emptyList()
                listOf(header) + matches
            } else if (item is Fixtures.Response) {
                listOf(item.toUiModel())
            } else {
                listOf(item)
            }
        }
    }

    fun logEventForEnableNotifications() {
        viewModelScope.launch {
            // Using firstOrNull() ensures we only check the state once per trigger,
            // avoiding long-running collectors that could leak or waste CPU cycles.
            val alreadyTriggered = matchUseCase.isNotificationEventTriggered().firstOrNull() ?: true
            if (!alreadyTriggered) {
                analyticsHelper.logEvent(
                    AnalyticsEvent(
                        AnalyticsEvent.Types.ENABLE_NOTIFICATIONS,
                        listOf()
                    )
                )
                matchUseCase.notificationEventTriggered()
            }
        }
    }


}