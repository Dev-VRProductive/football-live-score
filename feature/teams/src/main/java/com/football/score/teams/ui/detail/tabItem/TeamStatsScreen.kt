package com.football.score.teams.ui.detail.tabItem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.RedColor
import com.football.common.extensions.standingFormColor
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toIntOrZero
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Leagues
import com.football.model.TeamStats
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.CompactHeaderItem
import com.football.ui.CompactTableItem
import com.football.ui.ItemError
import com.football.ui.StatTableItem
import designsystem.F11Card
import designsystem.component.BaseLayout
import designsystem.component.MinSpace
import designsystem.component.SmallFlagIcon
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.component.StatsLoading
import designsystem.component.debounceClick
import designsystem.theme.FootballTheme
import designsystem.theme.GoalColor
import designsystem.theme.YellowCardColor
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
                    TeamsStatsError(
                        throwable = (teamStatsResult as Result.Error).exception,
                        onRetry = {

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
private fun TeamsStatsError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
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
            TeamForm(response.form)
        }
        item {
            Goals(points, response)
        }

        item {
            LineupSection(response)
        }
        item {
            BiggestSummary(response.biggest)
        }
        item {
            PenaltySummary(response.penalty)
        }
        item {
            FailedToScore(response)
        }
        item {
            GoalDistribution(response.goals)
        }
        item {
            CardDistribution(response.cards)
        }
        item {
            //  MatchCard(response)
        }

        item {
            CleanSheetSection(response)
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
private fun CleanSheetSection(response: TeamStats.Response) {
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
                    fontWeight = FontWeight.Bold
                )
            }
            MinSpace()
            HorizontalDivider()
            SmallSpace()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val cleanSheet = response.cleanSheet ?: return@F11Card
                StatRatioChart(
                    label = "Home",
                    value = cleanSheet.home ?: 0,
                    total = response.fixtures?.played?.home ?: 0,
                    color = GoalColor
                )
                StatRatioChart(
                    label = "Away",
                    value = cleanSheet.away ?: 0,
                    total = response.fixtures?.played?.away ?: 0,
                    color = GoalColor
                )
                StatRatioChart(
                    label = "Total",
                    value = cleanSheet.total ?: 0,
                    total = response.fixtures?.played?.total ?: 0,
                    color = GoalColor
                )
            }
        }
    }
}

@Composable
private fun LineupSection(response: TeamStats.Response) {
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
            GoalStatRow(
                label = stringResource(id = R.string.goals_for),
                homeValue = response.goals?.forX?.total?.home.toIntOrZero(),
                awayValue = response.goals?.forX?.total?.away.toIntOrZero(),
                color = GoalColor
            )
            SmallSpace()
            GoalStatRow(
                label = stringResource(id = R.string.goals_against),
                homeValue = response.goals?.against?.total?.home.toIntOrZero(),
                awayValue = response.goals?.against?.total?.away.toIntOrZero(),
                color = RedColor
            )
        }
    }
}

