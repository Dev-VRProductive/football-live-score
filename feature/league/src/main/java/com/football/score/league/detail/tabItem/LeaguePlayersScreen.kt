package com.football.score.league.detail.tabItem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.model.PlayerStatistics
import com.football.model.navigation.PlayerNav
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.component.debounceClick
import designsystem.theme.FootballTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun LeaguePlayersScreen(
    modifier: Modifier = Modifier,
    onPlayerClick: (PlayerNav) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {

    LaunchedEffect(Unit){
        viewModel.logEvent(AnalyticsEvent.TabName.PLAYERS)
    }

    BaseLayout {
        LeaguePlayersListing(
            onPlayerClick = onPlayerClick,
            leagueId = viewModel.leagueId
        )

    }
}

@Composable
fun LeaguePlayersListing(
    modifier: Modifier = Modifier,
    leagueId: String,
    onPlayerClick: (PlayerNav) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel(),

    ) {
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val season = selectedYear.toStringOrEmpty()

    if (season.isNotEmpty()) {
        val lazyPagingItems =
            viewModel.getLeaguePlayers(
                leagueId = leagueId.toIntOrNull(),
                season = season.toIntOrNull()
            )
                .collectAsLazyPagingItems()


        LazyColumn(Modifier.fillMaxSize()) {
            items(lazyPagingItems.itemCount) { index ->
                val item = lazyPagingItems[index]
                item?.let {
                    LeaguePlayerItem(players = item, onPlayerClick = onPlayerClick)
                }
            }

            when (lazyPagingItems.loadState.refresh) {
                is LoadState.Loading -> {
                    item { ShowLoading() }
                }

                is LoadState.Error -> {
                    item {
                        NoPlayersFound(Modifier.fillMaxSize())
                    }
                }

                is LoadState.NotLoading -> {
                    if (lazyPagingItems.itemCount == 0) {
                        item { NoPlayersFound(Modifier.fillMaxSize()) }
                    }
                }
            }

            when (lazyPagingItems.loadState.append) {
                is LoadState.Loading -> {
                    item {
                        ShowLoading()
                    }
                }

                is LoadState.Error -> {
                    item {
                        NoPlayersFound(Modifier.fillMaxSize())
                    }
                }

                else -> {

                }
            }
        }
    } else {
        ShowLoading()
    }

}

@Composable
fun ShowLoading(modifier: Modifier = Modifier) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
    }
}

@Composable
private fun NoPlayersFound(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ItemError(
            type = stringResource(R.string.league),
            item = stringResource(R.string.players)
        )

    }
}

@Composable
fun LeaguePlayerItem(
    modifier: Modifier = Modifier,
    players: PlayerStatistics.Response?,
    onPlayerClick: ((PlayerNav) -> Unit)? = null,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {
    var tabColor = viewModel.tabColor.collectAsStateWithLifecycle(0xFF4CAF50)

    F11Card(Modifier.padding(8.dp)) {
        Column(Modifier.padding(5.dp)) {
            players?.player?.let { player ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .debounceClick {
                            onPlayerClick?.invoke(
                                PlayerNav(
                                    id = player.id.toStringOrEmpty(),
                                    teamName = players.statistics?.firstOrNull()?.team?.name.toStringOrEmpty(),
                                    logo = player.photo.toStringOrEmpty(),
                                    name = player.name.toStringOrEmpty(),
                                    colorCode = tabColor.value
                                )
                            )
                        }
                        .padding(top = 5.dp)) {
                    Box(
                        modifier = Modifier.size(54.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        FootImage(
                            url = player.photo.toStringOrEmpty(),
                            contentDescription = "Photo",
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                        )
                        val jerseyNumber = players.statistics?.firstNotNullOfOrNull { it?.games?.number } ?: player.number
                        jerseyNumber?.let {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.dp, Color.LightGray, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = it.toStringOrEmpty(),
                                    color = Color.Black,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        if (player.injured == true) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.dp, Color.LightGray, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Add,
                                    modifier = Modifier.size(12.dp),
                                    tint = Color.Red,
                                    contentDescription = "Injured"
                                )
                            }
                        }

                    }
                    SmallSpace()
                    Column {
                        Text(text = player.name.toStringOrEmpty())
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SmallTeamIcon(
                                url = players.statistics?.firstOrNull()?.team?.logo.toStringOrEmpty(),
                                modifier = Modifier.size(20.dp)
                            )
                            MinSpace()
                            Text(
                                text = players.statistics?.firstOrNull()?.team?.name.toStringOrEmpty(),

                                fontSize = 12.sp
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

@Preview(name = "LeaguePlayers Loading (Light)", showBackground = true)
@Preview(name = "LeaguePlayers Loading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun LeaguePlayersLoadingPreview() {
    FootballTheme {
        Surface {
            ShowLoading()
        }
    }
}