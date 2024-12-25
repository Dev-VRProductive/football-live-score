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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toStringOrHypen
import com.football.common.result.Result
import com.football.model.Leagues
import com.football.model.TeamStats
import com.football.score.teams.ui.detail.TeamDetailViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.component.NiaBackground
import designsystem.component.SmallFlagIcon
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
                    TeamStatList(teamId = teamId, teamLeagues = (teamLeagueDetail as Result.Success<Leagues>).data)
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
fun TeamStatList(modifier: Modifier = Modifier,teamId: String, teamLeagues: Leagues,teamDetailViewModel: TeamDetailViewModel= hiltViewModel()) {
    var leagueExpand by remember { mutableStateOf(false) }
    var selectedLeague by remember { mutableStateOf(teamLeagues.response?.firstOrNull()) }
    var selectedSeason by remember { mutableStateOf(teamLeagues.response?.firstOrNull()?.seasons?.firstOrNull()) }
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
            Card (onClick = {
                leagueExpand = !leagueExpand
            }){
                SelectLeagueItem(selectedLeague, selectedSeason)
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
                            SelectLeagueItem(item, it) {
                                selectedLeague = item
                                selectedSeason = it.second
                                leagueExpand=false
                            }
                        })
                    }
                }
            }
        }
        LaunchedEffect(Unit) {
            teamDetailViewModel.getTeamStats(teamId,selectedLeague?.league?.id?:0,selectedSeason?.year?:0).collectLatest {
                teamStatsResult=it
            }
        }

            Box(modifier = Modifier.fillMaxSize()){
                when(teamStatsResult){
                    is Result.Error -> {
                        Error(modifier = Modifier.align(Alignment.Center),errorType = ErrorType.STATS)
                    }
                    is Result.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center),)
                    }
                    is Result.Success -> {
                        val data= (teamStatsResult as Result.Success).data?.response
                        if (data!=null){
                            TeamStatList(data)
                        }else{
                            Error(modifier = Modifier.align(Alignment.Center),errorType = ErrorType.STATS)
                        }
                    }
                }
            }



        /*  */

    }

}

@Composable
fun TeamStatList(response: TeamStats.Response) {
    Column {

        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(Color.Gray),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Box(
                modifier = Modifier
                    .weight(1f)

            )
            Text(
                text = stringResource(id = R.string.home).uppercase(Locale.getDefault()),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                ,
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),

                )
            Text(
                text = stringResource(id = R.string.away).uppercase(Locale.getDefault()),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
            Text(
                text = stringResource(id = R.string.all).uppercase(Locale.getDefault()),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.games_played),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .padding(start = 5.dp)
                ,
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )
            Text(
                text = response.fixtures?.played?.home.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),

                )
            Text(
                text = response.fixtures?.played?.away.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
            Text(
                text = response.fixtures?.played?.total.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.wins),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .padding(start = 5.dp)
                ,
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )
            Text(
                text = response.fixtures?.wins?.home.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),

                )
            Text(
                text = response.fixtures?.wins?.away.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
            Text(
                text = response.fixtures?.wins?.total.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.draws),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .padding(start = 5.dp)
                ,
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )
            Text(
                text = response.fixtures?.draws?.home.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),

                )
            Text(
                text = response.fixtures?.draws?.away.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
            Text(
                text = response.fixtures?.draws?.total.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.loss),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .padding(start = 5.dp),
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )
            Text(
                text = response.fixtures?.loses?.home.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),

                )
            Text(
                text = response.fixtures?.loses?.away.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
            Text(
                text = response.fixtures?.loses?.total.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(Color.Gray),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.goals),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .padding(start = 5.dp),
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )
            Box(
                modifier = Modifier
                    .weight(1f)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
            )

        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.goals_for),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .padding(start = 5.dp),
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )

            Text(
                text = response.goals?.forX?.total?.home.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),

                )
            Text(
                text = response.goals?.forX?.total?.away.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
            Text(
                text = response.goals?.forX?.total?.total.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.goals_against),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .padding(start = 5.dp),
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )

            Text(
                text = response.goals?.against?.total?.home.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),

                )
            Text(
                text = response.goals?.against?.total?.away.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
            Text(
                text = response.goals?.against?.total?.total.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(Color.Gray),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.goals_average),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 5.dp)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )
            Box(
                modifier = Modifier
                    .weight(1f)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
            )

        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.goals_for),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .padding(start = 5.dp),
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )
            Text(
                text = response.goals?.forX?.average?.home.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),

                )
            Text(
                text = response.goals?.forX?.average?.away.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
            Text(
                text = response.goals?.forX?.average?.total.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.goals_against),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .padding(start = 5.dp),
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )

            Text(
                text = response.goals?.against?.average?.home.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),

                )
            Text(
                text = response.goals?.against?.average?.away.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
            Text(
                text = response.goals?.against?.average?.total.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(Color.Gray),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.discipline),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 5.dp)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )
            Box(
                modifier = Modifier
                    .weight(1f)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
            )

        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.yellow_cards),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .padding(start = 5.dp),
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )
            Text(
                text = response.goals?.forX?.average?.home.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),

                )
            Text(
                text = response.goals?.forX?.average?.away.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
            Text(
                text = response.goals?.forX?.average?.total.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            Text(
                text = stringResource(id = R.string.goals_against),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .padding(start = 5.dp),
                style = TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Start),

                )

            Text(
                text = response.goals?.against?.average?.home.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),

                )
            Text(
                text = response.goals?.against?.average?.away.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
            Text(
                text = response.goals?.against?.average?.total.toStringOrHypen(),
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
        }
    }
}

@Composable
private fun SelectLeagueItem(
    selectedLeague: Leagues.Response?,
    selectedSeason: Leagues.Response.Season?,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(8.dp)
            ) {
        Spacer(modifier = Modifier.size(10.dp))
        SmallFlagIcon(
            url =  selectedLeague?.country?.flag.toStringOrEmpty(),
            contentDescription = "Away",
            modifier = Modifier
                .size(25.dp)
                .align(Alignment.CenterVertically),
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(text = "${selectedLeague?.league?.name.toStringOrEmpty()} (${selectedSeason?.year?.minus(1)
            .toStringOrEmpty() + "-" + selectedSeason?.year.toStringOrEmpty()})")
        Image(
            imageVector = Icons.Outlined.KeyboardArrowDown,
            colorFilter = ColorFilter.tint(Color.White),
            contentDescription = "League",
            modifier = Modifier
                .size(15.dp)
                .align(Alignment.CenterVertically)
        )
    }
}
@Composable
private fun SelectLeagueItem(
    selectedLeague: Leagues.Response?,
    selectedSeason: Leagues.Response.Season?,
    onClick: (Pair<Leagues.Response?, Leagues.Response.Season?>) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(5.dp)
            .clickable {
                onClick.invoke(Pair(selectedLeague, selectedSeason))
            }
            ) {
        Spacer(modifier = Modifier.size(10.dp))
        SmallFlagIcon(
            url =  selectedLeague?.country?.flag.toStringOrEmpty(),
            contentDescription = "Away",
            modifier = Modifier
                .size(25.dp)
                .align(Alignment.CenterVertically),
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(text = "${selectedLeague?.league?.name.toStringOrEmpty()} (${selectedSeason?.year?.minus(1)
            .toStringOrEmpty() + "-" + selectedSeason?.year.toStringOrEmpty()})")
    }
}