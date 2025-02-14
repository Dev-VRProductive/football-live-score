package com.football.score.teams.ui.detail.tabItem

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toIntOrZero
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Leagues
import com.football.model.TeamStats
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.ItemError
import com.football.ui.StatHeaderItem
import com.football.ui.StatTableItem
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.MinSpace
import designsystem.component.SmallFlagIcon
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import kotlinx.coroutines.flow.collectLatest


@Composable
fun TeamStatsScreen(
    modifier: Modifier = Modifier,
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    teamDetailViewModel.logEvent(AnalyticsEvent.TabName.STATS)

    var teamLeagueDetail = teamDetailViewModel.teamLeagueSeasons.collectAsStateWithLifecycle(null)
    if (teamLeagueDetail.value != null) {
        BaseLayout {
            TeamStatList(
                teamId = teamDetailViewModel.teamDetailInfo.teamId,
                teamLeagues = teamLeagueDetail.value!!
            )
        }

    }
}

@Composable
fun TeamStatList(
    modifier: Modifier = Modifier,
    teamId: String,
    teamLeagues: Leagues,
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    var leagueExpand by remember { mutableStateOf(false) }
    var selectedLeagueSeason by remember {
        mutableStateOf(
            Pair(
                teamLeagues.response?.firstOrNull(),
                teamLeagues.response?.firstOrNull()?.seasons?.last()
            )
        )
    }
    var teamStatsResult by remember { mutableStateOf<Result<TeamStats?>>(Result.Loading()) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(top = 10.dp, start = 5.dp, end = 5.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            F11Card(modifier = Modifier.fillMaxWidth(), onClick = {
                leagueExpand = !leagueExpand
            }) {
                SelectLeagueItem(selectedLeagueSeason)
            }
            DropdownMenu(
                expanded = leagueExpand,
                onDismissRequest = { leagueExpand = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                teamLeagues.response?.forEach { item ->
                    item?.seasons?.forEach {
                        DropdownMenuItem(
                            onClick = {
                                leagueExpand = false
                            },
                            text = {
                                SelectLeagueItem(Pair(item, it)) {
                                    selectedLeagueSeason = it
                                    leagueExpand = false
                                }
                            },
                            modifier = Modifier
                                .wrapContentHeight()
                                .background(MaterialTheme.colorScheme.onPrimary),
                        )
                    }
                }
            }
        }
        LaunchedEffect(selectedLeagueSeason) {
            selectedLeagueSeason.apply {
                teamDetailViewModel.getTeamStats(
                    teamId,
                    first?.league?.id.toIntOrDefault(),
                    second?.year.toIntOrDefault()
                ).collectLatest {
                    teamStatsResult = it
                }

            }

        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when (teamStatsResult) {
                is Result.Error -> {
                    TeamsStatsError(throwable = (teamStatsResult as Result.Error).exception, onRetry = {

                    })
                }

                is Result.Loading -> {
                    StatsLoading(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(Dp.Infinity, 100.dp)
                            .padding(5.dp) // Adjust size as needed
                    )
                }

                is Result.Success -> {
                    val data = (teamStatsResult as Result.Success).data?.response
                    if (data != null) {
                        TeamStatsList(response = data)
                    } else {
                        TeamsStatsError(onRetry = {

                        })
                    }
                }
            }
        }


        /*  */

    }

}

@Composable
private fun TeamsStatsError(throwable: Throwable?= Exception(), onRetry:()->Unit) {
    ItemError(
        type = stringResource(R.string.team),
        item = stringResource(R.string.stats),
        onRetry = onRetry,
        throwable = throwable
    )
}


@Composable
fun TeamStatsList(modifier: Modifier = Modifier, response: TeamStats.Response) {
    val points =
        response.fixtures?.wins?.home.toIntOrDefault() * 3 + response.fixtures?.draws?.home.toIntOrDefault() + response.fixtures?.wins?.away.toIntOrDefault() * 3 + response.fixtures?.draws?.away.toIntOrDefault()

    LazyColumn(Modifier.fillMaxSize()) {
        item {
            MatchStats(points, response)
        }
        item {

            Goals(points, response)
        }

        item {
            Lineup(response)
        }
        item {
            //  MatchCard(response)
        }

        item {
            CleanSheet(response)
        }
    }
}

@Composable
fun MatchCard(response: TeamStats.Response) {
    if (response.cards == null) return
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Row(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                SmallTeamIcon(
                    url = response.team?.logo.toStringOrEmpty(),
                    modifier = Modifier.size(25.dp)
                )
                MinSpace()
                Text(
                    text = stringResource(id = R.string.cards),
                )
            }
            MinSpace()
            HorizontalDivider()
            SmallSpace()
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.align(Alignment.CenterStart)) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_red_card),
                        contentDescription = "Red Card"
                    )
                    MinSpace()
                    Text(
                        text = stringResource(id = R.string.red_cards),
                        modifier = Modifier.padding(start = 5.dp),
                        fontSize = 14.sp
                    )
                }
                Row(Modifier.align(Alignment.CenterEnd)) {
                    Text(
                        text = response.cards?.red.toStringOrEmpty(),
                        modifier = Modifier.padding(start = 5.dp), fontSize = 12.sp
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {

                Row(Modifier.align(Alignment.CenterStart)) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_yellow_card),
                        contentDescription = "Yellow card"
                    )
                    MinSpace()
                    Text(
                        text = stringResource(id = R.string.yellow_cards),
                        modifier = Modifier.padding(start = 5.dp),
                        fontSize = 14.sp
                    )
                }
                Row(Modifier.align(Alignment.CenterEnd)) {
                    Text(
                        text = response.cards?.yellow.toStringOrEmpty(),
                        modifier = Modifier.padding(start = 5.dp), fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CleanSheet(response: TeamStats.Response) {
    if (response.cleanSheet == null) return
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Row(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                SmallTeamIcon(
                    url = response.team?.logo.toStringOrEmpty(),
                    modifier = Modifier.size(25.dp)
                )
                MinSpace()
                Text(
                    text = stringResource(id = R.string.cleansheet),
                )
            }
            MinSpace()
            HorizontalDivider()
            SmallSpace()
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.align(Alignment.CenterStart)) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_venue_icon),
                        contentDescription = "Home"
                    )
                    MinSpace()
                    Text(
                        text = stringResource(id = R.string.home),
                        modifier = Modifier.padding(start = 5.dp),
                        fontSize = 14.sp
                    )
                }
                Row(Modifier.align(Alignment.CenterEnd)) {
                    Text(
                        text = response.cleanSheet?.home.toStringOrEmpty(),
                        modifier = Modifier.padding(start = 5.dp), fontSize = 12.sp
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {

                Row(Modifier.align(Alignment.CenterStart)) {
                    Icon(
                        imageVector = Icons.Filled.FlightTakeoff,
                        contentDescription = "Away"
                    )
                    MinSpace()
                    Text(
                        text = stringResource(id = R.string.away),
                        modifier = Modifier.padding(start = 5.dp),
                        fontSize = 14.sp
                    )
                }
                Row(Modifier.align(Alignment.CenterEnd)) {
                    Text(
                        text = response.cleanSheet?.away.toStringOrEmpty(),
                        modifier = Modifier.padding(start = 5.dp), fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun Lineup(response: TeamStats.Response) {
    if (response.lineups.isNullOrEmpty()) return
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Row(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                SmallTeamIcon(
                    url = response.team?.logo.toStringOrEmpty(),
                    modifier = Modifier.size(25.dp)
                )
                MinSpace()
                Text(
                    text = stringResource(id = R.string.top_lineups),
                )
            }
            MinSpace()
            HorizontalDivider()
            SmallSpace()
            Box(Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.formation),
                    modifier = Modifier.align(Alignment.CenterStart),
                    fontSize = 14.sp
                )

                Text(
                    text = stringResource(R.string.games_played),
                    modifier = Modifier.align(Alignment.CenterEnd),
                    fontSize = 14.sp
                )

            }

            response.lineups?.forEach { lineup ->
                Box(Modifier.fillMaxWidth()) {
                    Row(Modifier.align(Alignment.CenterStart)) {
                        Text(
                            text = lineup?.formation.toStringOrEmpty(),
                            modifier = Modifier.padding(start = 5.dp),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(Modifier.align(Alignment.CenterEnd)) {
                        Text(
                            text = lineup?.played.toStringOrEmpty(),
                            modifier = Modifier.padding(start = 5.dp),
                            fontSize = 12.sp
                        )
                    }
                }

            }
        }
    }
}

@Composable
private fun Goals(points: Int, response: TeamStats.Response) {
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Row(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                SmallTeamIcon(
                    url = response.team?.logo.toStringOrEmpty(),
                    modifier = Modifier.size(25.dp)
                )
                MinSpace()
                Text(
                    text = stringResource(id = R.string.goals),
                )
            }
            MinSpace()
            HorizontalDivider()
            SmallSpace()
            Row(Modifier.align(Alignment.End)) {
                Text(text = stringResource(R.string.home), fontSize = 12.sp)
                MinSpace()
                Text(text = stringResource(R.string.away), fontSize = 12.sp)
            }


            Box(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.align(Alignment.CenterStart)) {
                    Text(
                        text = stringResource(id = R.string.goals_for),
                        modifier = Modifier.padding(start = 5.dp),
                        fontSize = 14.sp
                    )
                }
                Row(Modifier.align(Alignment.CenterEnd)) {
                    GoalForm(item = response.fixtures, response.goals, true)
                }
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.align(Alignment.CenterStart)) {
                    Text(
                        text = stringResource(id = R.string.goals_against),
                        modifier = Modifier.padding(start = 5.dp),
                        fontSize = 14.sp
                    )
                }
                Row(Modifier.align(Alignment.CenterEnd)) {
                    GoalForm(item = response.fixtures, response.goals, true)
                }
            }
        }
    }
}

