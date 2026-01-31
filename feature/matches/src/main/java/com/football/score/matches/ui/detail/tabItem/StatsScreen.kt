package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.football.analytics.AnalyticsEvent
import com.football.common.MatchStats
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.CustomLinearProgressBar
import designsystem.component.MinSpace
import designsystem.component.Space
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt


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
            matchDetailViewModel.loadMatchDetailsOnce(fixtureId.toStringOrEmpty())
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


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
    ) {
        item {
            F11Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Space()
                    Text(
                        stringResource(R.string.top_stats),
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    )
                    Space()
                    statSumkey.map {
                        if (it.key.equals(MatchStats.BALL_POSSESSION.displayResource) || it.key.equals(
                                MatchStats.PASSES_PERCENTAGE.displayResource
                            )
                        ) {
                            Column {
                                Text(
                                    text = stringResource(it.key),
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    fontSize = 14.sp,
                                    style = TextStyle(fontWeight = FontWeight.ExtraLight)
                                )
                                MinSpace()
                                Box(Modifier.fillMaxWidth()) {

                                    stats?.forEachIndexed { index, response ->
                                        val progressValue =
                                            if (stringResource(it.key).contains("%")) it.value.second[index].toStringOrEmpty()
                                                .replace(
                                                    "%",
                                                    ""
                                                ) else it.value.second[index].toStringOrEmpty()
                                        var percentage =
                                            if (it.value.first > 0) (progressValue.toFloat() / it.value.first) else 0f

                                        val progressValueWith =
                                            "${(percentage * 100).roundToInt()}%"

                                        if (matchDetailViewModel.getTeam1() == response?.team?.id) {
                                            CustomLinearProgressBar(
                                                progressColor = statColor,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(25.dp)
                                                    .padding(start = 10.dp, end = 10.dp)
                                                    .align(Alignment.Center),
                                                progress = percentage,
                                            )
                                            Row(
                                                modifier = Modifier.align(Alignment.CenterStart),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Space()
                                                Text(
                                                    text = progressValueWith,
                                                    style = TextStyle(
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.Light,
                                                        color = Color.White
                                                    )
                                                )
                                            }
                                        } else {
                                            Row(
                                                modifier = Modifier.align(Alignment.CenterEnd),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = progressValueWith,
                                                    style = TextStyle(
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.Light,
                                                        color = Color.White

                                                    )
                                                )
                                                Space()
                                            }

                                        }
                                    }
                                }
                                Space()
                            }

                        } else {

                            Box(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = stringResource(it.key),
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    fontSize = 14.sp,
                                    style = TextStyle(fontWeight = FontWeight.ExtraLight)
                                )

                                stats?.forEachIndexed { index, response ->
                                    val matchStatEntry =
                                        MatchStats.entries.find { entry -> entry.displayResource == it.key }
                                    val rawValue =
                                        response?.statistics?.find { s -> s?.type == matchStatEntry?.key }?.value
                                    val progressValue =
                                        rawValue ?: if (stringResource(it.key).contains("%")) "${
                                            it.value.second[index].toStringOrEmpty()
                                        }%" else it.value.second[index].toStringOrEmpty()
                                    val isMaxItem = it.value.second.max()
                                    var modifier: Modifier = Modifier
                                        .background(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isMaxItem == it.value.second[index]) statColor else Color.Transparent
                                        )
                                        .padding(
                                            start = 8.dp,
                                            end = 8.dp,
                                            top = 2.dp,
                                            bottom = 2.dp
                                        )
                                    if (matchDetailViewModel.getTeam1() == response?.team?.id) {
                                        Column(modifier = Modifier.align(Alignment.CenterStart)) {

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Space()
                                                Text(
                                                    modifier = modifier,
                                                    text = progressValue,
                                                    style = TextStyle(
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Light,
                                                        color = if (isMaxItem == it.value.second[index]) Color.White else MaterialTheme.colorScheme.primary
                                                    )
                                                )
                                            }
                                            Space()
                                        }
                                    } else {

                                        Column(modifier = Modifier.align(Alignment.CenterEnd)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    modifier = modifier,
                                                    text = progressValue,
                                                    style = TextStyle(
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Light,
                                                        color = if (isMaxItem == it.value.second[index]) Color.White else MaterialTheme.colorScheme.primary

                                                    )
                                                )
                                                Space()
                                            }
                                            Space()

                                        }

                                    }


                                }
                            }


                        }
                    }
                }


            }


        }
    }
}


