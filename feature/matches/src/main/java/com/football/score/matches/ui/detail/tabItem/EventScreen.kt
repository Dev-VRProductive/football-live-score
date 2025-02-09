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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.ColorFilter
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
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.data.drawable.EventType
import com.football.data.drawable.handleEvent
import com.football.data.drawable.handleTitle
import com.football.model.FixtureDetail
import com.football.model.navigation.PlayerNav
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.MinSpace
import designsystem.component.Space
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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
                EventError()
            }

            is Result.Success -> {
                val schedule = (fixtureEventsResult as Result.Success).data
                if (schedule?.isEmpty() == true) {
                    EventError()
                } else {
                    FixtureEventList(
                        lineUps = schedule,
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
private fun EventError() {
    ItemError(
        type = stringResource(R.string.match),
        item = stringResource(R.string.events)
    )
}

@Composable
fun FixtureEventList(
    modifier: Modifier = Modifier, lineUps: List<FixtureDetail.Response.Event?>?,
    onPlayerClick: (PlayerNav) -> Unit,

    ) {

    lineUps?.let {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Spacer(Modifier.height(40.dp))
            }

            itemsIndexed(lineUps) { index, event ->

                if (event != null) {
                    FixtureEventItem(
                        fixtureEvent = event, isLastItem = index.plus(1) == lineUps.size,
                        onPlayerClick = onPlayerClick
                    )
                }
            }
        }
    }


}


@Composable
fun FixtureEventItem(
    modifier: Modifier = Modifier,
    fixtureEvent: FixtureDetail.Response.Event,
    isLastItem: Boolean = false,
    onPlayerClick: (PlayerNav) -> Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        if (!isLastItem) {
            VerticalDivider(
                /*
                                color = if (isSystemInDarkTheme()) Color.White else greyColor,
                */
                thickness = 1.dp,
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .align(Alignment.Center)
            )
        }
        Row(modifier = Modifier.fillMaxWidth()) {

            if (fixtureEvent.team?.id == matchDetailViewModel.getTeam1()) {

                EventItem(
                    fixtureEvent, onPlayerClick,
                    Modifier
                        .fillMaxWidth()
                        .weight(0.5f),

                    )
                Spacer(modifier = Modifier.weight(0.5f))

            } else {

                Spacer(modifier = Modifier.weight(0.5f))
                EventItem(
                    fixtureEvent, onPlayerClick, Modifier
                        .fillMaxWidth()
                        .weight(0.5f)
                        .padding(start = 20.dp)
                )
            }

        }
        val text = buildString {
            append(fixtureEvent.time?.elapsed?.toStringOrEmpty().plus("'"))
            if (fixtureEvent.time?.extra != null) {
                append(" + ${fixtureEvent.time?.extra}'")
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .background(Color.White, shape = CircleShape)
                .border(
                    BorderStroke(
                        1.dp, if (isSystemInDarkTheme()) Color.White else greyColor
                    ), // Border width and color
                    shape = CircleShape // Circular border
                )
                .sizeIn(minWidth = 20.dp, minHeight = 20.dp), contentAlignment = Alignment.Center
        ) {
            Text(
                text,
                fontSize = 14.sp,
                color = greenColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 2.dp, bottom = 2.dp)

            )
        }


    }
}

val greenColor = Color(android.graphics.Color.parseColor("#1DB954"))
val redColor = Color(android.graphics.Color.parseColor("#FF3322"))
val greyColor = Color(android.graphics.Color.parseColor("#4FC2B754"))
val headerColor = Color(android.graphics.Color.parseColor("#4F00004F"))

@Composable
private fun EventItem(
    fixtureEvent: FixtureDetail.Response.Event, onPlayerClick: (PlayerNav) -> Unit,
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
                AsyncImage(
                    model = fixtureEvent.player?.photo.toStringOrEmpty(), contentDescription = "",
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .clickable {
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
                        }, placeholder = painterResource(R.drawable.ic_default_user),
                    error = painterResource(R.drawable.ic_default_user)

                )
                MinSpace()
                Image(
                    painter = painterResource(id = fixtureEvent.type.handleEvent()),
                    contentDescription = "",
                    colorFilter = if (fixtureEvent.type != EventType.RED_CARD.eventType && fixtureEvent.type != EventType.YELLOW_CARD.eventType) ColorFilter.tint(
                        color = MaterialTheme.colorScheme.primary
                    ) else null,
                    modifier = Modifier
                        .size(15.dp)
                )
                MinSpace()
                AsyncImage(
                    model = fixtureEvent.assist?.photo.toStringOrEmpty(), contentDescription = "",
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .clickable {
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
                        }, placeholder = painterResource(R.drawable.ic_default_user),
                    error = painterResource(R.drawable.ic_default_user)

                )
            }
        } else {
            Box(modifier = Modifier
                .size(35.dp)
                .align(Alignment.CenterHorizontally)) {

                AsyncImage(
                    model = fixtureEvent.player?.photo.toStringOrEmpty(), contentDescription = "",
                    modifier = Modifier
                        .size(35.dp)
                        .clip(CircleShape)
                        .align(Alignment.TopCenter)
                        .clickable {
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
                        }, placeholder = painterResource(R.drawable.ic_default_user),
                    error = painterResource(R.drawable.ic_default_user)

                )
                F11Card(Modifier
                    .size(18.dp)
                    .align(Alignment.BottomEnd), shape = CircleShape) {

                    Box {
                        Image(
                            painter = painterResource(id = fixtureEvent.type.handleEvent()),
                            contentDescription = "",
                            colorFilter = if (fixtureEvent.type != EventType.RED_CARD.eventType && fixtureEvent.type != EventType.YELLOW_CARD.eventType) ColorFilter.tint(
                                color = MaterialTheme.colorScheme.primary
                            ) else null,
                            modifier = Modifier
                                .size(15.dp).align(Alignment.Center)
                        )
                    }
                }
            }
        }

        MinSpace()
        /*Image(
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
                    text = fixtureEvent.player?.name.toStringOrEmpty(),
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
                text = fixtureEvent.player?.name.toStringOrEmpty(),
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
                color = if (isSystemInDarkTheme()) Color.LightGray else headerColor
            )
        }
        Space()
    }
}
