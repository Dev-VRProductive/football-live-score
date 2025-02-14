package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GMobiledata
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.defaultPersonColor
import com.football.common.extensions.extractLastName
import com.football.common.extensions.toIntOrZero
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.navigation.PlayerNav
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.ItemError
import designsystem.component.CommonPullToRefresh
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.NiaChip
import designsystem.component.SmallSpace
import designsystem.component.Space
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun LineUpScreen(
    modifier: Modifier = Modifier,
    fixtureId: String,
    onPlayerClick: (PlayerNav) -> Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var fixtureLineupResult by remember {
        mutableStateOf<Result<List<FixtureDetail.Response.Lineup?>?>>(
            Result.Loading()
        )
    }
    matchDetailViewModel.logEvent(AnalyticsEvent.TabName.LINEUPS)


    var totalRows by remember { mutableIntStateOf(0) }
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchDetailViewModel.loadMatchDetailsOnce(fixtureId.toStringOrEmpty())
            delay(1000)
            isRefreshing = false
        }
    }
    LaunchedEffect(Unit) {
        matchDetailViewModel.matchDetails.collectLatest {
            if (it is Result.Success) {
                totalRows = it.data.totalGroundRow
                fixtureLineupResult = Result.Success(it.data.lineups)
            } else if (it is Result.Loading) {
                fixtureLineupResult = Result.Loading()
            }
        }
    }
    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {

        when (fixtureLineupResult) {
            is Result.Error -> {
                LineupError((fixtureLineupResult as Result.Error).exception, onRetry = onRefresh)

            }

            is Result.Success -> {
                val schedule = (fixtureLineupResult as Result.Success).data
                if (schedule?.isEmpty() == true || schedule?.get(0)?.formation.isNullOrBlank()) {
                    LineupError(onRetry = onRefresh)
                } else {
                    LineUpListScreen(
                        lineUps = (fixtureLineupResult as Result.Success).data,
                        onPlayerClick = onPlayerClick,
                        totalRows = totalRows
                    )
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }


}

@Composable
private fun LineupError(throwable: Throwable?= Exception(), onRetry:()-> Unit) {
    ItemError(
        type = stringResource(R.string.match),
        item = stringResource(R.string.lineup),
        onRetry = onRetry,
        throwable = throwable
    )
}

@Composable
fun LineUpListScreen(
    modifier: Modifier = Modifier,
    lineUps: List<FixtureDetail.Response.Lineup?>?,
    onPlayerClick: (PlayerNav) -> Unit,
    totalRows: Int = 0
) {

    val showType = mutableListOf(
        stringResource(R.string.season_stats),
        stringResource(R.string.team)
    )
    var selected by remember { mutableStateOf("") }
    LazyColumn {

        item {
            Row {
                showType.forEach { item ->
                    NiaChip(
                        modifier = Modifier
                            .wrapContentWidth()
                            .wrapContentHeight()
                            .padding(5.dp),
                        selected = selected == item,
                        onSelectedChange = {
                            selected = if (it) {
                                item
                            } else {
                                ""
                            }
                        }) {
                        Text(text = item, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        item {

            lineUps?.forEachIndexed { index, lineup ->
                if (index == 0) {
                    lineup?.let {
                        TeamLineupHeader(lineup)
                    }
                }
            }

        }
        item {
            lineUps?.let {
                Ground(
                    modifier = Modifier.fillMaxSize(),
                    lineUps,
                    onPlayerClick = onPlayerClick,
                    totalRows,
                    selected
                )
            }
        }
        item {
            lineUps?.forEachIndexed { index, lineup ->
                if (index == 1) {
                    lineup?.let {

                        TeamLineupHeader(lineup)
                    }
                }
            }


        }
        item {

            Column(
                Modifier
                    .padding(5.dp)
                    .background(
                        MaterialTheme.colorScheme.surface
                    )
            ) {
                Text(
                    text = stringResource(id = R.string.coach),
                    textAlign = TextAlign.Left,
                    color = Color.White,
                    modifier = Modifier
                        .background(greenColor)
                        .padding(8.dp)
                        .fillMaxWidth(),
                    style = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                )
                Row(horizontalArrangement = Arrangement.Center) {
                    lineUps?.forEachIndexed { index, response ->
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(5.dp)
                        ) {

                            FootImage(
                                url = response?.coach?.photo.toStringOrEmpty(),
                                contentDescription = "Away",
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(CircleShape)
                                    .align(Alignment.CenterHorizontally)
                            )
                            Text(
                                text = response?.coach?.name.toStringOrEmpty(),
                                modifier = Modifier
                                    .padding(
                                        start = 10.dp, top = 10.dp
                                    )
                                    .align(Alignment.CenterHorizontally),
                                style = TextStyle(fontWeight = FontWeight.Normal)
                            )
                        }
                    }

                }
            }
        }
        item {
            Column(
                Modifier
                    .padding(5.dp)
                    .background(
                        MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp)
                    )
            ) {
                Text(
                    text = stringResource(id = R.string.substitutes),
                    textAlign = TextAlign.Left,
                    modifier = Modifier
                        .background(greenColor)
                        .padding(8.dp)
                        .fillMaxWidth(),
                    color = Color.White,
                    style = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                )
                Row(horizontalArrangement = Arrangement.Center) {
                    lineUps?.forEachIndexed { index, response ->

                        Column(
                            Modifier
                                .weight(1f)
                                .padding(5.dp)
                        ) {
                            response?.substitutes?.forEach { player ->
                                PlayerItem(
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                    player = player,
                                    playerColor = response.team?.colors,
                                    teamName = response.team?.name.toStringOrEmpty(),
                                    onPlayerClick = onPlayerClick
                                )
                            }
                        }
                    }


                }
            }
        }
    }
}

@Composable
private fun Ground(
    modifier: Modifier,
    lineUps: List<FixtureDetail.Response.Lineup?>,
    onPlayerClick: (PlayerNav) -> Unit,
    totalRows: Int,
    selected: String
) {

    Box(
        modifier = modifier
            .height(115.dp * totalRows)
            .background(color = Color(0xFF1EBA55))
    ) {
        Image(
            painter = painterResource(R.drawable.goalkeeper_area),
            modifier = Modifier.align(Alignment.TopCenter),
            contentDescription = ""
        )

        Image(
            painter = painterResource(R.drawable.center_ground),
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
            contentDescription = ""
        )
        Image(
            painter = painterResource(R.drawable.goalkeeper_area),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .rotate(180f),
            contentDescription = ""
        )
        lineUps.forEachIndexed { index, lineup ->
            if (index == 0) {
                Column(Modifier.align(Alignment.TopCenter)) {
                    if (lineup != null) {
                        FirstTeamPositioning(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            lineup,
                            onPlayerClick,
                            selected
                        )
                    }
                }
            } else {
                Column(Modifier.align(Alignment.BottomCenter)) {
                    if (lineup != null) {
                        SecondTeamPositioning(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            lineup,
                            onPlayerClick,
                            selected
                        )
                    }
                }
            }


        }
    }
}

@Composable
private fun FirstTeamPositioning(
    modifier: Modifier = Modifier,
    lineup: FixtureDetail.Response.Lineup,
    onPlayerClick: (PlayerNav) -> Unit,
    selected: String,
) {
    val goalkeeper = lineup.startXI?.firstOrNull { it?.player?.grid == "1:1" }
    MinSpace()
    PlayerLayout(
        modifier = modifier,
        player = goalkeeper,
        lineup.team?.colors,
        teamName = lineup.team?.name.toStringOrEmpty(),
        onPlayerClick = onPlayerClick,
        selected,
        isGoalKeeper = true
    )
    Space()
    Row(modifier) {
        lineup.startXI?.filter {
            it?.player?.grid?.contains("2:") == true
        }?.map { defender ->
            PlayerLayout(
                modifier = Modifier.weight(1f),
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick,
                selected
            )
            SmallSpace()
        }

    }
    SmallSpace()
    Row(modifier) {
        lineup.startXI?.filter {
            it?.player?.grid?.contains("3:") == true
        }?.map { defender ->
            PlayerLayout(
                modifier = Modifier.weight(1f),
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick,
                selected = selected
            )
            SmallSpace()
        }
    }
    SmallSpace()
    Row(modifier) {
        lineup.startXI?.filter {
            it?.player?.grid?.contains("4:") == true
        }?.map { defender ->
            PlayerLayout(
                modifier = Modifier.weight(1f),
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick,
                selected = selected
            )
            SmallSpace()
        }
    }
    SmallSpace()
    Row(modifier) {
        lineup.startXI?.filter {
            it?.player?.grid?.contains("5:") == true
        }?.map { defender ->
            PlayerLayout(
                modifier = Modifier.weight(1f),
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick,
                selected = selected
            )
            SmallSpace()
        }
    }
}

@Composable
private fun SecondTeamPositioning(
    modifier: Modifier = Modifier,
    lineup: FixtureDetail.Response.Lineup,
    onPlayerClick: (PlayerNav) -> Unit,
    selected: String,
) {
    Row(modifier) {
        lineup.startXI?.filter {
            it?.player?.grid?.contains("5:") == true
        }?.map { defender ->
            SmallSpace()
            PlayerLayout(
                modifier = Modifier.weight(1f),
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick,
                selected = selected
            )
            SmallSpace()
        }
    }
    SmallSpace()
    Row(modifier) {
        lineup.startXI?.filter {
            it?.player?.grid?.contains("4:") == true
        }?.map { defender ->
            PlayerLayout(
                modifier = Modifier.weight(1f),
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick,
                selected = selected
            )
            SmallSpace()
        }
    }
    SmallSpace()
    Row(modifier) {
        lineup.startXI?.filter {
            it?.player?.grid?.contains("3:") == true
        }?.map { defender ->
            PlayerLayout(
                modifier = Modifier.weight(1f),
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick,
                selected = selected
            )
            SmallSpace()
        }
    }
    SmallSpace()
    Row(modifier) {
        lineup.startXI?.filter {
            it?.player?.grid?.contains("2:") == true
        }?.map { defender ->
            PlayerLayout(
                modifier = Modifier.weight(1f),
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick,
                selected = selected
            )
            SmallSpace()
        }
    }
    Space()
    val goalkeeper = lineup.startXI?.firstOrNull { it?.player?.grid == "1:1" }
    PlayerLayout(
        modifier = modifier,
        player = goalkeeper,
        lineup.team?.colors,
        teamName = lineup.team?.name.toStringOrEmpty(),
        onPlayerClick = onPlayerClick,
        selected,
        isGoalKeeper = true
    )
    MinSpace()


}

@Composable
private fun TeamLineupHeader(lineup: FixtureDetail.Response.Lineup) {

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface)
            .padding(top = 5.dp)
    ) {
        SmallSpace()
        FootImage(
            url = lineup.team?.logo.toStringOrEmpty(),
            contentDescription = "",
            modifier = Modifier
                .size(25.dp)
                .align(Alignment.CenterVertically)
        )
        SmallSpace()
        Text(
            text = lineup.team?.name.toStringOrEmpty(),
            modifier = Modifier
                .align(Alignment.CenterVertically)
                .wrapContentWidth(),
            style = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp)
        )
        SmallSpace()
        Text(
            text = lineup.formation.toStringOrEmpty(),
            modifier = Modifier.align(Alignment.CenterVertically),
            style = TextStyle(fontWeight = FontWeight.Normal)
        )

    }


}

@Composable
fun PlayerLayout(
    modifier: Modifier = Modifier,
    player: FixtureDetail.Response.Lineup.StartXI?,
    playerColor: FixtureDetail.Response.Lineup.Team.Colors?,
    teamName: String?,
    onPlayerClick: (PlayerNav) -> Unit,
    selected: String,
    isGoalKeeper: Boolean = false

) {
    player?.player?.apply {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
            Box(
                Modifier
                    .heightIn(50.dp)
                    .widthIn(50.dp)
            ) {

                if (!photo.isNullOrBlank()) {

                    FootImage(
                        url = photo.toStringOrEmpty(), contentDescription = "",
                        // ,
                        modifier = Modifier
                            .size(40.dp)
                            .border(
                                1.dp,
                                color = Color(android.graphics.Color.parseColor("#${if (isGoalKeeper) playerColor?.goalkeeper?.border.defaultPersonColor() else playerColor?.player?.border.defaultPersonColor()}")),
                                shape = CircleShape
                            )
                            .clip(CircleShape)
                            .align(Alignment.Center)
                            .clickable {
                                onPlayerClick.invoke(
                                    PlayerNav(
                                        id = id.toStringOrEmpty(),
                                        teamName = teamName.toStringOrEmpty(),
                                        name = name.toStringOrEmpty(),
                                        logo = photo.toStringOrEmpty()
                                    )
                                )
                            }


                    )

                } else {
                    Image(
                        modifier = Modifier
                            .size(40.dp)
                            .align(Alignment.Center)
                            .clickable {
                                onPlayerClick.invoke(
                                    PlayerNav(
                                        id = id.toStringOrEmpty(),
                                        teamName = teamName.toStringOrEmpty(),
                                        name = name.toStringOrEmpty(),
                                        logo = photo.toStringOrEmpty()
                                    )
                                )
                            },
                        painter = painterResource(id = R.drawable.t_shirt),
                        contentDescription = "Shirt",
                        colorFilter = ColorFilter.tint(
                            color = Color(
                                android.graphics.Color.parseColor(
                                    "#${playerColor?.player?.primary}"
                                )
                            )
                        )

                    )
                }


                when (selected) {
                    stringResource(R.string.season_stats) -> {
                        if (!isGoalKeeper) {
                            goals?.let {

                                if (it > 0) {

                                    Row(
                                        Modifier
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(Color.Black)
                                            .padding(
                                                start = 4.dp,
                                                end = 4.dp,
                                                top = 2.dp,
                                                bottom = 2.dp
                                            )
                                    ) {
                                        Icon(
                                            Icons.Default.SportsBaseball,
                                            modifier = Modifier
                                                .size(8.dp)
                                                .align(Alignment.CenterVertically),
                                            contentDescription = "",
                                            tint = Color.White

                                        )
                                        Text(
                                            text = goals.toIntOrZero().toStringOrEmpty(),
                                            style = TextStyle(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 8.sp,
                                                textAlign = TextAlign.Center,
                                                color = Color.White
                                            )

                                        )
                                    }
                                }
                            }

                            defended?.let {

                                if (it > 0) {
                                    Row(
                                        Modifier
                                            .align(Alignment.BottomStart)
                                            .clip(CircleShape)
                                            .background(Color.Black)
                                            .padding(
                                                start = 4.dp,
                                                end = 4.dp,
                                                top = 2.dp,
                                                bottom = 2.dp
                                            )
                                    ) {
                                        Icon(
                                            Icons.Default.GMobiledata,
                                            modifier = Modifier
                                                .size(8.dp)
                                                .align(Alignment.CenterVertically),
                                            contentDescription = "",
                                            tint = Color.White
                                        )
                                        Text(
                                            text = defended.toIntOrZero().toStringOrEmpty(),
                                            style = TextStyle(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 8.sp,
                                                textAlign = TextAlign.Center,
                                                color = Color.White

                                            )

                                        )
                                    }
                                }

                            }
                        }

                    }


                    stringResource(R.string.team) -> {
                        FootImage(
                            modifier = Modifier
                                .size(15.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onBackground),
                            url = country.toStringOrEmpty(), contentDescription = "",
                        )
                    }


                }
                if (!rating.isNullOrBlank()) {

                    Text(
                        text = rating.toStringOrEmpty(),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor("#${if (isGoalKeeper) playerColor?.goalkeeper?.primary.defaultPersonColor() else playerColor?.player?.primary.defaultPersonColor()}")))
                            .padding(4.dp),
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color(android.graphics.Color.parseColor("#${if (isGoalKeeper) playerColor?.goalkeeper?.number.defaultPersonColor() else playerColor?.player?.number.defaultPersonColor()}"))
                        )
                    )

                }

                if (isCaptain) {
                    Text(
                        text = "C",
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor("#${if (isGoalKeeper) playerColor?.goalkeeper?.primary.defaultPersonColor() else playerColor?.player?.primary.defaultPersonColor()}")))
                            .padding(4.dp),
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color(android.graphics.Color.parseColor("#${if (isGoalKeeper) playerColor?.goalkeeper?.number.defaultPersonColor() else playerColor?.player?.number.defaultPersonColor()}"))
                        )
                    )
                }
                MinSpace()


            }
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                if (injured == true) {
                    Icon(
                        Icons.Outlined.Add,
                        contentDescription = "",
                        tint = Color.Red,
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
                MinSpace()
                Text(
                    text = number.toStringOrEmpty(), style = TextStyle(
                        fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White
                    ), textAlign = TextAlign.Center
                )
                MinSpace()
                Text(
                    text = name?.extractLastName().toStringOrEmpty(), style = TextStyle(
                        fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White
                    ), textAlign = TextAlign.Center
                )
            }
        }
    }
}


