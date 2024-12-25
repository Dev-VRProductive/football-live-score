package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.common.R
import com.football.common.extensions.standingFormColor
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toTableStatus
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.Standings
import com.football.model.Team
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.HeaderItem
import designsystem.component.CommonPullToRefresh
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun TableScreen(
    modifier: Modifier = Modifier,
    onTeamClick: (Team) -> Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {

    var isRefreshing by remember { mutableStateOf(false) }
    var fixture by remember {
        mutableStateOf<FixtureDetail.Response?>(null)
    }

    LaunchedEffect(Unit) {
        matchDetailViewModel.matchDetails.collectLatest {

            when (it) {
                is Result.Error -> {

                }

                is Result.Loading -> {

                }

                is Result.Success -> {
                    fixture = it.data

                }
            }
        }
    }
    var fixtureTableResult by remember { mutableStateOf<Result<Standings>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchDetailViewModel.getStanding(
                fixture?.league?.id.toIntOrDefault(), fixture?.league?.season.toIntOrDefault()
            ).collectLatest {
                fixtureTableResult = it
                delay(1000)
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(fixture) {
        matchDetailViewModel.getStanding(
            fixture?.league?.id.toIntOrDefault(), fixture?.league?.season.toIntOrDefault()
        ).collectLatest {
            fixtureTableResult = it
        }
    }
    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (fixtureTableResult) {
            is Result.Error -> {
                Error(errorType = ErrorType.TABLES)
            }

            is Result.Success -> {
                val schedule = (fixtureTableResult as Result.Success).data
                if (schedule.response?.isEmpty() == true) {
                    Error(errorType = ErrorType.TABLES)
                } else {
                    TableListing(standing = schedule.response, onTeamClick = onTeamClick)
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TableListing(
    modifier: Modifier = Modifier,
    standing: List<Standings.Response?>? = listOf(),
    onTeamClick: (Team) -> Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var selectedOption by remember { mutableStateOf("Short") }
    var standingTypeSelected by remember { mutableStateOf(StandingType.OVERALL.string) }
    var fixture by remember { mutableStateOf(FixtureDetail.Response()) }
    LaunchedEffect(Unit) {
        matchDetailViewModel.matchDetails.collectLatest {
            if (it is Result.Success) {
                fixture = it.data
            }
        }
    }

    val options = listOf(
        stringResource(id = R.string.short_form),
        stringResource(id = R.string.full_form),
        stringResource(id = R.string.form)
    )
    LazyColumn(
        Modifier
            .fillMaxSize()
    ) {
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                SegmentedControl(
                    Modifier
                        .wrapContentWidth()
                        .align(Alignment.CenterStart),
                    options = options,
                    selectedOption = selectedOption,
                    onOptionSelected = { selectedOption = it })
                StandingType(modifier = Modifier
                    .wrapContentWidth()
                    .align(Alignment.CenterEnd),
                    onOptionSelected = { standingTypeSelected = it })
            }
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)


            ) {
                Column {
                    standing?.forEach { item ->
                        LeagueHeader(item?.league?.name.toStringOrEmpty())
                    }
                    TopHeader(selectedOption, standingTypeSelected)
                    standing?.firstOrNull { leagueStanding ->
                        leagueStanding?.league?.standings?.forEach { standingItem ->
                            standingItem.forEach {

                                TeamInfo(
                                    fixture,
                                    it,
                                    selectedOption,
                                    standingTypeSelected,
                                    onTeamClick
                                )
                            }


                        }
                        true

                    }
                }
            }

        }


    }
}

@Composable
private fun TeamInfo(
    fixture: FixtureDetail.Response,
    item: Standings.Response.League.Standing,
    selectedOption: String,
    standingTypeSelected: Int,
    onTeamClick: (Team) -> Unit
) {


        Row(
            Modifier
                .fillMaxWidth()
                .clickable {
                    item.team?.let { onTeamClick.invoke(it) }
                }
                .height(IntrinsicSize.Min)
                .background(if (fixture.teams?.home?.id == item.team?.id || fixture.teams?.away?.id == item.team?.id) MaterialTheme.colorScheme.surface else Color.Transparent)
        ) {
            VerticalDivider(
                color = item.status.toTableStatus(),
                thickness = 2.dp,
                modifier = Modifier
                    .fillMaxHeight()
                    .align(Alignment.CenterVertically)
                    .padding(bottom = 2.dp),

                )
            Text(
                text = item.rank.toStringOrEmpty(), modifier = Modifier
                    .padding(
                        start = 15.dp, end = 15.dp, top = 10.dp, bottom = 10.dp
                    )
                    .align(Alignment.CenterVertically)
            )
            AsyncImage(
                model = item.team?.logo.toStringOrEmpty(),
                modifier = Modifier
                    .size(25.dp)
                    .align(Alignment.CenterVertically),
                contentDescription = "TeamName"
            )
            Text(
                text = item.team?.name.toStringOrEmpty(),
                modifier = Modifier
                    .padding(5.dp)
                    .weight(.6f)
                    .align(Alignment.CenterVertically)
            )
            when (selectedOption) {
                "Short" -> {
                    when (standingTypeSelected) {
                        StandingType.OVERALL.string -> {
                            Row(Modifier.align(Alignment.CenterVertically)) {
                                item.all?.let { ShortForm(it, item.goalsDiff, item.points) }
                            }
                        }

                        StandingType.HOME.string -> {
                            Row(Modifier.align(Alignment.CenterVertically)) {
                                item.home?.let { ShortForm(it, item.goalsDiff, item.points) }
                            }
                        }

                        else -> {
                            Row(Modifier.align(Alignment.CenterVertically)) {
                                item.away?.let { ShortForm(it, item.goalsDiff, item.points) }
                            }
                        }
                    }
                }

                "Full" -> {
                    when (standingTypeSelected) {
                        StandingType.OVERALL.string -> {
                            Row(Modifier.align(Alignment.CenterVertically)) {
                                item.all?.let { FullForm(it, item.goalsDiff, item.points) }
                            }
                        }

                        StandingType.HOME.string -> {
                            Row(Modifier.align(Alignment.CenterVertically)) {
                                item.home?.let { FullForm(it, item.goalsDiff, item.points) }
                            }
                        }

                        else -> {
                            Row(Modifier.align(Alignment.CenterVertically)) {
                                item.away?.let { FullForm(it, item.goalsDiff, item.points) }
                            }
                        }
                    }
                }

                "Form" -> {
                    val forms = item.form?.toCharArray()
                    forms?.forEach {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .align(Alignment.CenterVertically)
                                .clip(RoundedCornerShape(6.dp))
                                .background(it.standingFormColor())
                        ) {
                            Text(
                                text = it.toString(),
                                modifier = Modifier
                                    .align(Alignment.Center),
                                textAlign = TextAlign.Center,
                                style = TextStyle(fontWeight = FontWeight.Bold, color = Color.White)
                            )
                        }
                        Spacer(modifier = Modifier.size(8.dp))
                    }
                }
            }
        }

}

@Composable
private fun LeagueHeader(league: String?) {


    Text(
        modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
        text = league.toStringOrEmpty()
    )

}

@Composable
private fun TopHeader(selectedOption: String, standingTypeSelected: Int) {


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 10.dp)
        ) {
            Text(
                text = "#", modifier = Modifier
                    .padding(10.dp)
                    .align(Alignment.CenterStart)
            )

            when (selectedOption) {
                "Short" -> {
                    Row(Modifier.align(Alignment.CenterEnd)) {
                        HeaderItem(title = "Pl")
                        HeaderItem(title = "Gd")
                        HeaderItem(title = "Pts")
                    }
                }

                "Full" -> {
                    Row(Modifier.align(Alignment.CenterEnd)) {
                        HeaderItem(title = "Pl")
                        HeaderItem(title = "W")
                        HeaderItem(title = "D")
                        HeaderItem(title = "L")
                        HeaderItem(title = "+/-")
                        HeaderItem(title = "Gd")
                        HeaderItem(title = "Pts")
                    }
                }

                "Form" -> {
                    when (standingTypeSelected) {
                        StandingType.OVERALL.string -> {
                            HeaderItem(
                                modifier = Modifier
                                    .padding(5.dp)
                                    .align(Alignment.CenterEnd),
                                stringResource(id = R.string.last_n_matches)
                            )

                        }

                        StandingType.HOME.string -> {
                            HeaderItem(
                                modifier = Modifier
                                    .padding(5.dp)
                                    .align(Alignment.CenterEnd),
                                stringResource(id = R.string.last_home_matches)
                            )
                        }

                        else -> {
                            HeaderItem(
                                modifier = Modifier
                                    .padding(5.dp)
                                    .align(Alignment.CenterEnd),
                                stringResource(id = R.string.last_away_matches)
                            )
                        }
                    }
                }
            }


    }
}

