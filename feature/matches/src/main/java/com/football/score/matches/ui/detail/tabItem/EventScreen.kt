package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.data.drawable.EventType
import com.football.data.drawable.handleEvent
import com.football.data.drawable.handleTitle
import com.football.model.FixtureDetail
import com.football.model.navigation.PlayerNav
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.ItemError
import designsystem.component.CommonPullToRefresh
import designsystem.component.FootPlayerImage
import designsystem.component.MinSpace
import designsystem.component.Space
import designsystem.component.debounceClick
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.core.graphics.toColorInt
import com.football.data.drawable.handleEventTitle
import com.football.data.drawable.isGoal
import designsystem.F11Card
import designsystem.component.FootLottieAnimation
import designsystem.component.SmallSpace

@Composable
fun EventScreen(
    modifier: Modifier = Modifier,
    fixtureId: String,
    onPlayerClick: (PlayerNav) -> Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var fixtureEventsResult by remember {
        mutableStateOf<Result<List<FixtureDetail.Response.Event?>?>>(
            Result.Loading()
        )
    }
    matchDetailViewModel.logEvent(AnalyticsEvent.TabName.EVENTS)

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
                fixtureEventsResult = Result.Success(it.data.events)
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
                        lineUps = schedule, onPlayerClick = onPlayerClick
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
    modifier: Modifier = Modifier, lineUps: List<FixtureDetail.Response.Event?>?,
    onPlayerClick: (PlayerNav) -> Unit,

    ) {

    lineUps?.let {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            itemsIndexed(lineUps) { index, event ->

                if (event != null) {
                    FixtureNewEventItem(
                        fixtureEvent = event,
                        onPlayerClick = onPlayerClick
                    )
                }
            }
        }
    }


}


@Composable
fun FixtureNewEventItem(
    modifier: Modifier = Modifier,
    fixtureEvent: FixtureDetail.Response.Event,
    onPlayerClick: (PlayerNav) -> Unit
) {
    F11Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(
            Modifier
                .padding(5.dp)
                .fillMaxWidth()
        ) {

            // Header Row (Team logo + Event type title + Time)
            Box(
                Modifier
                    .padding(start = 5.dp, end = 5.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FootPlayerImage(
                        url = fixtureEvent.team?.logo.toStringOrEmpty(),
                        modifier = Modifier.size(25.dp)
                    )
                    SmallSpace()
                    Text(
                        text = stringResource(fixtureEvent.type.handleEventTitle()).uppercase(),
                        style = TextStyle(fontWeight = FontWeight.ExtraLight, fontSize = 10.sp)
                    )

                }

                val elapsedTime = buildString {
                    append(fixtureEvent.time?.elapsed?.toStringOrEmpty().plus("'"))
                    fixtureEvent.time?.extra?.let { append(" + ${it}'") }
                }

                Text(
                    text = elapsedTime,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 5.dp),
                    style = TextStyle(fontWeight = FontWeight.Light, fontSize = 16.sp)
                )
            }

            MinSpace()
            HorizontalDivider(thickness = 1.dp)
            MinSpace()

            // Event content
            when (fixtureEvent.type) {
                EventType.SUBSTITUTION.eventType -> {
                    EventPlayerRow(
                        fixtureEvent.player,
                        type = fixtureEvent.type,
                        isAssist = false,
                        onPlayerClick
                    )
                    EventPlayerRow(
                        fixtureEvent.assist,
                        type = fixtureEvent.type,
                        isAssist = true,
                        onPlayerClick
                    )

                }

                else -> {
                    EventPlayerRow(
                        fixtureEvent.player,
                        type = fixtureEvent.type,
                        isAssist = false,
                        onPlayerClick
                    )
                }
            }
        }
    }
}


@Composable
private fun EventPlayerRow(
    playerInfo: FixtureDetail.Response.Event.PlayerInfo?,
    type: String?,
    isAssist: Boolean = false,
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
            text = playerInfo.name.toStringOrEmpty(),
            modifier = Modifier.weight(.7f),
            fontSize = 16.sp,
            textAlign = TextAlign.Start,
            style = TextStyle(fontWeight = FontWeight.ExtraLight)
        )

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
                    text = fixtureEvent.assist?.name.toStringOrEmpty(),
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
