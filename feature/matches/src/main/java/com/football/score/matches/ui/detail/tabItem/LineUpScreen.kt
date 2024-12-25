package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.football.common.R
import com.football.common.extensions.defaultPersonColor
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.navigation.PlayerNav
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.component.CommonPullToRefresh
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.component.Space
import designsystem.icon.NiaIcons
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
                Error(errorType = ErrorType.LINEUP)

            }

            is Result.Success -> {
                val schedule = (fixtureLineupResult as Result.Success).data
                if (schedule?.isEmpty() == true || schedule?.get(0)?.formation.isNullOrBlank()) {
                    Error(errorType = ErrorType.LINEUP)
                } else {
                    LineUpListScreen(
                        lineUps = (fixtureLineupResult as Result.Success).data,
                        onPlayerClick = onPlayerClick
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
fun LineUpListScreen(
    modifier: Modifier = Modifier,
    lineUps: List<FixtureDetail.Response.Lineup?>?,
    onPlayerClick: (PlayerNav) -> Unit,
) {

    LazyColumn(modifier = Modifier.padding(bottom = 40.dp)) {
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
                    modifier = Modifier.fillMaxSize(), lineUps, onPlayerClick = onPlayerClick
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
                        MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp)
                    )
            ) {
                Text(
                    text = stringResource(id = R.string.coach),
                    textAlign = TextAlign.Left,
                    modifier = Modifier.padding(8.dp),
                    style = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                )
                Row(horizontalArrangement = Arrangement.Center) {
                    lineUps?.forEachIndexed { index, response ->
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(5.dp)
                        ) {

                            AsyncImage(
                                model = response?.coach?.photo.toStringOrEmpty(),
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
                                        start = 10.dp, top = 10.dp, bottom = 10.dp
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
                    modifier = Modifier.padding(8.dp),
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
) {
    Box(
        modifier = modifier

    ) {
        Image(
            painter = painterResource(id = R.drawable.football_ground),
            contentDescription = "",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        lineUps.forEachIndexed { index, lineup ->
            if (index == 0) {
                Column(Modifier.align(Alignment.TopCenter)) {
                    if (lineup != null) {
                        FirstTeamPositioning(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            lineup,
                            onPlayerClick
                        )
                    }
                }
            } else {
                Column(Modifier.align(Alignment.BottomCenter)) {
                    if (lineup != null) {
                        SecondTeamPositioning(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            lineup,
                            onPlayerClick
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
) {
    val goalkeeper = lineup.startXI?.firstOrNull { it?.player?.grid == "1:1" }
    GoalKeeperLayout(
        modifier = modifier,
        player = goalkeeper,
        lineup.team?.colors,
        teamName = lineup.team?.name.toStringOrEmpty(),
        onPlayerClick = onPlayerClick
    )
    SmallSpace()
    Row(modifier) {
        lineup.startXI?.filter {
            it?.player?.grid?.contains("2:") == true
        }?.map { defender ->
            PlayerLayout(
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick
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
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick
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
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick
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
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick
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
) {
    Row(modifier) {
        lineup.startXI?.filter {
            it?.player?.grid?.contains("5:") == true
        }?.map { defender ->
            SmallSpace()
            PlayerLayout(
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick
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
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick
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
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick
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
                player = defender,
                playerColor = lineup.team?.colors,
                teamName = lineup.team?.name.toStringOrEmpty(),
                onPlayerClick = onPlayerClick
            )
            SmallSpace()
        }
    }
    SmallSpace()

    val goalkeeper = lineup.startXI?.firstOrNull { it?.player?.grid == "1:1" }
    GoalKeeperLayout(
        modifier = modifier,
        player = goalkeeper,
        lineup.team?.colors,
        teamName = lineup.team?.name.toStringOrEmpty(),
        onPlayerClick = onPlayerClick
    )


}

@Composable
private fun TeamLineupHeader(lineup: FixtureDetail.Response.Lineup) {
    Column {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .padding(top = 20.dp, bottom = 10.dp, end = 10.dp)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(25.dp)
                    .background(Color.Red)
            )
            Spacer(modifier = Modifier.size(25.dp))
            Text(
                text = lineup.team?.name.toStringOrEmpty().uppercase(),
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .weight(0.5f),
                style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp)
            )
            Spacer(modifier = Modifier.size(25.dp))
            Text(
                text = lineup.formation.toStringOrEmpty(),
                modifier = Modifier.align(Alignment.CenterVertically),
                style = TextStyle(fontWeight = FontWeight.Normal)
            )
            Spacer(modifier = Modifier.size(25.dp))
            AsyncImage(
                model = lineup.team?.logo.toStringOrEmpty(),
                contentDescription = "",
                modifier = Modifier
                    .size(25.dp)
                    .align(Alignment.CenterVertically)
            )
        }


    }
}

@Composable
fun PlayerLayout(
    modifier: Modifier = Modifier,
    player: FixtureDetail.Response.Lineup.StartXI?,
    playerColor: FixtureDetail.Response.Lineup.Team.Colors?,
    teamName: String?,
    onPlayerClick: (PlayerNav) -> Unit,

    ) {
    player?.player?.apply {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.clickable {
            onPlayerClick.invoke(
                PlayerNav(
                    id = id.toStringOrEmpty(),
                    teamName = teamName.toStringOrEmpty(),
                    name = name.toStringOrEmpty(),
                    logo = photo.toStringOrEmpty()
                )
            )

        }) {
            Box {
                if (!photo.isNullOrBlank()) {

                    AsyncImage(
                        model = photo.toStringOrEmpty(), contentDescription = "",
                        // ,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)


                    )
                } else {
                    Image(
                        modifier = Modifier.size(30.dp),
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
                if (!rating.isNullOrBlank()) {
                    Text(
                        text = rating.toStringOrEmpty(),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor("#${playerColor?.goalkeeper?.primary.defaultPersonColor()}")))
                            .padding(4.dp),
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color(android.graphics.Color.parseColor("#${playerColor?.goalkeeper?.number.defaultPersonColor()}"))
                        )
                    )
                }

            }
            MinSpace()
            Text(
                text = number?.toStringOrEmpty().plus(" ").plus(name.toStringOrEmpty()),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                style = TextStyle(
                    fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White

                ),
            )
        }
    }
}

@Composable
fun GoalKeeperLayout(
    modifier: Modifier = Modifier,
    player: FixtureDetail.Response.Lineup.StartXI?,
    playerColor: FixtureDetail.Response.Lineup.Team.Colors?,
    teamName: String?,
    onPlayerClick: (PlayerNav) -> Unit,

    ) {
    player?.player?.apply {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.clickable {
            onPlayerClick.invoke(
                PlayerNav(
                    id = id.toStringOrEmpty(),
                    teamName = teamName.toStringOrEmpty(),
                    name = name.toStringOrEmpty(),
                    logo = photo.toStringOrEmpty()
                )
            )
        }) {
            Box {
                if (!photo.isNullOrBlank()) {

                    AsyncImage(
                        model = photo.toStringOrEmpty(), contentDescription = "",
                        // ,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)


                    )
                } else {
                    Image(
                        modifier = Modifier.size(40.dp),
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
                if (!rating.isNullOrBlank()) {
                    Text(
                        text = rating.toStringOrEmpty(),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor("#${playerColor?.goalkeeper?.primary.defaultPersonColor()}")))
                            .padding(4.dp),
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color(android.graphics.Color.parseColor("#${playerColor?.goalkeeper?.number.defaultPersonColor()}"))
                        )
                    )
                }


            }
            MinSpace()
            Text(
                text = number?.toStringOrEmpty().plus(" ").plus(name.toStringOrEmpty()),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                style = TextStyle(
                    fontWeight = FontWeight.Bold, fontSize = 13.sp
                ),
            )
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
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.clickable {
            onPlayerClick.invoke(
                PlayerNav(
                    id = it.player?.id.toStringOrEmpty(),
                    teamName = teamName.toStringOrEmpty(),
                    name = it.player?.name.toStringOrEmpty(),
                    logo = ""
                )
            )

        }) {
            Box {
                Icon(
                    imageVector = NiaIcons.Person,
                    contentDescription = "",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)

                )
                Text(
                    text = player.player?.number.toStringOrEmpty(),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(Color(android.graphics.Color.parseColor("#${playerColor?.player?.number.defaultPersonColor()}")))
                        .padding(4.dp),
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(android.graphics.Color.parseColor("#${playerColor?.player?.border.defaultPersonColor()}"))
                    ),
                )

            }
            SmallSpace()
            Text(
                text = player?.player?.name.toStringOrEmpty(),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                style = TextStyle(
                    fontWeight = FontWeight.Normal, fontSize = 12.sp
                ),
            )
            Space()

        }
    }
}