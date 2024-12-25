package com.football.score.teams.ui.detail.tabItem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.common.R
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toIntOrZero
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toStringOrHypen
import com.football.common.result.Result
import com.football.model.Leagues
import com.football.model.Standings
import com.football.model.TeamStats
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.HeaderItem
import designsystem.component.SmallFlagIcon
import designsystem.component.SmallSpace
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale


@Composable
fun TeamStatsScreen(
    modifier: Modifier = Modifier,
    teamId: String,
    teamDetailViewModel: TeamDetailViewModel = hiltViewModel()
) {
    var teamLeagueDetail by remember {
        mutableStateOf<Result<Leagues>>(Result.Loading())
    }

    LaunchedEffect(Unit) {
        teamDetailViewModel.teamLeagueSeasons.collectLatest {
            teamLeagueDetail = it
        }
    }

    when (teamLeagueDetail) {
        is Result.Success -> {
            FootballTheme {
                Surface {
                    TeamStatList(
                        teamId = teamId,
                        teamLeagues = (teamLeagueDetail as Result.Success<Leagues>).data
                    )
                }
            }
        }

        is Result.Error -> {

        }

        is Result.Loading -> {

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
        mutableStateOf(Pair(teamLeagues.response?.firstOrNull(),teamLeagues.response?.firstOrNull()?.seasons?.firstOrNull()))
    }
    var teamStatsResult by remember { mutableStateOf<Result<TeamStats?>>(Result.Loading()) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(top = 10.dp, bottom = 40.dp, start = 5.dp, end = 5.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
        ) {
            Card(onClick = {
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
                        DropdownMenuItem(onClick = {
                            leagueExpand = false
                        }, text = {
                            SelectLeagueItem(Pair(item,it)) {
                                selectedLeagueSeason= it
                                leagueExpand = false
                            }
                        })
                    }
                }
            }
        }
        LaunchedEffect(selectedLeagueSeason) {
            selectedLeagueSeason.apply {
                teamDetailViewModel.getTeamStats(
                    teamId,
                    first?.league?.id.toIntOrDefault() ,
                    second?.year.toIntOrDefault()
                ).collectLatest {
                    teamStatsResult = it
                }

            }

        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (teamStatsResult) {
                is Result.Error -> {
                    Error(modifier = Modifier.align(Alignment.Center), errorType = ErrorType.STATS)
                }

                is Result.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is Result.Success -> {
                    val data = (teamStatsResult as Result.Success).data?.response
                    if (data != null) {
                        TeamStatsList(response = data)
                    } else {
                        Error(
                            modifier = Modifier.align(Alignment.Center),
                            errorType = ErrorType.STATS
                        )
                    }
                }
            }
        }


        /*  */

    }

}

@Composable
fun TeamStatsList(modifier: Modifier = Modifier, response: TeamStats.Response) {
    val points =
        response.fixtures?.wins?.home.toIntOrDefault() * 3 + response.fixtures?.draws?.home.toIntOrDefault() + response.fixtures?.wins?.away.toIntOrDefault() * 3 + response.fixtures?.draws?.away.toIntOrDefault()

    LazyColumn {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp), elevation =
                CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
            ) {
                Column(Modifier.padding(10.dp)) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(id = R.string.points),
                            modifier = Modifier.align(Alignment.CenterStart)
                        )
                        Text(
                            text = points.toString(),
                            modifier = Modifier.align(Alignment.CenterEnd)
                        )
                    }
                    HorizontalDivider()
                    Row(Modifier.align(Alignment.End)) {
                        HeaderItem(title = "Pl")
                        HeaderItem(title = "W")
                        HeaderItem(title = "D")
                        HeaderItem(title = "L")
                        HeaderItem(title = "+/-")
                        HeaderItem(title = "Gd")
                        HeaderItem(title = "Pts")
                    }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.align(Alignment.CenterStart)) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_venue_icon),
                                contentDescription = "Home"
                            )
                            SmallSpace()
                            Text(
                                text = stringResource(id = R.string.home),
                                modifier = Modifier.padding(start = 5.dp)
                            )
                        }
                        Row(Modifier.align(Alignment.CenterEnd)) {
                            FullForm(item = response.fixtures, response.goals, true)
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.align(Alignment.CenterStart)) {
                            Icon(
                                imageVector = Icons.Filled.FlightTakeoff,
                                contentDescription = "Away"
                            )
                            SmallSpace()
                            Text(
                                text = stringResource(id = R.string.away),
                                modifier = Modifier.padding(start = 5.dp)
                            )

                        }
                        Row(Modifier.align(Alignment.CenterEnd)) {
                            FullForm(item = response.fixtures, response.goals, false)
                        }
                    }

                }
            }
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp), elevation =
                CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
            ) {
                Column(Modifier.padding(10.dp)) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(id = R.string.goals),
                            modifier = Modifier.align(Alignment.CenterStart)
                        )
                        Text(
                            text = points.toString(),
                            modifier = Modifier.align(Alignment.CenterEnd)
                        )
                    }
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

    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        if (isHome) item?.played?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.played?.away.toIntOrDefault().toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(6.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        if (isHome) item?.wins?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.wins?.away.toIntOrDefault().toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(6.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        if (isHome) item?.draws?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.draws?.away.toIntOrDefault().toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(6.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        if (isHome) item?.loses?.home.toIntOrDefault()
            .toStringOrEmpty() else item?.loses?.away.toIntOrDefault().toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(6.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        plusMinus
    )
    Spacer(modifier = Modifier.size(6.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        if (isHome) goalDiff?.forX?.total?.home.toIntOrZero()
            .minus(goalDiff?.against?.total?.home.toIntOrZero())
            .toStringOrEmpty() else goalDiff?.forX?.total?.away.toIntOrZero()
            .minus(goalDiff?.against?.total?.away.toIntOrZero()).toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(6.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        points.toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(2.dp))

}


@Composable
private fun SelectLeagueItem(
    selectedLeagueSeason: Pair<Leagues.Response?, Leagues.Response.Season?>
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(10.dp)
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
                    .toStringOrEmpty() + "-" + selectedLeagueSeason.second?.year.toStringOrEmpty()
            )
        }

        Image(
            imageVector = Icons.Outlined.KeyboardArrowDown,
            contentDescription = "League",
            modifier = Modifier
                .size(15.dp)
                .align(Alignment.CenterVertically)
        )
    }
}

@Composable
private fun SelectLeagueItem(
    selectedLeagueSeason: Pair<Leagues.Response?, Leagues.Response.Season?>,
    onClick: (Pair<Leagues.Response?,Leagues.Response.Season?>) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(5.dp)
            .clickable {
                onClick.invoke(selectedLeagueSeason)
            }) {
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
                    .toStringOrEmpty() + "-" + selectedLeagueSeason.second?.year.toStringOrEmpty()
            )
        }

    }
}