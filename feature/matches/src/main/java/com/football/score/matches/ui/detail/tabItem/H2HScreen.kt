package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.FixtureType
import com.football.common.R
import com.football.common.extensions.DrawColor
import com.football.common.extensions.GreenColor
import com.football.common.extensions.RedColor
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.FixtureH2H
import com.football.model.Fixtures
import com.football.score.matches.ui.detail.MatchDetailUiIntent
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.ItemError
import com.football.ui.MatchItem
import com.football.ui.SegmentedControl
import com.football.ui.stability.StableMatchUiModel
import com.football.ui.toUiModel
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.H2HLoading
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.theme.FootballTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun H2HScreen(
    modifier: Modifier = Modifier,
    onFixtureClick: (Fixtures.Response) -> Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val matchDetails by matchDetailViewModel.matchDetails.collectAsStateWithLifecycle()
    val fixture = (matchDetails as? Result.Success)?.data

    val h2h =
        fixture?.teams?.home?.id.toStringOrEmpty() + "-" + fixture?.teams?.away?.id.toStringOrEmpty()
    val fixtureH2HResult by matchDetailViewModel.h2h.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            val teams = h2h.split("-")
            if (teams.size == 2 && teams[0].isNotBlank() && teams[1].isNotBlank()) {
                matchDetailViewModel.getHead2Head(h2h).collectLatest {
                    delay(1000)
                    isRefreshing = false
                }
            } else {
                delay(1000)
                isRefreshing = false
            }
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {

        when (fixtureH2HResult) {
            is Result.Error -> {
                H2HError(
                    throwable = (fixtureH2HResult as Result.Error).exception,
                    onRetry = onRefresh
                )
            }

            is Result.Success -> {
                val schedule = (fixtureH2HResult as Result.Success).data.response
                if (schedule.isEmpty()) {
                    H2HError(onRetry = onRefresh)
                } else {
                    H2HListScreen(
                        lineUps = schedule,
                        header = (fixtureH2HResult as Result.Success).data.header,
                        onFixtureClick = { clickedFixture ->
                            matchDetailViewModel.onIntent(
                                MatchDetailUiIntent.LogFixtureCardClicked(clickedFixture, "h2h")
                            )
                            onFixtureClick(clickedFixture)
                        }
                    )
                }
            }

            is Result.Loading -> {
                H2HLoading(
                    modifier = Modifier.padding(5.dp)
                )
            }
        }
    }

}

@Composable
private fun H2HError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
    ItemError(
        type = stringResource(R.string.match), item = stringResource(R.string.h2h),
        onRetry = onRetry,
        throwable = throwable
    )
}

@Composable
fun H2HListScreen(
    modifier: Modifier = Modifier,
    lineUps: List<Fixtures.Response>,
    header: FixtureH2H.TopHeader,
    onFixtureClick: (Fixtures.Response) -> Unit
) {
    val isClickable = remember { mutableStateOf(true) } // Shared state for all items

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
    ) {

        item {
            header.header?.let { TopH2HHeaderItem(it) }
        }
        items(lineUps) { lineUp ->
            F11Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                MatchItem(
                    StableMatchUiModel(lineUp.toUiModel()),
                    onFixtureClick = onFixtureClick,
                    fixtureType = FixtureType.H2H
                )
            }
        }

    }

}

