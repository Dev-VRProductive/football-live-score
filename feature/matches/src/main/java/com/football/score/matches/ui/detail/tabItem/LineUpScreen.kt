package com.football.score.matches.ui.detail.tabItem

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import designsystem.theme.isAppInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Add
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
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
import com.football.score.matches.ui.detail.MatchDetailUiIntent
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.NiaChip
import designsystem.component.SmallSpace
import designsystem.component.Space
import designsystem.component.SquadLoading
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
    LaunchedEffect(Unit) {
        matchDetailViewModel.logEvent(AnalyticsEvent.TabName.LINEUPS)
    }


    var totalRows by remember { mutableIntStateOf(0) }
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchDetailViewModel.loadMatchDetailsOnce()
            delay(1000)
            isRefreshing = false
        }
    }
    var fixtureData by remember { mutableStateOf<FixtureDetail.Response?>(null) }
    LaunchedEffect(Unit) {
        matchDetailViewModel.matchDetails.collectLatest {
            if (it is Result.Success) {
                totalRows = it.data.totalGroundRow
                fixtureLineupResult = Result.Success(it.data.lineups)
                fixtureData = it.data
            } else if (it is Result.Loading) {
                fixtureLineupResult = Result.Loading()
            }
        }
    }
    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {

        // contentKey (not plain equality, which Crossfade uses) keys the transition on the state
        // kind, not the Result instance itself — avoids re-animating on every pull-to-refresh
        // data update. Unlike the previous Crossfade-based version, the content lambda below is
        // handed the actual per-transition `result`, not a derived tag that then re-reads the
        // live fixtureLineupResult — that re-read could observe fixtureLineupResult having
        // already moved on to Error (LaunchedEffect above updates it independently of the
        // animation) while the "content" slot was still fading out, crashing an unconditional
        // `as Result.Success` cast.
        AnimatedContent(
            targetState = fixtureLineupResult,
            contentKey = { result ->
                when (result) {
                    is Result.Loading -> "loading"
                    is Result.Error -> "error"
                    is Result.Success -> "content"
                }
            },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "lineupContentState"
        ) { result ->
            when (result) {
                is Result.Error -> {
                    LineupError(result.exception, onRetry = onRefresh)
                }

                is Result.Success -> {
                    val schedule = result.data
                    if (schedule?.isEmpty() == true || schedule?.get(0)?.formation.isNullOrBlank()) {
                        LineupError(onRetry = onRefresh)
                    } else {
                        LineUpListScreen(
                            lineUps = schedule,
                            onPlayerClick = onPlayerClick,
                            totalRows = totalRows,
                            fixtureData = fixtureData,
                            matchDetailViewModel = matchDetailViewModel
                        )
                    }
                }

                is Result.Loading -> {
                    // Purpose-built shimmer instead of a bare spinner that jump-cuts to content.
                    SquadLoading(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }


}

@Composable
private fun LineupError(throwable: Throwable? = Exception(), onRetry: () -> Unit) {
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
    totalRows: Int = 0,
    fixtureData: FixtureDetail.Response?,
    matchDetailViewModel: MatchDetailViewModel
) {
    val motmId = fixtureData?.let { matchDetailViewModel.getMotmPlayerId(it) }

    // Tapping a player on the pitch/substitutes list now opens the compare bottom sheet
    // (below) instead of navigating straight to the full Player Detail screen — that
    // navigation still happens, but only from the sheet's own "Profile" button.
    var compareSheetPlayerId by remember { mutableStateOf<Int?>(null) }
    val onPlayerTap: (PlayerNav) -> Unit = { nav ->
        compareSheetPlayerId = nav.id.toIntOrNull()
        val playerRating = lineUps?.flatMap { it?.startXI ?: emptyList() }
            ?.find { it?.player?.id?.toString() == nav.id }
            ?.player
            ?.rating
        if (!playerRating.isNullOrBlank()) {
            matchDetailViewModel.onIntent(
                MatchDetailUiIntent.LogPlayerRatingClicked(
                    playerId = nav.id,
                    playerName = nav.name,
                    rating = playerRating
                )
            )
        }
    }

    val showType = mutableListOf(
        stringResource(R.string.season_stats),
        stringResource(R.string.team)
    )
    var selected by remember { mutableStateOf("") }
    LazyColumn(
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {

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
                    onPlayerClick = onPlayerTap,
                    totalRows,
                    selected,
                    motmId = motmId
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
            F11Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "MANAGERS",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        lineUps?.forEach { response ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                FootImage(
                                    url = response?.coach?.photo.toStringOrEmpty(),
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = response?.coach?.name.toStringOrEmpty(),
                                    style = TextStyle(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                )
                                Text(
                                    text = response?.team?.name.toStringOrEmpty(),
                                    style = TextStyle(
                                        fontWeight = FontWeight.Light,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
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
                    style = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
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
                                    onPlayerClick = onPlayerTap,
                                    motmId = motmId
                                )
                            }
                        }
                    }


                }
            }
        }
    }

    compareSheetPlayerId?.let { playerId ->
        PlayerCompareBottomSheet(
            fixtureData = fixtureData,
            initialPlayerId = playerId,
            onDismiss = { compareSheetPlayerId = null },
            onViewProfile = { nav ->
                compareSheetPlayerId = null
                onPlayerClick(nav)
            }
        )
    }
}

@Composable
private fun Ground(
    modifier: Modifier,
    lineUps: List<FixtureDetail.Response.Lineup?>,
    onPlayerClick: (PlayerNav) -> Unit,
    totalRows: Int,
    selected: String,
    motmId: Int? = null
) {

    Box(
        modifier = modifier
            .height(115.dp * totalRows)
            .background(color = Color(0xFF008B00))
    ) {
        Image(
            painter = painterResource(R.drawable.goalkeeper_area),
            modifier = Modifier.align(Alignment.TopCenter),
            contentDescription = "Goal Keeper Area"
        )

        Image(
            painter = painterResource(R.drawable.center_ground),
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
            contentDescription = "Ground"
        )
        Image(
            painter = painterResource(R.drawable.goalkeeper_area),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .rotate(180f),
            contentDescription = "Goal Keeper Area"
        )
        lineUps.forEachIndexed { index, lineup ->
            if (index == 0) {
                Column(Modifier.align(Alignment.TopCenter)) {
                    if (lineup != null) {
                        FirstTeamPositioning(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            lineup,
                            onPlayerClick,
                            selected,
                            motmId = motmId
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
                            selected,
                            motmId = motmId
                        )
                    }
                }
            }


        }
    }
}

private fun getSortedPlayersByRow(
    lineup: FixtureDetail.Response.Lineup,
    row: Int
): List<FixtureDetail.Response.Lineup.StartXI> {
    return lineup.startXI?.filterNotNull()?.filter { playerItem ->
        val grid = playerItem.player?.grid
        if (grid.isNullOrBlank()) return@filter false
        val parts = grid.split(":")
        val playerRow = parts.getOrNull(0)?.toIntOrNull()
        playerRow == row
    }?.sortedBy { playerItem ->
        val grid = playerItem.player?.grid
        val parts = grid?.split(":")
        parts?.getOrNull(1)?.toIntOrNull() ?: 0
    } ?: emptyList()
}

@Composable
private fun FirstTeamPositioning(
    modifier: Modifier = Modifier,
    lineup: FixtureDetail.Response.Lineup,
    onPlayerClick: (PlayerNav) -> Unit,
    selected: String,
    motmId: Int? = null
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
        isGoalKeeper = true,
        motmId = motmId
    )
    Space()
    for (row in 2..6) {
        val rowPlayers = getSortedPlayersByRow(lineup, row)
        if (rowPlayers.isNotEmpty()) {
            Row(modifier) {
                rowPlayers.forEach { player ->
                    PlayerLayout(
                        modifier = Modifier.weight(1f),
                        player = player,
                        playerColor = lineup.team?.colors,
                        teamName = lineup.team?.name.toStringOrEmpty(),
                        onPlayerClick = onPlayerClick,
                        selected = selected,
                        motmId = motmId
                    )
                    SmallSpace()
                }
            }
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
    motmId: Int? = null
) {
    for (row in 6 downTo 2) {
        val rowPlayers = getSortedPlayersByRow(lineup, row)
        if (rowPlayers.isNotEmpty()) {
            Row(modifier) {
                rowPlayers.forEach { player ->
                    PlayerLayout(
                        modifier = Modifier.weight(1f),
                        player = player,
                        playerColor = lineup.team?.colors,
                        teamName = lineup.team?.name.toStringOrEmpty(),
                        onPlayerClick = onPlayerClick,
                        selected = selected,
                        motmId = motmId
                    )
                    SmallSpace()
                }
            }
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
        isGoalKeeper = true,
        motmId = motmId
    )
    MinSpace()


}

@Composable
private fun TeamLineupHeader(lineup: FixtureDetail.Response.Lineup) {

    // Team rating is a client-side average of the starting XI's individual ratings — the API
    // doesn't return one directly (only per-player ratings on FixtureDetail.Response.Lineup).
    val avgRating = lineup.startXI
        ?.mapNotNull { it?.player?.rating?.toFloatOrNull() }
        ?.takeIf { it.isNotEmpty() }
        ?.average()
        ?.toFloat()

    // The strip's background was hardcoded light-grey with no explicit text color, so in dark
    // theme the text fell back to the ambient white and rendered near-invisible against that
    // same light-grey strip — both the fill and the text need to flip together per theme.
    val isDarkTheme = isAppInDarkTheme()
    val stripColor = if (isDarkTheme) Color(0xFF1E1E1E) else Color(0xFFF2F2F2)
    val textColor = if (isDarkTheme) Color.White else Color.Black

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(stripColor)
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        if (avgRating != null) {
            Text(
                text = "%.1f".format(avgRating),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(lineupRatingColorFor(avgRating))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.White
                )
            )
            SmallSpace()
        }
        FootImage(
            url = lineup.team?.logo.toStringOrEmpty(),
            contentDescription = "",
            modifier = Modifier.size(25.dp)
        )
        SmallSpace()
        Text(
            text = lineup.team?.name.toStringOrEmpty(),
            modifier = Modifier.wrapContentWidth(Alignment.Start),
            style = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, color = textColor)
        )
        SmallSpace()
        Text(
            text = lineup.formation.toStringOrEmpty(),
            style = TextStyle(fontWeight = FontWeight.Normal, color = textColor)
        )

    }


}

