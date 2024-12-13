package com.football.score.matches.ui.detail.tabItem

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.common.extensions.formatTimeStamp
import com.football.common.extensions.toDayDateFormat
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.FixtureH2H
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.Error
import designsystem.component.LineSeparator
import com.football.common.R
import com.football.model.Fixtures
import com.football.ui.ErrorType
import designsystem.component.CommonPullToRefresh
import designsystem.component.NiaFilterChip
import designsystem.component.SmallSpace
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun H2HScreen(
    modifier: Modifier = Modifier,
    h2h: String,
    onFixtureClick:(String) ->Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }

    var fixtureH2HResult by remember { mutableStateOf<Result<FixtureH2H>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchDetailViewModel.getHead2Head(h2h).collectLatest {
                fixtureH2HResult = it
                delay(1000)
                isRefreshing = false
            }
        }
    }

    LaunchedEffect (Unit){
        matchDetailViewModel.getHead2Head(h2h).collectLatest {
            fixtureH2HResult = it
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (fixtureH2HResult) {
            is Result.Error -> {
                Error(errorType= ErrorType.H2H,)
            }

            is Result.Success -> {
                val schedule = (fixtureH2HResult as Result.Success).data.response
                if (schedule.isEmpty()) {
                    Error(errorType= ErrorType.H2H,)
                } else {
                    H2HListScreen(
                        lineUps = schedule,
                        header = (fixtureH2HResult as Result.Success).data.header,
                        onFixtureClick = onFixtureClick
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
fun H2HListScreen(
    modifier: Modifier = Modifier,
    lineUps: List<FixtureH2H.Response>,
    header: FixtureH2H.TopHeader,
    onFixtureClick: (String) -> Unit
) {
    Log.e(
        "H2HListScreen: ",
        lineUps.toStringOrEmpty()
    )
    var firstChecked by rememberSaveable { mutableStateOf(true) }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(start = 5.dp)) {
            NiaFilterChip(
                selected = firstChecked,
                onSelectedChange = { firstChecked = it },
                modifier = Modifier.padding(start = 5.dp, end = 5.dp),
                label = { Text(text = stringResource(id = R.string.home)) })

        }



        LazyColumn(Modifier) {
            item {
                if (firstChecked) {
                    header.home?.let { TopHeaderItem(it) }
                }else{
                    header.away?.let { TopHeaderItem(it) }

                }
            }
            items(lineUps) { lineUp ->
                H2HItem(h2hItem = lineUp, onFixtureClick = onFixtureClick)
            }
        }
    }

}

@Composable
private fun TopHeaderItem(header: FixtureH2H.Header) {
    Row(
        Modifier
            .fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = header.totalWins.toStringOrEmpty(),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 10.dp)
                 , textAlign = TextAlign.Center, fontSize = 18.sp
            )
            SmallSpace()
            Text(
                text = stringResource(id = R.string.wins),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
                textAlign = TextAlign.Center
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = header.totalDraws.toStringOrEmpty(),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Gray)
                    .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 10.dp)
                , textAlign = TextAlign.Center, fontSize = 18.sp

            )
            SmallSpace()

            Text(
                text = stringResource(id = R.string.draws),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally), textAlign = TextAlign.Center

            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = header.totalLoss.toStringOrEmpty(),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 10.dp)
                , textAlign = TextAlign.Center, fontSize = 18.sp

            )
            SmallSpace()

            Text(
                text = stringResource(id = R.string.wins),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally), textAlign = TextAlign.Center

            )
        }

    }
}

@Composable
fun H2HItem(modifier: Modifier = Modifier, h2hItem: FixtureH2H.Response, onFixtureClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable {
                //onFixtureClick.invoke(h2hItem)
            }
    ) {
        LineSeparator()
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = h2hItem.fixture?.date?.toDayDateFormat().toStringOrEmpty(),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(4.dp), fontSize = 12.sp
            )
            Text(
                text = h2hItem.league?.name.toStringOrEmpty(),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clip(RoundedCornerShape(20.dp))
                    .padding(4.dp), fontSize = 12.sp
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically, modifier = Modifier
                .padding(8.dp)
                .align(Alignment.CenterHorizontally)
        ) {

            AsyncImage(
                model = h2hItem.teams?.away?.logo.toStringOrEmpty(),
                contentDescription = "Away",
                modifier = Modifier.size(25.dp)
            )
            Spacer(modifier = Modifier.size(5.dp))
            Text(
                text = h2hItem?.teams?.away?.name.toStringOrEmpty(),
                modifier = Modifier.weight(0.5f)
            )

            Spacer(modifier = Modifier.size(15.dp))
            if (h2hItem.fixture?.status?.short.toStringOrEmpty() == "NS") {
                Text(
                    text = h2hItem.fixture?.timestamp?.formatTimeStamp().toStringOrEmpty(),
                )

            } else if (h2hItem.goals != null && h2hItem.goals?.home != null && h2hItem.goals?.away != null) {
                Text(
                    text = "${h2hItem.goals?.home.toStringOrEmpty()} - ${h2hItem.goals?.away.toStringOrEmpty()}",
                )
            } else {

                Text(
                    text = h2hItem?.fixture?.status?.long.toStringOrEmpty(),
                )
            }
            Spacer(modifier = Modifier.size(15.dp))
            AsyncImage(
                model = h2hItem.teams?.home?.logo.toStringOrEmpty(),
                modifier = Modifier.size(25.dp),
                contentDescription = "Home"
            )
            Spacer(modifier = Modifier.size(5.dp))

            Text(
                text = h2hItem?.teams?.home?.name.toStringOrEmpty(),
                modifier = Modifier.weight(0.5f)
            )
            Spacer(modifier = Modifier.size(5.dp))


        }

    }

}
