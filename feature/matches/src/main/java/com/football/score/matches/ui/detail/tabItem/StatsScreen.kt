package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.score.matches.ui.detail.tabItem.component.BettingOddsCard
import com.football.score.matches.ui.detail.tabItem.component.StatComparisonRow
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.theme.FootballTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


import com.football.score.matches.ui.detail.MatchDetailUiIntent

@Composable
fun StatsScreen(
    modifier: Modifier = Modifier,
    fixtureId: String,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val matchDetailsResult by matchDetailViewModel.matchDetails.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        // Fire the screen-view event once per tab visit, not on every recomposition
        // (odds loading / pull-to-refresh / stats updates all recompose this screen).
        matchDetailViewModel.logEvent(AnalyticsEvent.TabName.STATS)
    }

    LaunchedEffect(matchDetailsResult) {
        val successData = (matchDetailsResult as? Result.Success)?.data
        val statsList = successData?.statistics
        if (statsList != null && statsList.size >= 2) {
            val homeXg = statsList.getOrNull(0)?.statistics?.find {
                it?.type.equals("expected_goals", ignoreCase = true) || it?.type.equals("Expected Goals", ignoreCase = true)
            }?.value?.toDoubleOrNull() ?: 0.0
            val awayXg = statsList.getOrNull(1)?.statistics?.find {
                it?.type.equals("expected_goals", ignoreCase = true) || it?.type.equals("Expected Goals", ignoreCase = true)
            }?.value?.toDoubleOrNull() ?: 0.0
            if (homeXg > 0.0 || awayXg > 0.0) {
                matchDetailViewModel.onIntent(MatchDetailUiIntent.LogXgStatsViewed(homeXg, awayXg))
            }
        }
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchDetailViewModel.loadMatchDetailsOnce()
            delay(1000)
            isRefreshing = false
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (val result = matchDetailsResult) {
            is Result.Error -> {
                StatsError(
                    throwable = result.exception,
                    onRefresh = onRefresh
                )
            }

            is Result.Success -> {
                val statistics = result.data.statistics
                val events = result.data.events
                if (statistics?.isEmpty() == true) {
                    StatsError(onRefresh = onRefresh)
                } else {
                    StatsListScreen(
                        stats = statistics,
                        events = events,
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
    events: List<FixtureDetail.Response.Event?>?,
    matchDetailViewModel: MatchDetailViewModel
) {
    val statSumkey = remember(stats) { matchDetailViewModel.getMatchStatSum(stats) }
    val oddsResult by matchDetailViewModel.odds.collectAsStateWithLifecycle()

    val homeTeamName = matchDetailViewModel.matchDetail.team1Name
    val awayTeamName = matchDetailViewModel.matchDetail.team2Name
    val fixtureId = matchDetailViewModel.matchDetail.matchId

    val homePossession = statSumkey[R.string.ball_possession]?.second?.getOrNull(0) ?: 50
    val awayPossession = statSumkey[R.string.ball_possession]?.second?.getOrNull(1) ?: 50

    val homeShotsOn = statSumkey[R.string.shots_on_goal]?.second?.getOrNull(0) ?: 0
    val awayShotsOn = statSumkey[R.string.shots_on_goal]?.second?.getOrNull(1) ?: 0

    val homeCorners = statSumkey[R.string.corner_kicks]?.second?.getOrNull(0) ?: 0
    val awayCorners = statSumkey[R.string.corner_kicks]?.second?.getOrNull(1) ?: 0

    val homeStatsWeight = homePossession * 0.1f + homeShotsOn * 1.5f + homeCorners * 0.8f
    val awayStatsWeight = awayPossession * 0.1f + awayShotsOn * 1.5f + awayCorners * 0.8f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            MatchMomentumChart(
                fixtureId = fixtureId,
                homeTeamName = homeTeamName,
                awayTeamName = awayTeamName,
                homeStatsWeight = homeStatsWeight,
                awayStatsWeight = awayStatsWeight,
                events = events,
                homeTeamId = matchDetailViewModel.matchDetail.teamId1.toIntOrNull() ?: 0
            )
        }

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

                        // toIntOrDefault() returns -1 for a value the provider sent but that
                        // couldn't be parsed as a whole number (e.g. a decimal xG string like
                        // "1.85") — that's a "no data" sentinel, not a real stat of -1, so don't
                        // render it as one.
                        val isMissing = values.size >= 2 && values[0] == -1 && values[1] == -1

                        if (values.size >= 2 && !isMissing) {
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

@Composable
fun MatchMomentumChart(
    fixtureId: String,
    homeTeamName: String,
    awayTeamName: String,
    homeStatsWeight: Float,
    awayStatsWeight: Float,
    events: List<FixtureDetail.Response.Event?>?,
    homeTeamId: Int
) {
    val points = remember(fixtureId, homeStatsWeight, awayStatsWeight, events) {
        val list = mutableListOf<Pair<Int, Float>>()
        list.add(Pair(0, 0f))

        // Group events by minute
        val eventMinutesMap = mutableMapOf<Int, MutableList<FixtureDetail.Response.Event>>()
        events?.filterNotNull()?.forEach { event ->
            val minute = event.time?.elapsed ?: return@forEach
            eventMinutesMap.getOrPut(minute) { mutableListOf() }.add(event)
        }

        // Keep track of active modifiers (like red cards affecting the rest of the game)
        var homeRedCardPenalty = 0f
        var awayRedCardPenalty = 0f

        var currentDominance = 0f
        val random = java.util.Random(fixtureId.hashCode().toLong())

        for (min in 1..90 step 3) {
            // 1. Natural drift/fluctuation in the match
            val step = (random.nextFloat() - 0.5f) * 0.4f

            // 2. Bias based on overall game statistics
            val bias = (homeStatsWeight - awayStatsWeight) * 0.03f

            // 3. Event-based momentum spikes
            var eventImpact = 0f

            // Look in the 3-minute window (min-2 to min) for events
            for (m in (min - 2)..min) {
                val windowEvents = eventMinutesMap[m] ?: continue
                for (event in windowEvents) {
                    val isHome = event.team?.id == homeTeamId
                    val type = event.type?.lowercase() ?: ""
                    val detail = event.detail?.lowercase() ?: ""

                    val multiplier = if (isHome) 1f else -1f

                    when (type) {
                        "goal" -> {
                            if (detail.contains("own goal")) {
                                // Scoring an own goal helps the OTHER team
                                eventImpact += multiplier * -0.9f
                            } else {
                                eventImpact += multiplier * 0.9f
                            }
                        }

                        "card" -> {
                            if (detail.contains("red")) {
                                // Red card penalizes the team for the REST of the game
                                if (isHome) {
                                    homeRedCardPenalty += 0.4f
                                } else {
                                    awayRedCardPenalty += 0.4f
                                }
                                eventImpact += multiplier * -0.6f
                            } else {
                                eventImpact += multiplier * -0.1f // minor yellow card hit
                            }
                        }

                        "penalty" -> {
                            // Penalty awarded/shootout
                            eventImpact += multiplier * 0.7f
                        }
                    }
                }
            }

            // Apply red card penalties
            val penaltyImpact =
                (awayRedCardPenalty - homeRedCardPenalty) // away penalty helps home, home penalty helps away

            currentDominance =
                (currentDominance + step + bias + eventImpact + penaltyImpact).coerceIn(-1f, 1f)
            list.add(Pair(min, currentDominance))
        }
        list.add(Pair(90, 0f))
        list
    }

    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MATCH MOMENTUM",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        // This chart is derived from match stat totals and event timing, not a
                        // live shot-by-shot xG feed — say so rather than implying raw analytics.
                        text = "Estimated from match stats",
                        style = TextStyle(
                            fontSize = 9.sp,
                            color = Color.Gray
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier
                        .size(8.dp)
                        .background(Color(0xFF4CAF50), CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = homeTeamName, fontSize = 10.sp, color = Color.Gray, maxLines = 1)

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(modifier = Modifier
                        .size(8.dp)
                        .background(Color(0xFFE91E63), CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = awayTeamName, fontSize = 10.sp, color = Color.Gray, maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val onSurfaceColor = MaterialTheme.colorScheme.onSurface
            val gridColor = onSurfaceColor.copy(alpha = 0.06f)
            val homeChartColor = Color(0xFF4CAF50)
            val awayChartColor = Color(0xFFE91E63)
            val centerLineColor = onSurfaceColor.copy(alpha = 0.15f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    val centerY = canvasHeight / 2f

                    drawLine(
                        color = centerLineColor,
                        start = Offset(0f, centerY),
                        end = Offset(canvasWidth, centerY),
                        strokeWidth = 1.5.dp.toPx()
                    )

                    val gridMinutes = listOf(15, 30, 45, 60, 75)
                    gridMinutes.forEach { min ->
                        val x = (min / 90f) * canvasWidth
                        drawLine(
                            color = gridColor,
                            start = Offset(x, 0f),
                            end = Offset(x, canvasHeight),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }

                    val homePath = Path()
                    val awayPath = Path()

                    homePath.moveTo(0f, centerY)
                    awayPath.moveTo(0f, centerY)

                    points.forEach { (min, dominance) ->
                        val x = (min / 90f) * canvasWidth
                        if (dominance >= 0) {
                            val y = centerY - (dominance * (centerY - 10.dp.toPx()))
                            homePath.lineTo(x, y)
                            awayPath.lineTo(x, centerY)
                        } else {
                            val y = centerY + (-dominance * (centerY - 10.dp.toPx()))
                            awayPath.lineTo(x, y)
                            homePath.lineTo(x, centerY)
                        }
                    }

                    homePath.lineTo(canvasWidth, centerY)
                    homePath.close()

                    awayPath.lineTo(canvasWidth, centerY)
                    awayPath.close()

                    drawPath(
                        path = homePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                homeChartColor.copy(alpha = 0.35f),
                                homeChartColor.copy(alpha = 0.02f)
                            ),
                            startY = 0f,
                            endY = centerY
                        )
                    )

                    drawPath(
                        path = awayPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                awayChartColor.copy(alpha = 0.02f),
                                awayChartColor.copy(alpha = 0.35f)
                            ),
                            startY = centerY,
                            endY = canvasHeight
                        )
                    )

                    val homeOutline = Path()
                    val awayOutline = Path()
                    homeOutline.moveTo(0f, centerY)
                    awayOutline.moveTo(0f, centerY)

                    points.forEach { (min, dominance) ->
                        val x = (min / 90f) * canvasWidth
                        if (dominance >= 0) {
                            val y = centerY - (dominance * (centerY - 10.dp.toPx()))
                            homeOutline.lineTo(x, y)
                            awayOutline.lineTo(x, centerY)
                        } else {
                            val y = centerY + (-dominance * (centerY - 10.dp.toPx()))
                            awayOutline.lineTo(x, y)
                            homeOutline.lineTo(x, centerY)
                        }
                    }

                    drawPath(
                        path = homeOutline,
                        color = homeChartColor.copy(alpha = 0.7f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawPath(
                        path = awayOutline,
                        color = awayChartColor.copy(alpha = 0.7f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "0'", fontSize = 9.sp, color = Color.Gray)
                Text(text = "15'", fontSize = 9.sp, color = Color.Gray)
                Text(text = "30'", fontSize = 9.sp, color = Color.Gray)
                Text(text = "HT", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Text(text = "60'", fontSize = 9.sp, color = Color.Gray)
                Text(text = "75'", fontSize = 9.sp, color = Color.Gray)
                Text(text = "90'", fontSize = 9.sp, color = Color.Gray)
            }
        }
    }
}
// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Stats Loading (Light)", showBackground = true)
@Preview(
    name = "Stats Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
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
