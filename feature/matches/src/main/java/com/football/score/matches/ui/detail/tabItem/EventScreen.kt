package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.data.drawable.EventType
import com.football.data.drawable.handleEvent
import com.football.data.drawable.handleEventTitle
import com.football.data.drawable.handleTitle
import com.football.data.drawable.isGoal
import com.football.model.FixtureDetail
import com.football.model.navigation.PlayerNav
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.score.matches.ui.detail.tabItem.component.BettingOddsCard
import com.football.score.matches.ui.detail.tabItem.component.InjuriesCard
import com.football.score.matches.ui.detail.tabItem.component.MOTMCard
import com.football.score.matches.ui.detail.tabItem.component.TopPlayersCard
import com.football.score.matches.ui.detail.tabItem.component.MatchInfoCard
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.FootLottieAnimation
import designsystem.component.FootPlayerImage
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.component.Space
import designsystem.component.debounceClick
import designsystem.theme.FootballTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun EventScreen(
    modifier: Modifier = Modifier,
    fixtureId: String,
    onPlayerClick: (PlayerNav) -> Unit,
    onVideoClick: (String) -> Unit = {},
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var fixtureEventsResult by remember {
        mutableStateOf<Result<List<FixtureDetail.Response.Event?>?>>(
            Result.Loading()
        )
    }
    var fixtureData by remember { mutableStateOf<FixtureDetail.Response?>(null) }
    matchDetailViewModel.logEvent(AnalyticsEvent.TabName.EVENTS)

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchDetailViewModel.loadMatchDetailsOnce()
            delay(1000)
            isRefreshing = false
        }
    }
    LaunchedEffect(Unit) {
        matchDetailViewModel.matchDetails.collectLatest {
            if (it is Result.Success) {
                fixtureEventsResult = Result.Success(it.data.events)
                fixtureData = it.data
            } else if (it is Result.Loading) {
                fixtureEventsResult = Result.Loading()
            }
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (fixtureEventsResult) {
            is Result.Error -> {
                EventError((fixtureEventsResult as Result.Error).exception, onRefresh)
            }

            is Result.Success -> {
                val schedule = (fixtureEventsResult as Result.Success).data
                if (schedule?.isEmpty() == true) {
                    EventError(onRetry = onRefresh)
                } else {
                    FixtureEventList(
                        lineUps = schedule, onPlayerClick = onPlayerClick,
                        onVideoClick = onVideoClick,
                        matchDetailViewModel = matchDetailViewModel,
                        fixtureData = fixtureData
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
private fun EventError(exception: Throwable? = Exception(), onRetry: () -> Unit) {
    ItemError(
        type = stringResource(R.string.match), item = stringResource(R.string.events),
        throwable = exception,
        onRetry = onRetry
    )
}

@Composable
fun FixtureEventList(
    modifier: Modifier = Modifier,
    lineUps: List<FixtureDetail.Response.Event?>?,
    onPlayerClick: (PlayerNav) -> Unit,
    onVideoClick: (String) -> Unit = {},
    matchDetailViewModel: MatchDetailViewModel,
    fixtureData: FixtureDetail.Response?
) {
    val oddsResult by matchDetailViewModel.odds.collectAsStateWithLifecycle()
    val motmId = fixtureData?.let { matchDetailViewModel.getMotmPlayerId(it) }

    val motmPlayer = remember(fixtureData, motmId) {
        fixtureData?.players?.flatMap { it?.players ?: emptyList() }
            ?.find { it?.player?.id == motmId }
    }

    val isMatchFinished = fixtureData?.fixture?.status?.short?.let {
        it == "FT" || it == "AET" || it == "PEN"
    } ?: false

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 100.dp) // Professional spacing for bottom ads
    ) {
        item {
            fixtureData?.fixture?.let {
                MatchInfoCard(fixtureInfo = it)
            }
        }
        item {
            if (oddsResult is Result.Success) {
                val odds = (oddsResult as Result.Success).data
                BettingOddsCard(odds = odds)
            }
        }
        item {
            if (isMatchFinished && motmPlayer != null) {
                val teamLogo = fixtureData?.players?.find { team ->
                    team?.players?.any { it?.player?.id == motmId } == true
                }?.team?.logo
                MOTMCard(player = motmPlayer, teamLogo = teamLogo)
            }
        }
        item {
            TopPlayersCard(matchPlayers = fixtureData?.players)
        }

        item {
            if (isMatchFinished && fixtureData?.fixture?.id != null) {
                val homeTeam = fixtureData?.teams?.home?.name ?: ""
                val awayTeam = fixtureData?.teams?.away?.name ?: ""
                if (homeTeam.isNotEmpty() && awayTeam.isNotEmpty()) {
                    com.football.score.video.ui.MatchHighlightsCarousel(
                        query = "$homeTeam vs $awayTeam",
                        modifier = Modifier.padding(vertical = 8.dp),
                        onVideoClick = onVideoClick
                    )
                }
            }
        }

        itemsIndexed(lineUps ?: emptyList()) { index, event ->
            if (event != null) {
                FixtureTimelineEvent(
                    event = event,
                    motmId = motmId,
                    onPlayerClick = onPlayerClick
                )
            }
        }

        item {
            val injuriesResult by matchDetailViewModel.injuries.collectAsStateWithLifecycle()
            if (injuriesResult is Result.Success) {
                val injuries = (injuriesResult as Result.Success).data
                InjuriesCard(injuries = injuries)
            }
        }
    }
}

@Composable
fun FixtureTimelineEvent(
    event: FixtureDetail.Response.Event,
    motmId: Int? = null,
    onPlayerClick: (PlayerNav) -> Unit
) {
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Time and Type Icon
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(40.dp)
            ) {
                Text(
                    text = "${event.time?.elapsed}${event.time?.extra?.let { "+$it" } ?: ""}'",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                val eventIcon = event.type.toStringOrEmpty().handleEvent()
                if (event.type.toStringOrEmpty().isGoal()) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.goal_event),
                            modifier = Modifier.size(20.dp),
                            contentDescription = null
                        )
                        FootLottieAnimation(
                            modifier = Modifier
                                .size(30.dp)
                                .offset(y = (-8).dp),
                            animation = R.raw.goal
                        )
                    }
                } else {
                    Image(
                        painter = painterResource(id = eventIcon),
                        modifier = Modifier.size(20.dp),
                        contentDescription = null
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Event Details
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FootPlayerImage(
                        url = event.team?.logo.toStringOrEmpty(),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(event.type.handleEventTitle()).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                when (event.type) {
                    EventType.SUBSTITUTION.eventType -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = event.player?.name.toStringOrEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = greenColor
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowBack, // Placeholder for exchange icon
                                contentDescription = null,
                                modifier = Modifier
                                    .size(12.dp)
                                    .padding(horizontal = 4.dp)
                                    .graphicsLayer(rotationZ = 135f),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = event.assist?.name.toStringOrEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = redColor
                            )
                        }
                    }

                    else -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = event.player?.name.toStringOrEmpty(),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (event.player?.id == motmId && motmId != null) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        event.assist?.name?.let {
                            Text(
                                text = "Assist: $it",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            // Player Photo
            FootPlayerImage(
                url = event.player?.photo.toStringOrEmpty(),
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}


@Composable
private fun EventPlayerRow(
    playerInfo: FixtureDetail.Response.Event.PlayerInfo?,
    type: String?,
    isAssist: Boolean = false,
    motmId: Int? = null,
    onPlayerClick: (PlayerNav) -> Unit,
) {
    if (playerInfo == null) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                playerInfo.id?.let {
                    onPlayerClick(
                        PlayerNav(
                            id = it.toStringOrEmpty(),
                            teamId = "",
                            teamName = "",
                            name = playerInfo.name.toStringOrEmpty(),
                            logo = playerInfo.photo.toStringOrEmpty()
                        )
                    )
                }
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(45.dp)
                .padding(start = 10.dp, end = 10.dp)
                .align(Alignment.CenterVertically),
            contentAlignment = Alignment.Center
        ) {
            if (type == EventType.SUBSTITUTION.eventType) {
                Text(
                    text = if (isAssist) "OUT" else "IN",
                    modifier = Modifier.align(Alignment.Center),
                    fontSize = 11.sp,
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        color = if (isAssist) redColor else greenColor
                    )
                )
            } else {
                if (type.toStringOrEmpty().isGoal()) {
                    Image(
                        painter = painterResource(id = R.drawable.goal_event),
                        modifier = Modifier
                            .size(18.dp)
                            .align(Alignment.BottomCenter),
                        contentDescription = "EventType"
                    )
                    FootLottieAnimation(
                        modifier = Modifier
                            .size(18.dp)
                            .offset(x = 7.dp, y = (-13).dp),
                        animation = R.raw.goal
                    )
                } else {
                    Image(
                        painter = painterResource(id = type.handleEvent()),
                        modifier = Modifier
                            .size(25.dp)
                            .align(Alignment.Center),
                        contentDescription = "EventType"
                    )
                }
            }
        }
        Text(
            text = playerInfo.name?:"Unknown Player",
            modifier = Modifier.weight(.7f),
            fontSize = 16.sp,
            textAlign = TextAlign.Start,
            style = TextStyle(fontWeight = FontWeight.ExtraLight)
        )

        if (playerInfo.id == motmId && motmId != null) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "MOTM",
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(20.dp),
                tint = Color(0xFFFFD700) // Gold color
            )
        }

        FootPlayerImage(
            url = playerInfo.photo.toStringOrEmpty(),
            modifier = Modifier
                .size(50.dp)
                .padding(5.dp)
                .clip(CircleShape)
                .then(
                    if (type == EventType.SUBSTITUTION.eventType) {
                        Modifier.border(
                            width = 1.dp,
                            color = if (isAssist) redColor else greenColor,
                            shape = CircleShape
                        )
                    } else Modifier
                )
        )
    }
}