private fun lineupRatingColorFor(rating: Float): Color = when {
    rating >= 7.5f -> Color(0xFF4CAF50)
    rating >= 6.5f -> Color(0xFFFFA000)
    rating > 0f -> Color(0xFFF44336)
    else -> Color.Gray
}

@Composable
fun PlayerLayout(
    modifier: Modifier = Modifier,
    player: FixtureDetail.Response.Lineup.StartXI?,
    playerColor: FixtureDetail.Response.Lineup.Team.Colors?,
    teamName: String?,
    onPlayerClick: (PlayerNav) -> Unit,
    selected: String,
    isGoalKeeper: Boolean = false,
    motmId: Int? = null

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
                                color = Color("#${if (isGoalKeeper) playerColor?.goalkeeper?.border.defaultPersonColor() else playerColor?.player?.border.defaultPersonColor()}".toColorInt()),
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
                                "#${playerColor?.player?.primary.defaultPersonColor("1DB954")}".toColorInt()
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

                    // Color-coded by the rating value itself (green/orange/red), not by the
                    // team's own brand color — a team whose kit color happens to be blue or red
                    // would otherwise show a 4.5 and an 8.9 in the exact same badge color, losing
                    // the at-a-glance "who played well" signal FotMob-style badges rely on.
                    Text(
                        text = rating.toStringOrEmpty(),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(lineupRatingColorFor(rating?.toFloatOrNull() ?: 0f))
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
                            .padding(4.dp),
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color.White
                        )
                    )

                }

                if (id == motmId && motmId != null) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "MOTM",
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(2.dp),
                        tint = Color(0xFFFFD700) // Gold
                    )
                }

                if (isCaptain) {
                    Text(
                        text = "C",
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .clip(CircleShape)
                            .background(
                                Color(
                                    "#${
                                        if (isGoalKeeper) playerColor?.goalkeeper?.primary.defaultPersonColor(
                                            "1DB954"
                                        ) else playerColor?.player?.primary.defaultPersonColor("1DB954")
                                    }".toColorInt()
                                )
                            )
                            .padding(4.dp),
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color("#${if (isGoalKeeper) playerColor?.goalkeeper?.number.defaultPersonColor() else playerColor?.player?.number.defaultPersonColor()}".toColorInt())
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
    teamName: String?,
    motmId: Int? = null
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
                val position = player.player?.pos
                // The API leaves pos empty for some substitutes; an empty pill reads as a bug.
                if (!position.isNullOrBlank()) {
                    Text(
                        text = position,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color("#${playerColor?.player?.number.defaultPersonColor("1DB954")}".toColorInt()))
                            .padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color("#${playerColor?.player?.border.defaultPersonColor()}".toColorInt())
                        ),
                    )
                }

                if (player.player?.id == motmId && motmId != null) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "MOTM",
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(2.dp),
                        tint = Color(0xFFFFD700)
                    )
                }

            }
            SmallSpace()
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                MinSpace()
                Text(
                    text = player.player?.number.toStringOrEmpty(), style = TextStyle(
                        fontWeight = FontWeight.Bold, fontSize = 12.sp
                    ), textAlign = TextAlign.Center
                )
                MinSpace()
                Text(
                    text = player.player?.name.toStringOrEmpty(), style = TextStyle(
                        fontWeight = FontWeight.Light, fontSize = 12.sp
                    ), textAlign = TextAlign.Center
                )
            }
            Space()

        }
    }
}