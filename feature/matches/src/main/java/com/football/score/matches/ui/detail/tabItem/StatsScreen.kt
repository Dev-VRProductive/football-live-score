package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.ItemError
import designsystem.component.CommonPullToRefresh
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
    var fixtureStatsResult by remember { mutableStateOf<Result<List<FixtureDetail.Response.Statistic?>?>>(Result.Loading()) }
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
            if (it is Result.Success){
                fixtureStatsResult = Result.Success(it.data.statistics)
            }else if (it is Result.Loading){
                fixtureStatsResult= Result.Loading()
            }
        }
    }


    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {

        when (fixtureStatsResult) {
            is Result.Error -> {
                StatsError()
            }

            is Result.Success -> {
                val schedule = (fixtureStatsResult as Result.Success).data
                if (schedule?.isEmpty() == true) {
                    StatsError()
                } else {
                    StatsListScreen(
                        stats = (fixtureStatsResult as Result.Success).data,
                        matchDetailViewModel = matchDetailViewModel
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
private fun StatsError() {
    ItemError(
        type =stringResource(R.string.match),
        item = stringResource(R.string.stats)
    )
}

@Composable
fun StatsListScreen(
    modifier: Modifier = Modifier,
    stats: List<FixtureDetail.Response.Statistic?>?,
    matchDetailViewModel: MatchDetailViewModel
) {
    val statSumkey = matchDetailViewModel.getMatchStatSum(stats)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding( top = 10.dp)
            .verticalScroll(rememberScrollState())
    ) {
        statSumkey.map {
            Text(
                text = it.key.uppercase(),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = TextStyle(fontWeight = FontWeight.Bold)
            )
            Row(modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp)) {

                stats?.forEachIndexed { index, response ->
                    Column(Modifier.weight(0.5f)) {

                        val progressValue =
                            if (it.key.contains("%")) "${it.value.second[index].toStringOrEmpty()}%" else it.value.second[index].toStringOrEmpty()
                        Row {
                            if (matchDetailViewModel.getTeam1() == response?.team?.id) {
                                Text(
                                    text = progressValue,
                                    modifier = Modifier
                                        .weight(0.1f)
                                        .align(Alignment.CenterVertically),
                                    fontSize = 14.sp, textAlign = TextAlign.Center
                                )
                                LinearProgressIndicator(
                                    color = Color.Red,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(0.4f)
                                        .rotate(180f)
                                        .align(Alignment.CenterVertically),
                                    progress = {
                                        if (index > it.value.second.size) 0F else it.value.second.get(
                                            index
                                        ).toFloat() / it.value.first.toFloat()
                                    },
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(0.4f)
                                        .align(Alignment.CenterVertically),
                                    progress = {
                                        if (index > it.value.second.size) 0F else it.value.second.get(
                                            index
                                        ).toFloat() / it.value.first.toFloat()
                                    },
                                )

                                Text(
                                    text = progressValue,
                                    modifier = Modifier
                                        .weight(0.1f)
                                        .align(Alignment.CenterVertically),
                                    textAlign = TextAlign.Center,
                                    fontSize = 14.sp
                                )

                            }

                        }
                        Spacer(modifier = Modifier.size(10.dp))

                    }


                }
            }

        }
    }


}