@Composable
private fun GoalStatRow(
    label: String,
    homeValue: Int,
    awayValue: Int,
    color: Color
) {
    val total = (homeValue + awayValue).coerceAtLeast(1).toFloat()
    val homeRatio = homeValue / total

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Row {
                Text(text = homeValue.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = " / ",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(text = awayValue.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
        MinSpace()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                    RoundedCornerShape(4.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(homeRatio)
                    .height(8.dp)
                    .background(color, RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
            )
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
        Column(Modifier.padding(15.dp)) {
            // Top Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.points),
                        style = TextStyle(
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
                Text(
                    text = points.toString(),
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }

            SmallSpace()
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
            SmallSpace()

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.weight(0.25f))
                Row(Modifier.weight(0.75f), horizontalArrangement = Arrangement.SpaceBetween) {
                    CompactHeaderItem(title = "Pl", modifier = Modifier.weight(1f))
                    CompactHeaderItem(title = "W", modifier = Modifier.weight(1f))
                    CompactHeaderItem(title = "D", modifier = Modifier.weight(1f))
                    CompactHeaderItem(title = "L", modifier = Modifier.weight(1f))
                    CompactHeaderItem(title = "+/-", modifier = Modifier.weight(1.5f))
                    CompactHeaderItem(title = "GD", modifier = Modifier.weight(1f))
                    CompactHeaderItem(title = "Pts", modifier = Modifier.weight(1f))
                }
            }
            MinSpace()
            // Home Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(Modifier.weight(0.25f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_venue_icon),
                        contentDescription = "Home",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(id = R.string.home),
                        modifier = Modifier.padding(start = 8.dp),
                        fontSize = 13.sp
                    )
                }
                Row(Modifier.weight(0.75f), horizontalArrangement = Arrangement.SpaceBetween) {
                    CompactRowData(
                        item = response.fixtures,
                        goalDiff = response.goals,
                        isHome = true
                    )
                }
            }
            MinSpace()
            // Away Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(Modifier.weight(0.25f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.FlightTakeoff,
                        contentDescription = "Away",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(id = R.string.away),
                        modifier = Modifier.padding(start = 8.dp),
                        fontSize = 13.sp
                    )
                }
                Row(Modifier.weight(0.75f), horizontalArrangement = Arrangement.SpaceBetween) {
                    CompactRowData(
                        item = response.fixtures,
                        goalDiff = response.goals,
                        isHome = false
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.CompactRowData(
    item: TeamStats.Response.Fixtures?,
    goalDiff: TeamStats.Response.Goals?,
    isHome: Boolean = false
) {
    val points =
        if (isHome) item?.wins?.home.toIntOrDefault() * 3 + item?.draws?.home.toIntOrDefault() else item?.wins?.away.toIntOrDefault() * 3 + item?.draws?.away.toIntOrDefault()
    val plusMinus = if (isHome) goalDiff?.forX?.total?.home.toStringOrEmpty().plus("-")
        .plus(goalDiff?.against?.total?.home.toStringOrEmpty()) else goalDiff?.forX?.total?.away.toStringOrEmpty()
        .plus("-").plus(goalDiff?.against?.total?.away.toStringOrEmpty())

    val gd = if (isHome) goalDiff?.forX?.total?.home.toIntOrZero()
        .minus(goalDiff?.against?.total?.home.toIntOrZero())
        .toStringOrEmpty() else goalDiff?.forX?.total?.away.toIntOrZero()
        .minus(goalDiff?.against?.total?.away.toIntOrZero()).toStringOrEmpty()

    CompactTableItem(
        title = if (isHome) item?.played?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.played?.away.toIntOrDefault().toStringOrEmpty(),
        modifier = Modifier.weight(1f)
    )
    CompactTableItem(
        title = if (isHome) item?.wins?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.wins?.away.toIntOrDefault().toStringOrEmpty(),
        modifier = Modifier.weight(1f)
    )
    CompactTableItem(
        title = if (isHome) item?.draws?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.draws?.away.toIntOrDefault().toStringOrEmpty(),
        modifier = Modifier.weight(1f)
    )
    CompactTableItem(
        title = if (isHome) item?.loses?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.loses?.away.toIntOrDefault().toStringOrEmpty(),
        modifier = Modifier.weight(1f)
    )
    CompactTableItem(title = plusMinus, modifier = Modifier.weight(1.5f))
    CompactTableItem(title = gd, modifier = Modifier.weight(1f))
    CompactTableItem(title = points.toStringOrEmpty(), modifier = Modifier.weight(1f))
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
        title = if (isHome) item?.played?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.played?.away.toIntOrDefault().toStringOrEmpty()
    )
    StatTableItem(
        modifier = Modifier
            .padding(3.dp),
        title = if (isHome) item?.wins?.home.toIntOrDefault()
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
fun SelectLeagueItem(
    selectedLeagueSeason: Pair<Leagues.Response?, Leagues.Response.Season?>,
    onClick: (Pair<Leagues.Response?, Leagues.Response.Season?>) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .debounceClick {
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

@Composable
fun TeamForm(form: String?) {
    if (form.isNullOrEmpty()) return
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Column(Modifier.padding(15.dp)) {
            Text(
                text = stringResource(id = R.string.form),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            MinSpace()
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
            SmallSpace()
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                items(form.toList()) { char ->
                    ModernFormChip(it = char)
                }
            }
        }
    }
}

@Composable
fun ModernFormChip(it: Char) {
    Box(
        modifier = Modifier
            .padding(4.dp)
            .size(28.dp)
            .background(it.standingFormColor(), RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = it.toString(),
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                fontSize = 12.sp
            )
        )
    }
}

@Composable
fun BiggestSummary(biggest: TeamStats.Response.Biggest?) {
    if (biggest == null) return
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Text(
                text = "Streaks & Biggest Results",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontWeight = FontWeight.Bold
            )
            MinSpace()
            HorizontalDivider()
            SmallSpace()

            // Streaks
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StreakItem("Wins", biggest.streak?.wins)
                StreakItem("Draws", biggest.streak?.draws)
                StreakItem("Loses", biggest.streak?.loses)
            }
            SmallSpace()
            HorizontalDivider()
            SmallSpace()

            // Biggest Results
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Biggest Win", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Home: ${biggest.wins?.home ?: "-"}", fontSize = 12.sp)
                    Text("Away: ${biggest.wins?.away ?: "-"}", fontSize = 12.sp)
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        "Biggest Loss",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = RedColor
                    )
                    Text("Home: ${biggest.loses?.home ?: "-"}", fontSize = 12.sp)
                    Text("Away: ${biggest.loses?.away ?: "-"}", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun StreakItem(label: String, value: Int?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 12.sp)
        Text(text = value?.toString() ?: "0", fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PenaltySummary(penalty: TeamStats.Response.Penalty?) {
    if (penalty == null) return
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Text(
                text = "Penalties",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontWeight = FontWeight.Bold
            )
            MinSpace()
            HorizontalDivider()
            SmallSpace()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Scored", fontSize = 12.sp)
                    Text(
                        "${penalty.scored?.total ?: 0} (${penalty.scored?.percentage ?: "0%"})",
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Missed", fontSize = 12.sp)
                    Text("${penalty.missed?.total ?: 0}", fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total", fontSize = 12.sp)
                    Text("${penalty.total ?: 0}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FailedToScore(response: TeamStats.Response) {
    val failedToScore = response.failedToScore ?: return
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Text(
                text = "Failed to Score",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontWeight = FontWeight.Bold
            )
            MinSpace()
            HorizontalDivider()
            SmallSpace()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatRatioChart(
                    label = "Home",
                    value = failedToScore.home ?: 0,
                    total = response.fixtures?.played?.home ?: 0,
                    color = RedColor
                )
                StatRatioChart(
                    label = "Away",
                    value = failedToScore.away ?: 0,
                    total = response.fixtures?.played?.away ?: 0,
                    color = RedColor
                )
                StatRatioChart(
                    label = "Total",
                    value = failedToScore.total ?: 0,
                    total = response.fixtures?.played?.total ?: 0,
                    color = RedColor
                )
            }
        }
    }
}

@Composable
fun StatValueItem(label: String, value: Int?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 12.sp)
        Text(text = value?.toString() ?: "0", fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun GoalDistribution(goals: TeamStats.Response.Goals?) {
    if (goals == null) return
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Text(
                text = "Goal Distribution by Minute",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontWeight = FontWeight.Bold
            )
            MinSpace()
            HorizontalDivider()
            SmallSpace()
            DistributionChart(goals.forX?.minute, color = GoalColor)
        }
    }
}

@Composable
fun CardDistribution(cards: TeamStats.Response.Cards?) {
    if (cards == null) return
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Text(
                text = "Yellow Card Distribution",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontWeight = FontWeight.Bold
            )
            MinSpace()
            HorizontalDivider()
            SmallSpace()
            DistributionChart(cards.yellow, color = YellowCardColor)
        }
    }
}