@Composable
fun PlayerItem(
    modifier: Modifier = Modifier,
    player: FixtureDetail.Response.Lineup.Substitute?,
    playerColor: FixtureDetail.Response.Lineup.Team.Colors?,
    onPlayerClick: (PlayerNav) -> Unit,
    teamName: String?
) {
    player?.let {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
            Box {
                AsyncImage(
                    model = player.player?.photo.toStringOrEmpty(),
                    placeholder = painterResource(R.drawable.ic_default_user),
                    error = painterResource(R.drawable.ic_default_user),
                    contentDescription = "",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable {
                            onPlayerClick.invoke(
                                PlayerNav(
                                    id = it.player?.id.toStringOrEmpty(),
                                    teamName = teamName.toStringOrEmpty(),
                                    name = it.player?.name.toStringOrEmpty(),
                                    logo = it.player?.photo.toStringOrEmpty()
                                )
                            )
                        }

                )
                Text(
                    text = player.player?.pos.toStringOrEmpty(),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(Color(android.graphics.Color.parseColor("#${playerColor?.player?.number.defaultPersonColor()}")))
                        .padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(android.graphics.Color.parseColor("#${playerColor?.player?.border.defaultPersonColor()}"))
                    ),
                )

            }
            SmallSpace()
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                MinSpace()
                Text(
                    text = player?.player?.number.toStringOrEmpty(), style = TextStyle(
                        fontWeight = FontWeight.Bold, fontSize = 12.sp
                    ), textAlign = TextAlign.Center
                )
                MinSpace()
                Text(
                    text = player?.player?.name.toStringOrEmpty(), style = TextStyle(
                        fontWeight = FontWeight.Light, fontSize = 12.sp
                    ), textAlign = TextAlign.Center
                )
            }
            Space()

        }
    }
}