@Composable
fun TopH2HHeaderItem(
    header: FixtureH2H.Header,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    val homeString = stringResource(R.string.home)
    var selectedOption by remember { mutableStateOf(homeString) }

    val homeSelection = selectedOption == homeString
    val wins = if (homeSelection) header.totalHomeWins else header.totalAwayWins
    val losses = if (homeSelection) header.totalAwayWins else header.totalHomeWins
    var winPercentage = if (header.totalMatches > 0) (wins.toFloat() / header.totalMatches) else 0f
    var drawPercentage =
        if (header.totalMatches > 0) (header.totalDraws.toFloat() / header.totalMatches) else 0f
    var lossPercentage =
        if (header.totalMatches > 0) (losses.toFloat() / header.totalMatches) else 0f

    val options = listOf(
        stringResource(id = R.string.home),
        stringResource(id = R.string.away),
    )

    Column {
        Row(horizontalArrangement = Arrangement.Center) {
            SegmentedControl(
                modifier = Modifier.wrapContentWidth(),
                options = options,
                selectedOption = selectedOption,
                onOptionSelected = { selectedOption = it })
        }
        F11Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp), shape = RoundedCornerShape(25.dp),
            borderStroke = BorderStroke(2.dp, color = MaterialTheme.colorScheme.primary)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.onPrimary)
                    .padding(all = 15.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Row(
                        Modifier
                            .weight(1f)
                            .padding(start = 5.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.wins),
                            modifier = Modifier
                                .wrapContentWidth()
                                .align(Alignment.CenterVertically),
                            textAlign = TextAlign.Center
                        )
                        MinSpace()
                        Text(
                            text = if (homeSelection) header.totalHomeWins.toStringOrEmpty() else header.totalAwayWins.toStringOrEmpty(),
                            modifier = Modifier
                                .wrapContentWidth()
                                .align(Alignment.CenterVertically),
                            textAlign = TextAlign.Center
                        )

                    }
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center) {
                        Text(
                            text = stringResource(id = R.string.draws),
                            modifier = Modifier
                                .wrapContentWidth()
                                .align(Alignment.CenterVertically),
                            textAlign = TextAlign.Center
                        )
                        MinSpace()
                        Text(
                            text = header.totalDraws.toStringOrEmpty(),
                            modifier = Modifier
                                .wrapContentWidth()
                                .align(Alignment.CenterVertically),
                            textAlign = TextAlign.Center
                        )

                    }
                    Row(
                        Modifier
                            .weight(1f)
                            .padding(end = 5.dp),
                        horizontalArrangement = Arrangement.End
                    ) {

                        Text(
                            text = if (homeSelection) header.totalAwayWins.toStringOrEmpty() else header.totalHomeWins.toStringOrEmpty(),
                            modifier = Modifier
                                .wrapContentWidth()
                                .align(Alignment.CenterVertically),
                            textAlign = TextAlign.Center
                        )
                        MinSpace()

                        Text(
                            text = stringResource(id = R.string.loss),
                            modifier = Modifier
                                .wrapContentWidth()
                                .align(Alignment.CenterVertically),
                            textAlign = TextAlign.Center
                        )
                    }


                }
                SmallSpace()
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {


                    if (winPercentage > 0.0) {
                        LinearProgressIndicator(
                            progress = {
                                1f
                            },
                            modifier = Modifier
                                .weight(winPercentage)
                                .clip(RoundedCornerShape(percent = 15)),
                            color = GreenColor
                        )
                    }
                    MinSpace()
                    if (drawPercentage > 0.0) {
                        LinearProgressIndicator(
                            progress = { 1f },
                            modifier = Modifier
                                .weight(drawPercentage)
                                .clip(RoundedCornerShape(percent = 15)),
                            color = DrawColor
                        )
                    }
                    MinSpace()
                    if (lossPercentage > 0.0) {
                        LinearProgressIndicator(
                            progress = { 1f },
                            modifier = Modifier
                                .weight(lossPercentage)
                                .clip(RoundedCornerShape(percent = 15)),
                            color = RedColor
                        )
                    }
                }

            }
        }
    }
}


// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "H2H Loading (Light)", showBackground = true)
@Preview(
    name = "H2H Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun H2HLoadingPreview() {
    FootballTheme {
        Surface {
            CommonPullToRefresh(isRefreshing = false, onRefresh = {}) {
                H2HLoading(modifier = androidx.compose.ui.Modifier.padding(5.dp))
            }
        }
    }
}