@Composable
fun DistributionChart(minute: TeamStats.Minute?, color: Color) {
    if (minute == null) return
    val segments = listOf(
        "0-15" to (minute.x015?.total ?: 0),
        "16-30" to (minute.x1630?.total ?: 0),
        "31-45" to (minute.x3145?.total ?: 0),
        "46-60" to (minute.x4660?.total ?: 0),
        "61-75" to (minute.x6175?.total ?: 0),
        "76-90" to (minute.x7690?.total ?: 0),
        "91-105" to (minute.x91105?.total ?: 0)
    ).filter { it.second > 0 }

    if (segments.isEmpty()) {
        Text(
            text = "No data available",
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    val maxVal = segments.maxOf { it.second }.toFloat()

    Column(Modifier.padding(vertical = 8.dp)) {
        segments.forEach { (label, count) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    modifier = Modifier.width(50.dp),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .background(
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                            RoundedCornerShape(4.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (maxVal > 0) count / maxVal else 0.1f)
                            .height(8.dp)
                            .background(color, RoundedCornerShape(4.dp))
                    )
                }

                Text(
                    text = count.toString(),
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .width(20.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun StatRatioChart(label: String, value: Int, total: Int, color: Color) {
    val percentage = if (total > 0) (value.toFloat() / total.toFloat()) else 0f

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 6.dp.toPx()
                drawArc(
                    color = color.copy(alpha = 0.15f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = strokeWidth,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                )
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * percentage,
                    useCenter = false,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = strokeWidth,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                )
            }
            Text(
                text = "${(percentage * 100).toInt()}%",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        SmallSpace()
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = "$value/$total",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun DistributionTable(minute: TeamStats.Minute?) {
    // Legacy mapping kept for backward compatibility if needed, but and replaced by DistributionChart in primary UI.
    if (minute == null) return
    val segments = listOf(
        "0-15" to minute.x015,
        "16-30" to minute.x1630,
        "31-45" to minute.x3145,
        "46-60" to minute.x4660,
        "61-75" to minute.x6175,
        "76-90" to minute.x7690,
        "91-105" to minute.x91105
    )

    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "Minute",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                "Total",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Text(
                "%",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }
        segments.forEach { (label, data) ->
            if (data?.total != null) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Text(
                        data.total.toString(),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        data.percentage ?: "0%",
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "TeamStats Loading (Light)", showBackground = true)
@Preview(
    name = "TeamStats Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun TeamStatsLoadingPreview() {
    FootballTheme {
        Surface {
            designsystem.component.BaseLayout {
                StatsLoading(
                    modifier = androidx.compose.ui.Modifier.padding(5.dp)
                )
            }
        }
    }
}