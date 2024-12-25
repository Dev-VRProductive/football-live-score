package com.football.score.league.detail.tabItem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.PlayerStatistics
import com.football.model.navigation.PlayerNav
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.component.CommonPullToRefresh
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun LeaguePlayersScreen(
    modifier: Modifier = Modifier,
    leagueId: String,
    viewModel: LeagueDetailViewModel = hiltViewModel(),
    onPlayerClick: (PlayerNav) -> Unit
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var players by remember { mutableStateOf<Result<PlayerStatistics>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val season = viewModel.selectedYear.collectAsState().value.toStringOrEmpty()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            viewModel.getPlayers(leagueId = leagueId.toInt(), season = season.toInt())
                .collectLatest {
                    players = it
                    delay(1000)
                    isRefreshing = false
                }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.getPlayers(leagueId = leagueId.toInt(), season = season.toInt()).collectLatest {
            players = it
        }
    }
    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (players) {
            is Result.Error -> {
                Error(errorType = ErrorType.PLAYER)

            }

            is Result.Success -> {
                val playersResponse = (players as Result.Success).data.response
                if (playersResponse?.isNotEmpty() == true) {
                    LeaguePlayersListing(
                        injuries = playersResponse,
                        onPlayerClick = onPlayerClick
                    )
                } else {
                    Error(errorType = ErrorType.PLAYER)
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun LeaguePlayersListing(
    modifier: Modifier = Modifier,
    injuries: List<PlayerStatistics.Response?>?,
    onPlayerClick: (PlayerNav) -> Unit
) {
    injuries?.let {

        LazyColumn(Modifier.fillMaxSize()) {
            items(it) { injury ->
                LeaguePlayerItem(players = injury, onPlayerClick = onPlayerClick)
            }
        }
    }
}

@Composable
fun LeaguePlayerItem(
    modifier: Modifier = Modifier,
    players: PlayerStatistics.Response?,
    onPlayerClick: ((PlayerNav) -> Unit)? = null
) {
    players?.player?.apply {
        Card(Modifier.padding(5.dp)) {
            Column(Modifier.padding(10.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            onPlayerClick?.invoke(
                                PlayerNav(
                                    id = id.toStringOrEmpty(),
                                    teamName = players.statistics?.firstOrNull()?.team?.name.toStringOrEmpty(),
                                    logo = photo.toStringOrEmpty(),
                                    name = name.toStringOrEmpty()
                                )
                            )
                        }
                        .padding(top = 5.dp)) {
                    AsyncImage(
                        model = photo.toStringOrEmpty(),
                        contentDescription = "Photo",
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.size(15.dp))
                    Column {
                        Text(text = name.toStringOrEmpty())
                        Text(text = "$age yrs", fontSize = 14.sp)
                    }
                }
            }
        }


    }
}