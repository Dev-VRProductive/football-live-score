package com.football.score.matches.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.extensions.liveMatches
import com.football.common.result.Result
import com.football.domain.domain.MatchUseCase
import com.football.model.ListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val matchUseCase: MatchUseCase,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {
    val dates = matchUseCase.get20Dates()

    private var _isLive: MutableStateFlow<Boolean?> = MutableStateFlow(null)
    val live: StateFlow<Boolean?> get() = _isLive

    init {
        initLive()

    }

    private fun initLive() {
        viewModelScope.launch {
            _isLive.emit(false)
        }
    }

    fun toggleLive() {
        viewModelScope.launch(Dispatchers.IO) {
            if (_isLive.value == null) {
                _isLive.emit(true)
            } else {
                _isLive.emit(!_isLive.value!!)
            }
        }
    }

    fun getMatches(date: String) = matchUseCase.getFixtures(

        hashMapOf(
            "date" to date, "timezone" to ZoneId.systemDefault()
        )
    )

    fun logScreenEvent(date: String){
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "matches|${date}"))
            )
        )
    }

    fun logErrorReportEvent(date: String){
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.ERROR_REPORT,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "matches|${date}"))
            )
        )
    }
    fun getMatches(date: String, isLive: Boolean): Flow<Result<List<ListItem>>> {
        val hashMap: HashMap<String, Any> = hashMapOf(
            "date" to date, "timezone" to ZoneId.systemDefault()
        )
        if (isLive) {
            hashMap["status"] = liveMatches()
        }
        return matchUseCase.getFixtures(
            hashMap
        )
    }


}