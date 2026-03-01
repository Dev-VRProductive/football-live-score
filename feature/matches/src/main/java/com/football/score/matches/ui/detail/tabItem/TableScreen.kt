package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toTableStatus
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.Standings
import com.football.model.navigation.TeamNav
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.Form
import com.football.ui.HeaderItem
import com.football.ui.ItemError
import com.football.ui.SegmentedControl
import com.football.ui.TableItem
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.FootImage
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.component.TableLoading
import designsystem.component.debounceClick
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun TableScreen(
    modifier: Modifier = Modifier,
    onTeamClick: (TeamNav) -> Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {

    var isRefreshing by remember { mutableStateOf(false) }
    var fixture by remember {
        mutableStateOf<FixtureDetail.Response?>(null)
    }
    matchDetailViewModel.logEvent(AnalyticsEvent.TabName.TABLE)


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
                TableError(
                    onRetry = onRefresh,
                    throwable = (fixtureTableResult as Result.Error).exception
                )
            }

            is Result.Success -> {
                val schedule = (fixtureTableResult as Result.Success).data
                if (schedule.response?.isEmpty() == true) {
                    TableError(onRetry = onRefresh)
                } else {
                    TableListing(
                        standing = schedule.response,
                        onTeamClick = onTeamClick,
                        fixtureDetail = fixture,
                    )
                }
            }

            is Result.Loading -> {
                TableLoading(
                    modifier = Modifier
                        .padding(5.dp) // Adjust size as needed
                )
            }
        }
    }
}

