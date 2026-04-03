package com.football.score.matches.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.Utils
import com.football.common.extensions.liveMatches
import com.football.common.result.Result
import com.football.domain.domain.MatchUseCase
import com.football.model.FixtureQuery
import com.football.model.Fixtures
import com.football.model.LeagueHeader
import com.football.model.LeagueResponse
import com.football.model.ListItem
import com.football.score.matches.ui.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val matchUseCase: MatchUseCase,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {

    private var _isLive: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val live: Flow<Boolean> get() = _isLive

    private val matchCache = ConcurrentHashMap<String, List<ListItem>>()

    fun getCacheMatches(date: String, isLive: Boolean): List<ListItem>? {
        val cacheKey = if (Utils.isTodayDate(date)) {
            "$date-$isLive" // Include live status only for today's matches
        } else {
            date // Use only date for other matches
        }

        Timber.d("GetCache: $cacheKey")
        return matchCache[cacheKey]
    }

    fun addCacheMatches(date: String, items: List<ListItem>, isLive: Boolean) {
        val cacheKey = if (Utils.isTodayDate(date)) {
            "$date-$isLive" // Ensure key consistency
        } else {
            date
        }
        matchCache[cacheKey] = items
    }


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

    fun getMatches(date: String, isLive: Boolean): Flow<Result<List<ListItem>>> = channelFlow {
        // Try to emit cached data first
        getCacheMatches(date, isLive)?.let {
            send(Result.Success(it))
            // If it's not today, we trust the cache and stop here
            if (!Utils.isTodayDate(date)) {
                return@channelFlow
            }
        }

        val status = if (isLive) liveMatches() else null
        
        val query = FixtureQuery(
            date = date,
            timezone = ZoneId.systemDefault().toString(),
            status = status
        )

        matchUseCase.getFixtures(query).collectLatest { result ->
            if (result is Result.Success) {
                // Moving heavy mapping to Default as it is CPU bound
                val flattenedList = withContext(Dispatchers.Default) {
                    mapToFlattenedList(result.data)
                }
                addCacheMatches(date, flattenedList, isLive)
                send(Result.Success(flattenedList))
            } else {
                send(result)
            }
        }
    }.flowOn(Dispatchers.IO)


    fun getMatchesWithPullToRefresh(date: String, isLive: Boolean): Flow<Result<List<ListItem>>> = channelFlow {
        val status = if (isLive) liveMatches() else null
        val query = FixtureQuery(
            date = date,
            timezone = ZoneId.systemDefault().toString(),
            status = status
        )
        matchUseCase.getFixtures(query).collectLatest { result ->
            if (result is Result.Success) {
                val flattenedList = withContext(Dispatchers.Default) {
                    mapToFlattenedList(result.data)
                }
                addCacheMatches(date, flattenedList, isLive)
                send(Result.Success(flattenedList))
            } else {
                send(result)
            }
        }
    }.flowOn(Dispatchers.IO)

    private fun mapToFlattenedList(data: List<ListItem>): List<ListItem> {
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