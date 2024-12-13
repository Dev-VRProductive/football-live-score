package com.football.score.league.detail.tabItem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Standings
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.ui.Error
import designsystem.component.CommonPullToRefresh
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun StandingScreen(
    modifier: Modifier = Modifier,
    leagueId: String,
    season: String,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {

    val coroutineScope = rememberCoroutineScope()
    var standingsResult by remember { mutableStateOf<Result<Standings>>(Result.Loading()) }
    var isRefreshing by remember { mutableStateOf(false) }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            viewModel.getStanding(leagueId = leagueId.toInt(), season = season.toInt()).collectLatest {
                standingsResult = it
                delay(1000)
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.getStanding(leagueId = leagueId.toInt(), season = season.toInt()).collectLatest {
            standingsResult = it
        }
    }
    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (standingsResult) {
            is Result.Error -> {
                Error()
            }

            is Result.Success -> {
                val standing = (standingsResult as Result.Success).data.response
                if (standing?.isNotEmpty() == true){
                    StandingListing(standings = standing, viewModel = viewModel)
                }else{
                    Error()
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun StandingListing(
    modifier: Modifier = Modifier,
    standings: List<Standings.Response?>?,
    viewModel: LeagueDetailViewModel
) {
    standings?.let {

        LazyColumn {
            items(it) { injury ->
                StandingItem(standingItem = injury)
            }
        }
    }
}

@Composable
fun StandingItem(modifier: Modifier = Modifier, standingItem: Standings.Response?) {
    standingItem?.apply {
        Card(modifier = Modifier
            .fillMaxWidth()
            .clickable {

            }
            .padding(5.dp)) {
            Column(Modifier.padding(8.dp)) {
                Row {
                    AsyncImage(
                        model = league?.logo.toStringOrEmpty(),
                        "Injured Player photo",
                        modifier = Modifier
                            .size(15.dp)
                    )
                    Spacer(modifier = Modifier.size(5.dp))
                    Text(text = league?.name.toStringOrEmpty(), modifier = Modifier.weight(0.6f))
                    Text(text = league?.season.toStringOrEmpty(), modifier = Modifier.weight(0.2f))

                }
                Spacer(modifier = Modifier.size(5.dp))
                league?.standings?.forEach {
                    it?.forEach {

                            standing ->
                        // Rank
                        Text(text = standing?.rank.toString(), modifier = Modifier.weight(1f))

                        // Team Logo and Name
                        Row(Modifier.padding(3.dp),verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = standing?.team?.logo,
                                contentDescription = standing?.team?.name,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = standing?.team?.name.toStringOrEmpty(),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Points
                        Text(text = standing?.points.toString(), modifier = Modifier.weight(1f))

                        // Goal Difference
                        Text(text = "${standing?.goalsDiff}", modifier = Modifier.weight(1f))

                        // Form
                        Text(
                            text = standing?.form.toStringOrEmpty(),
                            modifier = Modifier.weight(1f)
                        )

                        // Other details (e.g., home/away stats, promotion/relegation)
                        // ...
                    }

                }
            }
        }
    }
}