@Composable
private fun FullForm(item: Standings.Response.League.Standing.All, goalDiff: Int?, points: Int?) {
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        item?.played.toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(6.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        item?.win.toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(6.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        item?.draw.toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(6.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        item?.lose.toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(6.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        item.goals?.forX.toStringOrEmpty().plus("-").plus(item.goals?.against).toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(6.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        goalDiff.toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(6.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        points.toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(6.dp))

}

@Composable
private fun ShortForm(item: Standings.Response.League.Standing.All, goalDiff: Int?, points: Int?) {
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        item?.played.toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(8.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        goalDiff.toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(8.dp))
    HeaderItem(
        modifier = Modifier
            .padding(3.dp),
        points.toStringOrEmpty()
    )
    Spacer(modifier = Modifier.size(8.dp))
}

enum class StandingType(val string: Int) {
    OVERALL(R.string.overall), HOME(R.string.home), AWAY(R.string.away)
}


@Composable
fun StandingType(modifier: Modifier = Modifier, onOptionSelected: (Int) -> Unit) {
    var standingTypeExpanded by remember { mutableStateOf(false) }
    var standingTypeSelected by remember { mutableIntStateOf(StandingType.OVERALL.string) }
    val standingType = StandingType.entries
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)

    ) {
        Row(
            Modifier
                .padding(4.dp)
                .clickable {
                    standingTypeExpanded = !standingTypeExpanded
                }) {
            Text(
                text = stringResource(id = standingTypeSelected),
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(2.dp)
            )
            Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = "",
                modifier = Modifier.align(Alignment.CenterVertically)
            )

        }
        DropdownMenu(
            expanded = standingTypeExpanded,
            onDismissRequest = { standingTypeExpanded = false },
            modifier = modifier.wrapContentWidth()
        ) {
            standingType.forEach { item ->
                DropdownMenuItem(onClick = {
                    standingTypeExpanded = false
                    standingTypeSelected = item.string
                    onOptionSelected.invoke(item.string)
                }, modifier = Modifier.fillMaxWidth(), text = {
                    Text(
                        text = stringResource(id = item.string)
                    )
                })
            }
        }
    }
}

@Preview
@Composable
fun SegmentedControlPreview() {
    var selectedOption by remember { mutableStateOf("Short") }
    val options = listOf(
        stringResource(id = R.string.short_form),
        stringResource(id = R.string.full_form),
        stringResource(id = R.string.form)
    )

    SegmentedControl(modifier = Modifier,
        options = options,
        selectedOption = selectedOption,
        onOptionSelected = { selectedOption = it })
}

@Composable
fun SegmentedControl(
    modifier: Modifier,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    Card {
        Row(
            modifier = modifier
                .background(
                    MaterialTheme.colorScheme.inverseOnSurface, shape = RoundedCornerShape(16.dp)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                Button(
                    modifier = Modifier.height(30.dp),
                    onClick = { onOptionSelected(option) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) Color.Gray else Color.Transparent,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 4.dp, horizontal = 16.dp),
                ) {
                    Text(
                        text = option,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}