val greenColor = Color("#1DB954".toColorInt())
val redColor = Color("#FF3322".toColorInt())
val greyColor = Color("#0000001A".toColorInt())
val headerColor = Color("#0000001A".toColorInt())

@Composable
private fun EventItem(
    fixtureEvent: FixtureDetail.Response.Event,
    onPlayerClick: (PlayerNav) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        if (fixtureEvent.type == EventType.SUBSTITUTION.eventType) {
            Row(
                modifier = Modifier
                    .padding(2.dp)
                    .align(Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FootPlayerImage(
                    url = fixtureEvent.player?.photo.toStringOrEmpty(),
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .clickable {
                            if (fixtureEvent.player?.id == null) {
                                return@clickable
                            }
                            fixtureEvent.player?.apply {
                                onPlayerClick.invoke(
                                    PlayerNav(
                                        id.toStringOrEmpty(),
                                        teamId = "",
                                        teamName = "",
                                        name = name.toStringOrEmpty(),
                                        logo = photo.toStringOrEmpty()
                                    )
                                )
                            }
                        },

                    )
                MinSpace()
                Image(
                    painter = painterResource(id = fixtureEvent.type.handleEvent()),
                    contentDescription = "Event Type",
                    modifier = Modifier.size(15.dp)
                )
                MinSpace()
                FootPlayerImage(
                    url = fixtureEvent.assist?.photo.toStringOrEmpty(),
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .debounceClick {
                            if (fixtureEvent.assist?.id == null) {
                                return@debounceClick
                            }
                            fixtureEvent.assist?.apply {
                                onPlayerClick.invoke(
                                    PlayerNav(
                                        id.toStringOrEmpty(),
                                        teamId = "",
                                        teamName = "",
                                        name = name.toStringOrEmpty(),
                                        logo = photo.toStringOrEmpty()
                                    )
                                )
                            }
                        }

                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .align(Alignment.CenterHorizontally)
            ) {

                FootPlayerImage(
                    url = fixtureEvent.player?.photo.toStringOrEmpty(),
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .align(Alignment.TopCenter)
                        .debounceClick {
                            if (fixtureEvent.player?.id == null) {
                                return@debounceClick
                            }
                            fixtureEvent.player?.apply {
                                onPlayerClick.invoke(
                                    PlayerNav(
                                        id.toStringOrEmpty(),
                                        teamId = "",
                                        teamName = "",
                                        name = name.toStringOrEmpty(),
                                        logo = photo.toStringOrEmpty()
                                    )
                                )
                            }
                        }
                )
                Box(
                    Modifier
                        .size(15.dp)
                        .align(Alignment.BottomEnd)
                ) {
                    Image(
                        painter = painterResource(id = fixtureEvent.type.handleEvent()),
                        contentDescription = "EventType",

                        modifier = Modifier
                            .size(15.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(4.dp)

                    )

                }
            }
        }

        MinSpace()/*Image(
            painter = painterResource(id = fixtureEvent.type.handleEvent()),
            contentDescription = "",
            colorFilter = if (fixtureEvent.type != EventType.RED_CARD.eventType && fixtureEvent.type != EventType.YELLOW_CARD.eventType) ColorFilter.tint(
                color = MaterialTheme.colorScheme.primary
            ) else null,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )*/
        if (fixtureEvent.type == EventType.RED_CARD.eventType || fixtureEvent.type == EventType.YELLOW_CARD.eventType) {
            MinSpace()
        }
        if (fixtureEvent.type == EventType.SUBSTITUTION.eventType) {
            Row(
                modifier = Modifier
                    .padding(2.dp)
                    .align(Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = fixtureEvent.player?.name ?: fixtureEvent.team?.name.toStringOrEmpty(),
                    modifier = Modifier.weight(1f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.End,
                    style = TextStyle(fontWeight = FontWeight.Light),
                    color = redColor
                )
                Text(" - ")
                Text(
                    text = fixtureEvent.assist?.name?:"Unknown Player",
                    modifier = Modifier.weight(1f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Start,
                    color = greenColor
                )
            }
        } else {
            Text(
                text = fixtureEvent.player?.name ?: fixtureEvent.team?.name.toStringOrEmpty(),
                modifier = Modifier
                    .wrapContentWidth()
                    .align(Alignment.CenterHorizontally),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                style = TextStyle(fontWeight = FontWeight.Light)
            )
        }
        Row(Modifier.align(Alignment.CenterHorizontally)) {

            Text(
                text = fixtureEvent.type.handleTitle(),
                fontSize = 12.sp,
                modifier = Modifier
                    .wrapContentWidth()
                    .align(Alignment.CenterVertically),
                textAlign = TextAlign.Center,
                style = TextStyle(fontWeight = FontWeight.Light),
            )
        }
        Space()
    }
}


// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Event Loading (Light)", showBackground = true)
@Preview(name = "Event Loading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun EventScreenLoadingPreview() {
    FootballTheme {
        Surface {
            CommonPullToRefresh(isRefreshing = false, onRefresh = {}) {
                CircularProgressIndicator()
            }
        }
    }
}
