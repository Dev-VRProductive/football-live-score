package com.football.score.player.ui.detail.tabItem

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.football.common.extensions.toStringOrEmpty
import com.football.model.PlayerStatistics
import com.football.score.player.ui.detail.PlayerDetailViewModel
import com.football.ui.Error
import com.football.common.R
import com.football.common.extensions.toIntOrZero
import com.football.common.extensions.toStringOrHypen
import designsystem.component.CommonPullToRefresh
import designsystem.component.LineSeparator
import kotlinx.coroutines.launch

@Composable
fun PlayerStatsScreen(
    teamid: Int,
    modifier: Modifier = Modifier,
    viewModel: PlayerDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val selectedYear = viewModel.selectedYear.collectAsStateWithLifecycle(2024)
    val profileState = viewModel.profileState.collectAsStateWithLifecycle(initialValue = null)

    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            selectedYear.value?.let {
                viewModel.loadProfileStats(teamid, it)
                isRefreshing = false

            }
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        isRefreshing = false
        if (profileState.value != null) {
            TeamStats(modifier = modifier, profileState.value)
        } else {
            Error()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TeamStats(modifier: Modifier = Modifier, response: PlayerStatistics.Response?) {
    var leagueExpand by remember { mutableStateOf(false) }
    var playerStatByLeague by remember { mutableStateOf(response?.statistics?.firstOrNull()) }


    LazyColumn(Modifier.fillMaxSize()) {
        stickyHeader {

            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .background(MaterialTheme.colorScheme.background)
                    .clickable {
                        leagueExpand = !leagueExpand
                    }) {
                AsyncImage(
                    model = playerStatByLeague?.league?.logo.toStringOrEmpty(),
                    contentDescription = "Photo",
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .align(Alignment.CenterStart)
                )
                Spacer(modifier = Modifier.size(15.dp))
                Text(
                    text = playerStatByLeague?.league?.name.toStringOrEmpty().plus(" ")
                        .plus(playerStatByLeague?.league?.season),
                    modifier = Modifier.align(Alignment.Center)
                )
                Icon(
                    Icons.Default.KeyboardArrowDown,
                    contentDescription = "",
                    modifier = Modifier.align(Alignment.CenterEnd)
                )

            }
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
            ) {
                DropdownMenu(
                    expanded = leagueExpand,
                    onDismissRequest = { leagueExpand = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    response?.statistics?.forEach { item ->
                        DropdownMenuItem(onClick = {
                            leagueExpand = false
                            playerStatByLeague = item
                        }, modifier = Modifier
                            .fillMaxWidth(), text = {


                            Box(Modifier.fillMaxWidth()) {
                                AsyncImage(
                                    model = item?.league?.logo.toStringOrEmpty(),
                                    contentDescription = "Photo",
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .align(Alignment.CenterStart)
                                )
                                Spacer(modifier = Modifier.size(15.dp))
                                Text(
                                    text = item?.league?.name.toStringOrEmpty().plus(" ")
                                        .plus(item?.league?.season),
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }

                        })
                    }
                }
            }
        }
        item {
            Card(
                Modifier.padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
            ) {

                Column {
                    Row(Modifier.padding(top = 10.dp, bottom = 10.dp)) {
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = playerStatByLeague?.goals?.total.toIntOrZero().toString())
                            Text(text = stringResource(id = R.string.goals))
                        }
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = playerStatByLeague?.goals?.assists.toIntOrZero().toString())
                            Text(text = stringResource(id = R.string.assists))
                        }
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = playerStatByLeague?.games?.rating.toStringOrHypen(),
                                modifier = Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.background,
                                        shape = RoundedCornerShape(2.dp)
                                    )
                                    .padding(2.dp)
                            )
                            Text(text = stringResource(id = R.string.rating))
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
                            Text(text = stringResource(id = R.string.matches))
                        }
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = playerStatByLeague?.games?.minutes.toIntOrZero().toString())
                            Text(text = stringResource(id = R.string.minutes_played))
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