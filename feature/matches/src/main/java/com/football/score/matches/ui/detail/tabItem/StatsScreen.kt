package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.score.matches.ui.detail.tabItem.component.BettingOddsCard
import com.football.score.matches.ui.detail.tabItem.component.StatComparisonRow
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.theme.FootballTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


@Composable
fun StatsScreen(
    modifier: Modifier = Modifier,
    fixtureId: String,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var fixtureStatsResult by remember {
        mutableStateOf<Result<List<FixtureDetail.Response.Statistic?>?>>(
            Result.Loading()
        )
    }
    matchDetailViewModel.logEvent(AnalyticsEvent.TabName.STATS)

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchDetailViewModel.loadMatchDetailsOnce()
            delay(1000)
            isRefreshing = false
        }
    }
    LaunchedEffect(Unit) {
        matchDetailViewModel.matchDetails.collectLatest {
            if (it is Result.Success) {
                fixtureStatsResult = Result.Success(it.data.statistics)
            } else if (it is Result.Loading) {
                fixtureStatsResult = Result.Loading()
            }
        }
    }


    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {

        when (fixtureStatsResult) {
            is Result.Error -> {
                StatsError(
                    throwable = (fixtureStatsResult as Result.Error).exception,
                    onRefresh = onRefresh
                )
            }

            is Result.Success -> {
                val schedule = (fixtureStatsResult as Result.Success).data
                if (schedule?.isEmpty() == true) {
                    StatsError(onRefresh = onRefresh)
                } else {
                    StatsListScreen(
                        stats = (fixtureStatsResult as Result.Success).data,
                        matchDetailViewModel = matchDetailViewModel,
                    )
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }

}

@Composable
private fun StatsError(throwable: Throwable? = Exception(), onRefresh: () -> Unit) {
    ItemError(
        type = stringResource(R.string.match),
        item = stringResource(R.string.stats),
        onRetry = onRefresh,
        throwable = throwable
    )
}

val statColor = Color("#D82617".toColorInt())

@Composable
fun StatsListScreen(
    modifier: Modifier = Modifier,
    stats: List<FixtureDetail.Response.Statistic?>?,
    matchDetailViewModel: MatchDetailViewModel
) {
    val statSumkey = matchDetailViewModel.getMatchStatSum(stats)
    val oddsResult by matchDetailViewModel.odds.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            if (oddsResult is Result.Success) {
                val odds = (oddsResult as Result.Success).data
                BettingOddsCard(odds = odds)
            }
        }

        item {
            F11Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Text(
                        stringResource(R.string.top_stats),
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    for ((resId: Int, data: Pair<Int, List<Int>>) in statSumkey) {
                        val title = stringResource(resId)
                        val total: Int = data.first
                        val values: List<Int> = data.second

                        if (values.size >= 2) {
                            val homeVal: Int = values[0]
                            val awayVal: Int = values[1]

                            val isPercentage = title.contains("%") ||
                                    resId == R.string.ball_possession ||
                                    resId == R.string.passes

                            val homeDisplay = if (isPercentage) "$homeVal%" else homeVal.toString()
                            val awayDisplay = if (isPercentage) "$awayVal%" else awayVal.toString()

                            val homeProgress = if (total > 0) homeVal.toFloat() / total else 0.5f
                            val awayProgress = if (total > 0) awayVal.toFloat() / total else 0.5f

                            StatComparisonRow(
                                title = title.replace("%", "").trim(),
                                homeValue = homeDisplay,
                                awayValue = awayDisplay,
                                homeProgress = homeProgress,
                                awayProgress = awayProgress,
                                homeColor = statColor
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Stats Loading (Light)", showBackground = true)
@Preview(name = "Stats Loading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun StatsScreenLoadingPreview() {
    FootballTheme {
        Surface {
            CommonPullToRefresh(isRefreshing = false, onRefresh = {}) {
                CircularProgressIndicator()
            }
        }
    }
}