@Composable
private fun MatchStats(points: Int, response: TeamStats.Response) {
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
            ) {
                SmallTeamIcon(
                    url = response.team?.logo.toStringOrEmpty(),
                    modifier = Modifier.size(25.dp)
                )
                MinSpace()
                Text(
                    text = stringResource(id = R.string.match_stats),
                )
            }
            MinSpace()

            HorizontalDivider()
            SmallSpace()
            Row(Modifier.align(Alignment.End)) {
                StatHeaderItem(title = "Pl")
                StatHeaderItem(title = "W")
                StatHeaderItem(title = "D")
                StatHeaderItem(title = "L")
                StatHeaderItem(title = "+/-")
                StatHeaderItem(title = "Gd")
                StatHeaderItem(title = "Pts")
            }
            SmallSpace()
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.align(Alignment.CenterStart)) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_venue_icon),
                        contentDescription = "Home"
                    )
                    MinSpace()
                    Text(
                        text = stringResource(id = R.string.home),
                        modifier = Modifier.padding(start = 5.dp),
                        fontSize = 14.sp
                    )
                }
                Row(Modifier.align(Alignment.CenterEnd)) {
                    FullForm(item = response.fixtures, response.goals, true)
                }
            }
            SmallSpace()

            Box(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.align(Alignment.CenterStart)) {
                    Icon(
                        imageVector = Icons.Filled.FlightTakeoff,
                        contentDescription = "Away"
                    )
                    MinSpace()
                    Text(
                        text = stringResource(id = R.string.away),
                        modifier = Modifier.padding(start = 5.dp),
                        fontSize = 14.sp
                    )

                }
                Row(Modifier.align(Alignment.CenterEnd)) {
                    FullForm(item = response.fixtures, response.goals, false)
                }
            }

        }
    }
}

