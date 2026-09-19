package com.football.score.app.widget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.common.extensions.liveMatches
import com.football.common.result.Result
import com.football.domain.domain.MatchUseCase
import com.football.model.FixtureQuery
import com.football.model.Fixtures
import com.football.model.LeagueResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

/**
 * Backs [WidgetConfigureActivity] — the picker shown when a widget is added straight from the
 * system's own "Widgets" tray, which (unlike the in-app pin flow) never tells the app which
 * match to show. Live matches first, since that's what a home-screen score widget is for;
 * falling back to today's full schedule keeps the picker non-empty when nothing is live.
 */
@HiltViewModel
class WidgetConfigureViewModel @Inject constructor(
    private val matchUseCase: MatchUseCase
) : ViewModel() {

    private val _matches = MutableStateFlow<Result<List<Fixtures.Response>>>(Result.Loading())
    val matches = _matches.asStateFlow()

    init {
        loadMatches()
    }

    fun loadMatches() {
        viewModelScope.launch {
            _matches.value = Result.Loading()
            val today = java.time.LocalDate.now().toString()
            val timezone = ZoneId.systemDefault().toString()

            val liveQuery = FixtureQuery(date = today, timezone = timezone, status = liveMatches())
            val liveResult = matchUseCase.getFixtures(liveQuery).first { it !is Result.Loading }
            val liveFixtures = (liveResult as? Result.Success)?.data?.flattenFixtures().orEmpty()

            if (liveFixtures.isNotEmpty()) {
                _matches.value = Result.Success(liveFixtures)
                return@launch
            }

            // No live matches right now (or the live query itself failed) — fall back to
            // today's full schedule so the picker isn't left empty.
            val scheduleResult =
                matchUseCase.getFixtures(FixtureQuery(date = today, timezone = timezone))
                    .first { it !is Result.Loading }
            _matches.value = when (scheduleResult) {
                is Result.Success -> Result.Success(scheduleResult.data.flattenFixtures())
                is Result.Error -> scheduleResult
                is Result.Loading -> Result.Loading()
            }
        }
    }

    private fun List<com.football.model.ListItem>.flattenFixtures(): List<Fixtures.Response> =
        filterIsInstance<LeagueResponse>().flatMap { it.leagueFixtures ?: emptyList() }
}
