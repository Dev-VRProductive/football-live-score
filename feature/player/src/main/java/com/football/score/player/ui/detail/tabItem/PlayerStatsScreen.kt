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
                    (profileState.value as Result.Success<PlayerStatistics.Response?>).data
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
fun TeamStats(modifier: Modifier = Modifier, response: PlayerStatistics.Response?) {
    var playerStatsExpand by remember { mutableStateOf(false) }
    var playerStatByLeague by remember { mutableStateOf(response?.statistics?.firstOrNull()) }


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
        /* item {
             Column(
                 Modifier
                     .padding(8.dp)
                     .background(MaterialTheme.colorScheme.background)
             ) {
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.matches).uppercase(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )
                 }
                 LineSeparator()
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.matches_played),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )

                     Text(
                         text = playerStatByLeague?.games?.appearences.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.started),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )

                     Text(
                         text = playerStatByLeague?.games?.lineups.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.substitute),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )

                     Text(
                         text = playerStatByLeague?.substitutes?.inX.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.minutes_played),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )

                     Text(
                         text = playerStatByLeague?.games?.minutes.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
             }
         }
         item {
             Column(
                 Modifier
                     .padding(8.dp)
                     .background(MaterialTheme.colorScheme.background)
             ) {
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.saves).uppercase(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )
                 }
                 LineSeparator()
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.saves_made),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )

                     Text(
                         text = playerStatByLeague?.goals?.saves.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.saves_caught),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )

                     Text(
                         text = playerStatByLeague?.games?.lineups.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.saves_shots_inside_box),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )

                     Text(
                         text = playerStatByLeague?.shots?.on.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.saves_from_penalty),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )

                     Text(
                         text = playerStatByLeague?.penalty?.saved.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
             }
         }
         item {
             Column(
                 Modifier
                     .padding(8.dp)
                     .background(MaterialTheme.colorScheme.background)
             ) {
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.distribution).uppercase(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )
                 }
                 LineSeparator()
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.total_passes),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )

                     Text(
                         text = playerStatByLeague?.passes?.total.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.pass_accuracy),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )

                     Text(
                         text = (playerStatByLeague?.passes?.accuracy ?: 0).toStringOrEmpty()
                             .plus("%"),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
                 val successful =
                     ((playerStatByLeague?.passes?.total
                         ?: 0) * (playerStatByLeague?.passes?.accuracy ?: 0) / 100)

                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.successful_distribution),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )
                     Text(
                         text = successful.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.unsuccessful_distribution),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )
                     val unSuccessful =
                         (playerStatByLeague?.passes?.total ?: 0).minus(successful).toStringOrEmpty()

                     Text(
                         text = unSuccessful.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
             }
         }
         item {
             Column(
                 Modifier
                     .padding(8.dp)
                     .background(MaterialTheme.colorScheme.background)
             ) {
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.discipline).uppercase(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )
                 }
                 LineSeparator()
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.yellow_cards),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )

                     Text(
                         text = playerStatByLeague?.cards?.yellow.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(35.dp)
                 ) {
                     Text(
                         text = stringResource(id = R.string.red_cards),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterStart
                             )
                             .padding(start = 10.dp)
                     )

                     Text(
                         text = playerStatByLeague?.cards?.red.toStringOrEmpty(),
                         style = TextStyle(fontWeight = FontWeight.Bold),
                         fontSize = 18.sp,
                         modifier = Modifier
                             .align(
                                 Alignment.CenterEnd
                             )
                             .padding(end = 10.dp)
                     )
                 }
             }
         }*/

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