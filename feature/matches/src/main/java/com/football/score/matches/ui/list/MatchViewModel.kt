package com.football.score.matches.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.Utils
import com.football.common.extensions.liveMatches
import com.football.common.result.Result
import com.football.data.Param
import com.football.data.Param.STATUS
import com.football.domain.domain.MatchUseCase
import com.football.model.ListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val matchUseCase: MatchUseCase,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {

    private var _isLive: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val live: Flow<Boolean> get() = _isLive

    private val matchCache = mutableMapOf<String, List<ListItem>>()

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

        viewModelScope.launch(Dispatchers.IO) {
            Timber.d("AddCache: $cacheKey")
            matchCache[cacheKey] = items
        }
    }


    fun toggleLive() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLive.emit(!_isLive.value)
        }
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
        if (!Utils.isTodayDate(date)) {
            getCacheMatches(date, isLive)?.let {
                send(Result.Success(it)) // ✅ Return cached data if available
                return@channelFlow
            }
        }

        val hashMap: HashMap<String, Any> = hashMapOf(
            Param.DATE to date,
            Param.TIMEZONE to ZoneId.systemDefault()
        )

        if (isLive) {
            hashMap[STATUS] = liveMatches()
        }

        matchUseCase.getFixtures(hashMap).collectLatest { result ->
            if (result is Result.Success) {
                addCacheMatches(date, result.data, isLive) // ✅ Store fetched data in cache
            }
            send(result) // ✅ Emit the API result
        }
    }.flowOn(Dispatchers.IO)

    fun getMatchesWithPullToRefresh(date: String, isLive: Boolean): Flow<Result<List<ListItem>>> {
        val hashMap: HashMap<String, Any> = hashMapOf(
            Param.DATE to date, Param.TIMEZONE to ZoneId.systemDefault()
        )
        if (isLive) {
            hashMap[STATUS] = liveMatches()
        }
        return matchUseCase.getFixtures(
            hashMap
        )
    }

    fun logEventForEnableNotifications() {

        viewModelScope.launch(Dispatchers.IO) {
            matchUseCase.isNotificationEventTriggered().collectLatest {
                if (!it){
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


}