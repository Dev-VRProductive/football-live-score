package com.football.score.matches.ui.detail

import android.util.Log
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.common.extensions.shouldNotPollFixture
import com.football.common.result.Result
import com.football.data.Param
import com.football.data.util.MatchItem
import com.football.domain.domain.MatchUseCase
import com.football.domain.domain.StandingUseCase
import com.football.model.FixtureDetail
import com.football.model.FixtureEvents
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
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
    private var pollingJob: Job? = null

    private var _matchDetail: MutableStateFlow<Result<FixtureDetail.Response>> =
        MutableStateFlow(Result.Loading())
    val matchDetails: Flow<Result<FixtureDetail.Response>> get() = _matchDetail

    private var _tabs: MutableStateFlow<List<MatchItem>> = MutableStateFlow(arrayListOf())
    val tabs: Flow<List<MatchItem>> get() = _tabs


    fun loadMatchDetails(fixtureId: String) {
        // Ensure no duplicate jobs
        if (pollingJob == null || pollingJob?.isActive == false) {
            pollingJob = viewModelScope.launch {
                matchUseCase.getFixtureDetail(
                    hashMapOf(
                        Param.ID to fixtureId
                    )
                ).collectLatest {
                    Log.e("loadMatchDetails: ", it.toString())
                    when(it){
                        is Result.Error -> {

                        }
                        is Result.Loading -> {

                        }
                        is Result.Success -> {
                            _tabs.emit(matchUseCase.getTabsToBeActive(it.data))
                            _matchDetail.emit(it)
                            if (it.data.fixture?.status?.short?.shouldNotPollFixture() == true){
                                stopPolling()
                            }
                        }
                    }
                }
            }
        }
    }

    // Stop polling API
    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    fun loadMatchDetailsOnce(fixtureId: String) {
        viewModelScope.launch {
            matchUseCase.getFixtureDetailOnce(
                hashMapOf(
                    Param.ID to fixtureId
                )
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
        matchUseCase.getHead2Head(hashMapOf("h2h" to h2h))

    fun getPredictions(fixtureId: String) = matchUseCase.getPredictions(fixtureId)

    fun getStanding(league: Int, season: Int) = standingUseCase.getStandings(
        hashMapOf(
            Param.LEAGUE to league,
            Param.SEASON to season
        )
    )

}