@Composable
private fun FullForm(
    item: TeamStats.Response.Fixtures?,
    goalDiff: TeamStats.Response.Goals?,
    isHome: Boolean = false
) {
    val points =
        if (isHome) item?.wins?.home.toIntOrDefault() * 3 + item?.draws?.home.toIntOrDefault() else item?.wins?.away.toIntOrDefault() * 3 + item?.draws?.away.toIntOrDefault()
    val plusMinus = if (isHome) goalDiff?.forX?.total?.home.toStringOrEmpty().plus("-")
        .plus(goalDiff?.against?.total?.home.toStringOrEmpty()) else goalDiff?.forX?.total?.away.toStringOrEmpty()
        .plus("-").plus(goalDiff?.against?.total?.away.toStringOrEmpty())

    StatTableItem(
        modifier = Modifier
            .padding(3.dp),
        if (isHome) item?.played?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.played?.away.toIntOrDefault().toStringOrEmpty()
    )
    StatTableItem(
        modifier = Modifier
            .padding(3.dp),
        if (isHome) item?.wins?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.wins?.away.toIntOrDefault().toStringOrEmpty()
    )
    StatTableItem(
        modifier = Modifier
            .padding(3.dp),
        if (isHome) item?.draws?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.draws?.away.toIntOrDefault().toStringOrEmpty()
    )
    StatTableItem(
        modifier = Modifier
            .padding(3.dp),
        if (isHome) item?.loses?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.loses?.away.toIntOrDefault().toStringOrEmpty()
    )
    StatTableItem(
        modifier = Modifier
            .padding(3.dp),
        plusMinus
    )
    StatTableItem(
        modifier = Modifier
            .padding(3.dp),
        if (isHome) goalDiff?.forX?.total?.home.toIntOrZero()
            .minus(goalDiff?.against?.total?.home.toIntOrZero())
            .toStringOrEmpty() else goalDiff?.forX?.total?.away.toIntOrZero()
            .minus(goalDiff?.against?.total?.away.toIntOrZero()).toStringOrEmpty()
    )
    StatTableItem(
        modifier = Modifier
            .padding(3.dp),
        points.toStringOrEmpty()
    )

}

