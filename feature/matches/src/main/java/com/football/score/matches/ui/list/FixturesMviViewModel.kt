package com.football.score.matches.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsHelper
import com.football.domain.domain.GetPaginatedFixturesUseCase
import com.football.model.FixtureQuery
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber
import java.time.ZoneId
import javax.inject.Inject

/**
 * Production MVI ViewModel blueprint demonstrating Google's Modern Android Development standards:
 * - Unidirectional Data Flow (UDF) with single immutable [StateFlow] exposing [FixturesUiState]
 * - Action consumption strictly via sealed [FixturesUiIntent]
 * - Paging 3 stream cached in [viewModelScope]
 * - CoroutineExceptionHandler for structured error capture
 * - Zero Android Context or Activity references
 */
@HiltViewModel
class FixturesMviViewModel @Inject constructor(
    private val getPaginatedFixturesUseCase: GetPaginatedFixturesUseCase,
    private val analyticsHelper: AnalyticsHelper,
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "Unhandled exception in FixturesMviViewModel")
        _uiState.update { FixturesUiState.Error(throwable.message ?: "An unexpected error occurred.") }
    }

    private val _uiState = MutableStateFlow<FixturesUiState>(FixturesUiState.Loading)
    val uiState: StateFlow<FixturesUiState> = _uiState.asStateFlow()

    init {
        loadFixtures()
    }

    fun onIntent(intent: FixturesUiIntent) {
        when (intent) {
            is FixturesUiIntent.Refresh -> loadFixtures()
            is FixturesUiIntent.SelectLeague -> selectLeague(intent.leagueId)
            is FixturesUiIntent.MessageShown -> clearUserMessage()
            is FixturesUiIntent.FixtureCardClicked -> logFixtureCardClicked(intent)
        }
    }

    private fun logFixtureCardClicked(intent: FixturesUiIntent.FixtureCardClicked) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.FIXTURE_CARD_CLICKED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.FIXTURE_ID, intent.fixtureId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.HOME_TEAM, intent.homeTeam),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.AWAY_TEAM, intent.awayTeam),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.LEAGUE_NAME, intent.leagueName),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.MATCH_STATUS, intent.matchStatus),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.SOURCE_SCREEN, intent.sourceScreen),
                )
            )
        )
    }

    private fun loadFixtures(leagueId: String? = null) {
        val query = FixtureQuery(
            timezone = ZoneId.systemDefault().toString(),
            leagueId = leagueId?.toIntOrNull()
        )
        val pagedFlow = getPaginatedFixturesUseCase(query).cachedIn(viewModelScope)

        _uiState.update {
            FixturesUiState.Success(
                pagingData = pagedFlow,
                selectedLeagueId = leagueId
            )
        }
    }

    private fun selectLeague(leagueId: String) {
        loadFixtures(leagueId)
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.COMMON_ACTION,
                extras = listOf(
                    AnalyticsEvent.Param(
                        key = AnalyticsEvent.ParamKeys.ACTION,
                        value = "select_league_$leagueId"
                    )
                )
            )
        )
    }

    private fun clearUserMessage() {
        _uiState.update { current ->
            if (current is FixturesUiState.Success) {
                current.copy(userMessage = null)
            } else {
                current
            }
        }
    }
}