@Composable
private fun TableError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
    ItemError(
        type = stringResource(R.string.match),
        item = stringResource(R.string.table),
        onRetry = onRetry,
        throwable = throwable
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TableListing(
    modifier: Modifier = Modifier,
    standing: List<Standings.Response?>? = listOf(),
    onTeamClick: (TeamNav) -> Unit,
    fixtureDetail: FixtureDetail.Response? = null,
    teamId: String? = null
) {
    var selectedOption by remember { mutableStateOf("") }
    var standingTypeSelected by remember { mutableIntStateOf(StandingType.OVERALL.string) }
    if (selectedOption.isEmpty()) {
        selectedOption = stringResource(R.string.short_form)
    }

    val options = listOf(
        stringResource(id = R.string.short_form),
        stringResource(id = R.string.full_form),
        stringResource(id = R.string.form)
    )
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(top = 8.dp, bottom = 8.dp, start = 8.dp, end = 8.dp),
    ) {
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 8.dp)
            ) {
                SegmentedControl(
                    modifier = Modifier
                        .wrapContentWidth()
                        .align(Alignment.CenterStart),
                    options = options,
                    selectedOption = selectedOption,
                    onOptionSelected = { selectedOption = it })
                StandingType(
                    modifier = Modifier
                        .wrapContentWidth()
                        .align(Alignment.CenterEnd),
                    onOptionSelected = { standingTypeSelected = it })
            }
        }
        item {
            standing?.forEach { standingResponse ->
                if (standingResponse?.league?.standings?.size.toIntOrDefault() > 1) {
                    standingResponse?.league?.standings?.forEach { standingList ->
                        Column {
                            F11Card(
                                modifier = Modifier
                                    .fillMaxWidth().padding(bottom = 4.dp),
                                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                            ) {
                                Column(Modifier.background(MaterialTheme.colorScheme.onPrimary)) {
                                    RankHeader(
                                        rank = standingList.firstOrNull()?.group.toStringOrEmpty(),
                                        update = standingList.firstOrNull()?.update
                                    )
                                    TopHeader(selectedOption, standingTypeSelected)
                                    standingList.forEach {
                                        TeamInfo(
                                            fixtureDetail,
                                            it,
                                            selectedOption,
                                            standingTypeSelected,
                                            onTeamClick,
                                            teamId = teamId
                                        )
                                    }
                                }
                            }
                            SmallSpace()
                        }
                    }
                } else {
                    F11Card(
                        modifier = Modifier
                            .fillMaxWidth().padding(bottom = 4.dp),
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    ) {
                        Column(Modifier.background(MaterialTheme.colorScheme.onPrimary)) {
                            LeagueHeader(standingResponse?.league)
                            TopHeader(selectedOption, standingTypeSelected)
                            standingResponse?.league?.standings?.forEach { standingItem ->
                                standingItem.forEach {
                                    TeamInfo(
                                        fixtureDetail,
                                        it,
                                        selectedOption,
                                        standingTypeSelected,
                                        onTeamClick,
                                        teamId = teamId
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Description legend — show unique promotion/relegation descriptions
        item {
            val allDescriptions = standing
                ?.flatMap { it?.league?.standings.orEmpty() }
                ?.flatten()
                ?.mapNotNull { it.description }
                ?.distinct()
                ?.filter { it.isNotBlank() }
                .orEmpty()
            if (allDescriptions.isNotEmpty()) {
                Column(Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                    allDescriptions.forEach { desc ->
                        val statusKey = when {
                            desc.contains("Relegat", ignoreCase = true) -> "down"
                            desc.contains("Promot", ignoreCase = true) -> "up"
                            else -> null
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            statusKey?.let {
                                val icon = it.toTableStatus()
                                icon?.apply {
                                    Icon(
                                        first,
                                        tint = second,
                                        contentDescription = "",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } ?: Box(Modifier.size(18.dp))
                            Text(
                                text = desc,
                                modifier = Modifier.padding(start = 4.dp),
                                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Light)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamInfo(
    fixture: FixtureDetail.Response?,
    item: Standings.Response.League.Standing,
    selectedOption: String,
    standingTypeSelected: Int,
    onTeamClick: (TeamNav) -> Unit,
    teamId: String? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .debounceClick {
                item.team?.apply {
                    onTeamClick.invoke(
                        TeamNav(
                            id = id.toStringOrEmpty(),
                            logo = logo,
                            name = name
                        )
                    )
                }
            }
            .height(IntrinsicSize.Min)
            .background(
                if (fixture?.teams?.home?.id == item.team?.id || fixture?.teams?.away?.id == item.team?.id || teamId == item.team?.id.toStringOrEmpty()) Color(
                    0x33A17C7C
                ) else Color.Transparent
            )) {

        val iconBasedUponStatus = item.status.toTableStatus()
        if (iconBasedUponStatus != null) {
            iconBasedUponStatus.apply {
                Icon(
                    first,
                    tint = second,
                    contentDescription = "",
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .size(20.dp),

                    )
            }
        } else {
            Box(Modifier.size(20.dp))
        }

        Text(
            text = item.rank.toStringOrEmpty(),
            modifier = Modifier
                .padding(end = 10.dp, top = 10.dp, bottom = 10.dp)
                .widthIn(min = 15.dp)
                .align(Alignment.CenterVertically),
            textAlign = TextAlign.End,
            style = TextStyle(fontWeight = FontWeight.Light, fontSize = 16.sp),
        )
        FootImage(
            url = item.team?.logo.toStringOrEmpty(),
            modifier = Modifier
                .size(25.dp)
                .align(Alignment.CenterVertically),
            contentDescription = "TeamLogo"
        )
        Text(
            text = item.team?.name.toStringOrEmpty(),
            modifier = Modifier
                .padding(5.dp)
                .weight(.6f)
                .align(Alignment.CenterVertically),

            style = TextStyle(fontWeight = FontWeight.Light, fontSize = 16.sp),
        )
        when (selectedOption) {
            stringResource(R.string.short_form) -> {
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

            stringResource(R.string.full_form) -> {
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

            stringResource(R.string.form) -> {
                val forms = item.form?.toCharArray()
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .padding(end = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    forms?.forEach {
                        Form(
                            it,
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }
        }
    }
}



@Composable
private fun LeagueHeader(league: Standings.Response.League?) {
    Row(modifier = Modifier.padding(start = 10.dp, top = 10.dp, bottom = 10.dp)) {
        // Use flag if available, fallback to league logo (e.g. World tournaments)
        val iconUrl = if (!league?.flag.isNullOrEmpty()) league?.flag.toStringOrEmpty()
                      else league?.logo.toStringOrEmpty()
        SmallTeamIcon(url = iconUrl, modifier = Modifier.size(25.dp))
        SmallSpace()
        val countryLabel = if (!league?.country.isNullOrEmpty() && league?.country != "World")
            " • ${league?.country}" else ""
        Text(
            text = "${league?.name.toStringOrEmpty()}$countryLabel • ${league?.season.toStringOrEmpty()}",
            modifier = Modifier.align(Alignment.CenterVertically),
            style = TextStyle(fontWeight = FontWeight.Light, fontSize = 14.sp)
        )
    }
}

@Composable
private fun RankHeader(rank: String, update: String? = null) {
    Row(
        modifier = Modifier.padding(start = 10.dp, top = 10.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = rank,
            style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp)
        )
    }
    if (!update.isNullOrEmpty()) {
        val formatted = try {
            val date = update.substring(0, 10) // "2024-07-17"
            val parts = date.split("-")
            val months = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
            val m = parts[1].toIntOrNull()?.let { months.getOrNull(it - 1) } ?: parts[1]
            "Updated: ${parts[2]} $m ${parts[0]}"
        } catch (e: Exception) { "" }
        if (formatted.isNotEmpty()) {
            Text(
                text = formatted,
                modifier = Modifier.padding(start = 10.dp, bottom = 6.dp),
                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
            )
        }
    }
}

@Composable
private fun TopHeader(selectedOption: String, standingTypeSelected: Int) {


    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp)
    ) {
        Text(
            text = "Pos  Team",
            modifier = Modifier
                .padding(start = 10.dp)
                .align(Alignment.CenterStart),
            style = TextStyle(fontSize = 14.sp)
        )

        when (selectedOption) {
            stringResource(R.string.short_form) -> {
                Row(Modifier.align(Alignment.CenterEnd)) {
                    HeaderItem(title = "PL", modifier = Modifier.defaultMinSize(minWidth = 35.dp))
                    HeaderItem(title = "GD", modifier = Modifier.defaultMinSize(minWidth = 35.dp))
                    HeaderItem(
                        title = "PTS",
                        modifier = Modifier
                            .defaultMinSize(minWidth = 35.dp)
                            .padding(end = 5.dp)
                    )
                }
            }

            stringResource(R.string.full_form) -> {
                Row(Modifier.align(Alignment.CenterEnd)) {
                    HeaderItem(title = "PL", modifier = Modifier.defaultMinSize(minWidth = 25.dp))
                    HeaderItem(title = "W", modifier = Modifier.defaultMinSize(minWidth = 25.dp))
                    HeaderItem(title = "D", modifier = Modifier.defaultMinSize(minWidth = 25.dp))
                    HeaderItem(title = "L", modifier = Modifier.defaultMinSize(minWidth = 25.dp))
                    HeaderItem(title = "+/-", modifier = Modifier.defaultMinSize(minWidth = 45.dp))
                    HeaderItem(title = "GD", modifier = Modifier.defaultMinSize(minWidth = 25.dp))
                    HeaderItem(
                        title = "PTS",
                        modifier = Modifier
                            .defaultMinSize(minWidth = 30.dp)
                            .padding(end = 5.dp)
                    )
                }
            }

            stringResource(R.string.form) -> {
                when (standingTypeSelected) {
                    StandingType.OVERALL.string -> {
                        HeaderItem(
                            modifier = Modifier
                                .padding(5.dp)
                                .align(Alignment.CenterEnd),
                            title = stringResource(id = R.string.last_n_matches,"5")
                        )

                    }

                    StandingType.HOME.string -> {
                        HeaderItem(
                            modifier = Modifier
                                .padding(5.dp)
                                .align(Alignment.CenterEnd),
                            title = stringResource(id = R.string.last_home_matches)
                        )
                    }

                    else -> {
                        HeaderItem(
                            modifier = Modifier
                                .padding(5.dp)
                                .align(Alignment.CenterEnd),
                            title = stringResource(id = R.string.last_away_matches)
                        )
                    }
                }
            }
        }


    }
}

@Composable
private fun FullForm(item: Standings.Response.League.Standing.All, goalDiff: Int?, points: Int?) {
    TableItem(
        modifier = Modifier.defaultMinSize(minWidth = 25.dp), title = item.played.toStringOrEmpty()
    )
    TableItem(
        modifier = Modifier.defaultMinSize(minWidth = 25.dp), title = item.win.toStringOrEmpty()
    )
    TableItem(
        modifier = Modifier.defaultMinSize(minWidth = 25.dp), title = item.draw.toStringOrEmpty()
    )
    TableItem(
        modifier = Modifier.defaultMinSize(minWidth = 25.dp), title = item.lose.toStringOrEmpty()
    )
    TableItem(
        modifier = Modifier.defaultMinSize(minWidth = 45.dp),
        title = item.goals?.forX.toStringOrEmpty().plus("-").plus(item.goals?.against).toStringOrEmpty()
    )
    TableItem(
        modifier = Modifier.defaultMinSize(minWidth = 35.dp),
        title = if (goalDiff.toIntOrDefault() > 0) "+${goalDiff.toIntOrDefault()}" else goalDiff.toStringOrEmpty()

    )
    TableItem(
        modifier = Modifier
            .defaultMinSize(minWidth = 25.dp)
            .padding(end = 10.dp),
        title = points.toStringOrEmpty()
    )

}

@Composable
private fun ShortForm(item: Standings.Response.League.Standing.All, goalDiff: Int?, points: Int?) {
    TableItem(
        modifier = Modifier.defaultMinSize(minWidth = 35.dp), title = item.played.toStringOrEmpty()
    )
    TableItem(
        modifier = Modifier.defaultMinSize(minWidth = 35.dp),

        title = if (goalDiff.toIntOrDefault() > 0) "+${goalDiff.toIntOrDefault()}" else goalDiff.toStringOrEmpty()
    )
    TableItem(
        modifier = Modifier
            .defaultMinSize(minWidth = 35.dp)
            .padding(end = 10.dp),
        title = points.toStringOrEmpty()
    )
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
        modifier = modifier, elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)

    ) {
        Row(
            Modifier
                .wrapContentWidth()
                .padding(4.dp)
                .clickable {
                    standingTypeExpanded = !standingTypeExpanded
                }) {
            Text(
                text = stringResource(id = standingTypeSelected),
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(2.dp),
                fontSize = 11.sp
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
                DropdownMenuItem(
                    onClick = {
                        standingTypeExpanded = false
                        standingTypeSelected = item.string
                        onOptionSelected.invoke(item.string)
                    },
                    modifier = Modifier
                        .wrapContentWidth()
                        .background(MaterialTheme.colorScheme.onPrimary),
                    text = {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(id = item.string),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    })
            }
        }
    }

}


@Preview
@Composable
fun SegmentedControlPreview() {
    var selectedOption by remember { mutableStateOf("") }
    val options = listOf(
        stringResource(id = R.string.short_form),
        stringResource(id = R.string.full_form),
        stringResource(id = R.string.form)
    )
    if (selectedOption.isEmpty()) {
        selectedOption = stringResource(R.string.short_form)
    }
    SegmentedControl(
        modifier = Modifier,
        options = options,
        selectedOption = selectedOption,
        onOptionSelected = { selectedOption = it })
}

