package com.football.score.player.ui.detail.tabItem

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toFormattedRatingOrHyphen
import com.football.common.extensions.toIntOrZero
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.PlayerStatistics
import com.football.score.player.ui.detail.PlayerDetailViewModel
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.theme.FootballTheme
import kotlinx.coroutines.launch

@Composable
fun PlayerStatsScreen(
    modifier: Modifier = Modifier,
    viewModel: PlayerDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val selectedYear = viewModel.selectedYear.collectAsStateWithLifecycle(null)
    val profileState =
        viewModel.profileState.collectAsStateWithLifecycle(initialValue = Result.Loading())
    viewModel.logEvent(AnalyticsEvent.TabName.STATS)

    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            selectedYear.value?.let {
                viewModel.loadProfileStats(viewModel.playerId, it)
                isRefreshing = false

            }
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        isRefreshing = false
        when (profileState.value) {
            is Result.Error -> {
                PlayerStatsError(
                    onRetry = onRefresh,
                    throwable = (profileState.value as Result.Error).exception
                )

            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }

            is Result.Success -> {
                TeamStats(
                    modifier = modifier,
                    response = (profileState.value as Result.Success<PlayerStatistics.Response?>).data
                )

            }
        }
    }
}

@Composable
private fun PlayerStatsError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
    ItemError(
        type = stringResource(R.string.player),
        item = stringResource(R.string.player_stats),
        throwable = throwable,
        onRetry = onRetry
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TeamStats(
    modifier: Modifier = Modifier,
    response: PlayerStatistics.Response?
) {
    var playerStatsExpand by remember { mutableStateOf(false) }
    // Keyed on `response` — switching seasons now produces a new response, and without the key
    // this stayed pinned to whichever league was selected the first time TeamStats composed.
    var playerStatByLeague by remember(response) { mutableStateOf(response?.statistics?.firstOrNull()) }


    LazyColumn(Modifier.fillMaxSize()) {
        stickyHeader {
            MinSpace()
            F11Card(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
            ) {
                PlayerLeagueOption(playerStatByLeague, isDropMenuItem = false) {
                    playerStatsExpand = !playerStatsExpand
                }
                DropdownMenu(
                    expanded = playerStatsExpand,
                    onDismissRequest = { playerStatsExpand = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    response?.statistics?.forEach { item ->
                        DropdownMenuItem(
                            onClick = {
                                playerStatsExpand = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.onPrimary),
                            text = {

                                PlayerLeagueOption(item) {
                                    playerStatsExpand = !playerStatsExpand
                                    playerStatByLeague = item

                                }

                            })
                    }
                }
            }
        }
        item {
            F11Card(
                Modifier.padding(10.dp)
            ) {

                Column {
                    Row(Modifier.padding(top = 10.dp, bottom = 10.dp)) {
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = playerStatByLeague?.goals?.conceded.toIntOrZero().toString()
                            )
                            StatHeaderItem(title = stringResource(id = R.string.goal_conceded))

                        }
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = playerStatByLeague?.goals?.assists.toIntOrZero().toString())
                            StatHeaderItem(title = stringResource(id = R.string.assists))
                        }
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = playerStatByLeague?.games?.rating.toFormattedRatingOrHyphen(),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        color = Color(0xFF4CAF50),
                                    )
                                    .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                                color = Color.White

                            )
                            MinSpace()
                            StatHeaderItem(title = stringResource(id = R.string.rating))
                        }
                    }
                    Row(Modifier.padding(top = 10.dp, bottom = 10.dp)) {
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = playerStatByLeague?.games?.appearences.toIntOrZero()
                                    .toString()
                            )
                            StatHeaderItem(title = stringResource(id = R.string.matches))

                        }
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = playerStatByLeague?.games?.minutes.toIntOrZero().toString())
                            StatHeaderItem(title = stringResource(id = R.string.minutes_played))

                        }
                    }
                }
            }
        }
        item {
            PlayerDetailedStats(playerStatByLeague)
        }
    }
}

