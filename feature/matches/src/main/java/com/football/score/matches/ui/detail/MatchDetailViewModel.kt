package com.football.score.matches.ui.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.common.result.Result
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.StandingUseCase
import com.football.model.FixtureDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class MatchDetailViewModel @Inject constructor(
    private val matchUseCase: MatchUseCase,
    private val standingUseCase: StandingUseCase
) :
    ViewModel() {

    private var _matchDetail: MutableStateFlow<Result<FixtureDetail.Response>> =
        MutableStateFlow(Result.Loading())
    val matchDetails: Flow<Result<FixtureDetail.Response>> get() = _matchDetail

    fun loadMatchDetails(fixtureId: String) {
        viewModelScope.launch {
            matchUseCase.getFixtureDetail(
                hashMapOf(
                    "id" to fixtureId)
            ).collectLatest {
                Log.e("loadMatchDetails: ", it.toString())
                _matchDetail.emit(it)
            }
        }
    }

    fun loadMatchDetailsOnce(fixtureId: String) {
        viewModelScope.launch {
            matchUseCase.getFixtureDetailOnce(
                hashMapOf(
                    "id" to fixtureId)
            ).collectLatest {
                Log.e("loadMatchDetails: ", it.toString())
                _matchDetail.emit(it)
            }
        }
    }

    fun getTeam1() = matchUseCase.getTeam1Id()
    fun getMatchStatSum(stats: List<FixtureDetail.Response.Statistic?>?) =
        matchUseCase.getMatchStatSum(stats)

    fun getHead2Head(h2h: String) =
        matchUseCase.getHead2Head(hashMapOf("h2h" to h2h, "timezone" to ZoneId.systemDefault()))

    fun getPredictions(fixtureId: Int) = matchUseCase.getPredictions(fixtureId)

    fun getStanding(league: Int, season: Int) = standingUseCase.getStandings(
        hashMapOf(
            "league" to league,
            "season" to season,
            "timezone" to ZoneId.systemDefault()
        )
    )

}