@Composable
private fun GoalForm(
    item: TeamStats.Response.Fixtures?,
    goalDiff: TeamStats.Response.Goals?,
    isHome: Boolean = false
) {

    StatTableItem(
        modifier = Modifier
            .padding(3.dp),
        if (isHome) item?.played?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.played?.away.toIntOrDefault().toStringOrEmpty()
    )
    StatTableItem(
        modifier = Modifier
            .padding(3.dp),
        if (isHome) item?.wins?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.wins?.away.toIntOrDefault().toStringOrEmpty()
    )

}


@Composable
fun SelectLeagueItem(
    selectedLeagueSeason: Pair<Leagues.Response?, Leagues.Response.Season?>
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.size(10.dp))
        SmallFlagIcon(
            url = selectedLeagueSeason.first?.country?.flag.toStringOrEmpty(),
            contentDescription = "Away",
            modifier = Modifier
                .size(25.dp)
                .align(Alignment.CenterVertically),
        )
        Spacer(modifier = Modifier.size(10.dp))

        Column(modifier = Modifier.weight(0.7f)) {
            Text(
                text = selectedLeagueSeason.first?.league?.name.toStringOrEmpty(),
                style = TextStyle(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = selectedLeagueSeason.second?.year?.minus(1)
                    .toStringOrEmpty() + "-" + selectedLeagueSeason.second?.year.toStringOrEmpty(),
                fontSize = 12.sp
            )
        }

        Icon(
            imageVector = Icons.Outlined.KeyboardArrowDown,
            contentDescription = "League",
            modifier = Modifier
                .size(20.dp)
                .align(Alignment.CenterVertically),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun StatsLoading(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(
        Color.LightGray.copy(alpha = 0.4f),
        Color.LightGray.copy(alpha = 0.1f),
        Color.LightGray.copy(alpha = 0.4f)
    )
) {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        )
    )
    LazyColumn {

        items(5) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = colors,
                            startX = translateX,
                            endX = translateX + 500f
                        ), RoundedCornerShape(4.dp)
                    )
            )
            MinSpace()
        }
    }
}

@Composable
fun SelectLeagueItem(
    selectedLeagueSeason: Pair<Leagues.Response?, Leagues.Response.Season?>,
    onClick: (Pair<Leagues.Response?, Leagues.Response.Season?>) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable {
                onClick.invoke(selectedLeagueSeason)
            }
            .padding(5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.size(10.dp))
            SmallFlagIcon(
                url = selectedLeagueSeason.first?.country?.flag.toStringOrEmpty(),
                contentDescription = "Away",
                modifier = Modifier
                    .size(25.dp)
                    .align(Alignment.CenterVertically),
            )
            Spacer(modifier = Modifier.size(10.dp))

            Column(modifier = Modifier.weight(0.7f)) {
                Text(
                    text = selectedLeagueSeason.first?.league?.name.toStringOrEmpty(),
                    style = TextStyle(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = selectedLeagueSeason.second?.year?.minus(1)
                        .toStringOrEmpty() + "-" + selectedLeagueSeason.second?.year.toStringOrEmpty(),
                    fontSize = 12.sp
                )
            }

        }
        HorizontalDivider()
    }
}