@Composable
fun PlayerDetailedStats(stats: PlayerStatistics.Response.Statistic?) {
    if (stats == null) return

    // Matches Detail
    F11Card(Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 5.dp)) {
        Column(Modifier.padding(10.dp)) {
            Text(
                text = stringResource(id = R.string.matches).uppercase(),
                fontWeight = FontWeight.Bold
            )
            MinSpace()
            androidx.compose.material3.HorizontalDivider()
            SmallSpace()
            SimpleStatRow(
                stringResource(id = R.string.matches_played),
                (stats.games?.appearences ?: 0).toString()
            )
            SimpleStatRow(
                stringResource(id = R.string.started),
                (stats.games?.lineups ?: 0).toString()
            )
            SimpleStatRow(
                stringResource(id = R.string.substitute),
                (stats.substitutes?.inX ?: 0).toString()
            )
        }
    }

    // Distribution
    F11Card(Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 5.dp)) {
        Column(Modifier.padding(10.dp)) {
            Text(
                text = stringResource(id = R.string.distribution).uppercase(),
                fontWeight = FontWeight.Bold
            )
            MinSpace()
            androidx.compose.material3.HorizontalDivider()
            SmallSpace()
            SimpleStatRow(
                stringResource(id = R.string.total_passes),
                (stats.passes?.total ?: 0).toString()
            )
            SimpleStatRow(
                stringResource(id = R.string.pass_accuracy),
                (stats.passes?.accuracy ?: 0).toString() + "%"
            )
        }
    }

    // Defending & Duels
    F11Card(Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 5.dp)) {
        Column(Modifier.padding(10.dp)) {
            Text(text = "DEFENDING", fontWeight = FontWeight.Bold)
            MinSpace()
            androidx.compose.material3.HorizontalDivider()
            SmallSpace()
            SimpleStatRow("Total Duels", (stats.duels?.total ?: 0).toString())
            SimpleStatRow("Duels Won", (stats.duels?.won ?: 0).toString())
            SimpleStatRow("Tackles", (stats.tackles?.total ?: 0).toString())
            SimpleStatRow("Interceptions", (stats.tackles?.interceptions ?: 0).toString())
        }
    }

    // Discipline
    F11Card(Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 5.dp)) {
        Column(Modifier.padding(10.dp)) {
            Text(
                text = stringResource(id = R.string.discipline).uppercase(),
                fontWeight = FontWeight.Bold
            )
            MinSpace()
            androidx.compose.material3.HorizontalDivider()
            SmallSpace()
            SimpleStatRow(
                stringResource(id = R.string.yellow_cards),
                (stats.cards?.yellow ?: 0).toString()
            )
            SimpleStatRow(
                stringResource(id = R.string.red_cards),
                (stats.cards?.red ?: 0).toString()
            )
            SimpleStatRow("Fouls Committed", (stats.fouls?.committed ?: 0).toString())
        }
    }
}

@Composable
fun SimpleStatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp)
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}


@Composable
fun StatHeaderItem(modifier: Modifier = Modifier, title: String) {
    Text(text = title, style = TextStyle(fontWeight = FontWeight.Light, fontSize = 12.sp))

}

@Composable
private fun PlayerLeagueOption(
    playerStatByLeague: PlayerStatistics.Response.Statistic?,
    isDropMenuItem: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(10.dp)
            .clickable {
                onClick.invoke()
            }) {
        SmallSpace()
        FootImage(
            url = playerStatByLeague?.league?.logo.toStringOrEmpty(),
            contentDescription = "Photo",
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .align(Alignment.CenterVertically)
        )
        Spacer(modifier = Modifier.size(15.dp))
        Text(
            text = playerStatByLeague?.league?.name.toStringOrEmpty().plus(" ")
                .plus(playerStatByLeague?.league?.season),
            modifier = Modifier
                .align(Alignment.CenterVertically)
                .weight(0.7f),
            fontSize = 12.sp
        )
        if (!isDropMenuItem) {

            Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = "",
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(end = 10.dp)
            )
        }

    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "PlayerStats Loading (Light)", showBackground = true)
@Preview(
    name = "PlayerStats Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun PlayerStatsLoadingPreview() {
    FootballTheme {
        Surface {
            designsystem.component.BaseLayout {
                androidx.compose.material3.CircularProgressIndicator()
            }
        }
    }
}

@Preview(name = "SimpleStatRow", showBackground = true)
@Composable
fun SimpleStatRowPreview() {
    FootballTheme {
        Surface {
            SimpleStatRow(label = "Goals", value = "12")
        }
    }
}