package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Odds
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.Space
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun OddsScreen(
    modifier: Modifier = Modifier,
    fixtureId: String,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var oddsResult by remember {
        mutableStateOf<Result<Odds>>(
            Result.Loading()
        )
    }
    matchDetailViewModel.logEvent(AnalyticsEvent.TabName.ODDS)

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            oddsResult = Result.Loading()
            matchDetailViewModel.getOdds(fixtureId).collectLatest {
                oddsResult = it
            }
            delay(1000)
            isRefreshing = false
        }
    }
    LaunchedEffect(Unit) {
        onRefresh()
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (oddsResult) {
            is Result.Error -> {
                OddsError(
                    throwable = (oddsResult as Result.Error).exception,
                    onRefresh = onRefresh
                )
            }

            is Result.Success -> {
                val data = (oddsResult as Result.Success).data
                if (data.response.isNullOrEmpty()) {
                    OddsError(onRefresh = onRefresh)
                } else {
                    OddsListScreen(
                        odds = data,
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
private fun OddsError(throwable: Throwable? = Exception(), onRefresh: () -> Unit) {
    ItemError(
        type = stringResource(R.string.match),
        item = stringResource(R.string.odds),
        onRetry = onRefresh,
        throwable = throwable
    )
}

@Composable
fun OddsListScreen(
    odds: Odds,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
    ) {
        val response = odds.response?.firstOrNull()
        response?.bookmakers?.filterNotNull()?.forEach { bookmaker ->
            item {
                F11Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(10.dp)) {
                        Text(
                            text = bookmaker.name.toStringOrEmpty(),
                            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        )
                        Space()
                        bookmaker.bets?.filterNotNull()?.forEach { bet ->
                            Text(
                                text = bet.name.toStringOrEmpty(),
                                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            )
                            bet.values?.filterNotNull()?.forEach { value ->
                                Text(
                                    text = "${value.value}: ${value.odd}",
                                    style = TextStyle(fontSize = 14.sp)
                                )
                            }
                            Space()
                        }
                    }
                }
            }
        }
    }
}
