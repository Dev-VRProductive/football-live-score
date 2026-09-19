package com.football.score.matches.ui.detail.tabItem

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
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
import com.football.data.drawable.isGoal
import com.football.model.FixtureDetail
import com.football.model.navigation.PlayerNav
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.score.matches.ui.detail.tabItem.component.BettingOddsCard
import com.football.score.matches.ui.detail.tabItem.component.MOTMCard
import com.football.score.matches.ui.detail.tabItem.component.MatchInfoCard
import com.football.score.matches.ui.detail.tabItem.component.TopPlayersCard
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.FootPlayerImage
import designsystem.component.StatsLoading
import designsystem.component.debounceClick
import designsystem.theme.FootballTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun EventScreen(
    modifier: Modifier = Modifier,
    fixtureId: String,
    onPlayerClick: (PlayerNav) -> Unit,
    showEvents: Boolean = true,
    onVideoClick: (String) -> Unit = {},
    matchHighlightsSlot: (@Composable (homeTeam: String, awayTeam: String) -> Unit)? = null,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val matchDetails by matchDetailViewModel.matchDetails.collectAsStateWithLifecycle(initialValue = Result.Loading())

    matchDetailViewModel.logEvent(AnalyticsEvent.TabName.EVENTS)

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchDetailViewModel.loadMatchDetailsOnce()
            delay(1000)
            isRefreshing = false
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        // contentKey (not plain equality, which Crossfade uses) keys the transition on which
        // *kind* of state we're in — a pull-to-refresh still produces a new Result.Success each
        // time, and animating on every data refresh (rather than only on loading->content->error
        // transitions) would just add unwanted flicker. Unlike the previous Crossfade-based
        // version, the content lambda below is handed the actual per-transition `result`, not a
        // derived tag that then re-reads the live matchDetails — that re-read could observe
        // matchDetails having already moved on to Error while the "content" slot was still
        // fading out, crashing an unconditional `as Result.Success` cast.
        AnimatedContent(
            targetState = matchDetails,
            contentKey = { result ->
                when (result) {
                    is Result.Loading -> "loading"
                    is Result.Error -> "error"
                    is Result.Success -> "content"
                }
            },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "eventsContentState"
        ) { result ->
            when (result) {
                is Result.Error -> {
                    EventError(result.exception, onRefresh)
                }

                is Result.Success -> {
                    val data = result.data
                    val schedule = data.events
                    if (schedule?.isEmpty() == true && showEvents) {
                        EventError(onRetry = onRefresh)
                    } else {
                        FixtureEventList(
                            lineUps = schedule, onPlayerClick = onPlayerClick,
                            onVideoClick = onVideoClick,
                            showEvents = showEvents,
                            matchHighlightsSlot = matchHighlightsSlot,
                            matchDetailViewModel = matchDetailViewModel,
                            fixtureData = data
                        )
                    }
                }

                is Result.Loading -> {
                    // Purpose-built shimmer instead of a bare spinner that jump-cuts to content —
                    // same reasoning as MatchHeaderCenterSkeleton in MatchHeader.kt.
                    StatsLoading(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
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
    showEvents: Boolean = true,
    matchHighlightsSlot: (@Composable (homeTeam: String, awayTeam: String) -> Unit)? = null,
    matchDetailViewModel: MatchDetailViewModel,
    fixtureData: FixtureDetail.Response?
) {
    val oddsResult by matchDetailViewModel.odds.collectAsStateWithLifecycle()
    val motmId = fixtureData?.let { matchDetailViewModel.getMotmPlayerId(it) }

    val motmPlayer = remember(fixtureData, motmId) {
        fixtureData?.players?.flatMap { it?.players ?: emptyList() }
            ?.find { it?.player?.id == motmId }
    }

    val isMatchFinished = remember(fixtureData) {
        fixtureData?.fixture?.status?.short?.let {
            it == "FT" || it == "AET" || it == "PEN"
        } ?: false
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        if (!showEvents) {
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
                    val homeTeam = fixtureData.teams?.home?.name ?: ""
                    val awayTeam = fixtureData.teams?.away?.name ?: ""
                    if (homeTeam.isNotEmpty() && awayTeam.isNotEmpty()) {
                        matchHighlightsSlot?.invoke(homeTeam, awayTeam)
                    }
                }
            }
        }

        if (showEvents) {
            itemsIndexed(
                items = lineUps ?: emptyList(),
                key = { index, event ->
                    // Creating a robust key: time + type + playerID + index to prevent duplicate key crashes
                    "${event?.time?.elapsed}_${event?.type}_${event?.player?.id ?: index}_$index"
                }
            ) { index, event ->
                if (event != null) {
                    // Information Column
                    val playerNumbers = remember(fixtureData) {
                        val map = mutableMapOf<Int, Int>()
                        fixtureData?.players?.forEach { team ->
                            team?.players?.forEach { p ->
                                val id = p?.player?.id
                                val num = p?.statistics?.firstOrNull()?.games?.number
                                if (id != null && num != null && num > 0) map[id] = num
                            }
                        }
                        fixtureData?.lineups?.forEach { lineup ->
                            lineup?.startXI?.forEach { p ->
                                val id = p?.player?.id
                                val num = p?.player?.number
                                if (id != null && num != null && num > 0) if (!map.containsKey(id)) map[id] =
                                    num
                            }
                            lineup?.substitutes?.forEach { p ->
                                val id = p?.player?.id
                                val num = p?.player?.number
                                if (id != null && num != null && num > 0) if (!map.containsKey(id)) map[id] =
                                    num
                            }
                        }
                        map
                    }
                    val isHome = event.team?.id == fixtureData?.teams?.home?.id
                    FixtureTimelineLeftRightEvent(
                        event = event,
                        isHome = isHome,
                        onPlayerClick = onPlayerClick,
                        playerNumbers = playerNumbers
                    )
                }
            }
        }
    }
}

@Composable
fun FixtureTimelineLeftRightEvent(
    modifier: Modifier = Modifier,
    event: FixtureDetail.Response.Event,
    isHome: Boolean,
    onPlayerClick: (PlayerNav) -> Unit,
    playerNumbers: Map<Int, Int> = emptyMap()
) {
    val lineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(
                    color = lineColor,
                    start = Offset(size.width / 2, 0f),
                    end = Offset(size.width / 2, size.height),
                    strokeWidth = 2.dp.toPx()
                )
            }
            .padding(vertical = 4.dp), // reduced padding slightly as the cards themselves have padding
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Side
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp, end = 12.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (isHome) {
                EventContent(
                    event = event,
                    isHome = true,
                    onPlayerClick = onPlayerClick,
                    playerNumbers = playerNumbers
                )
            }
        }

        EventTime(event = event)

        // Right Side
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp, end = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (!isHome) {
                EventContent(
                    event = event,
                    isHome = false,
                    onPlayerClick = onPlayerClick,
                    playerNumbers = playerNumbers
                )
            }
        }
    }
}

@Composable
private fun EventTime(event: FixtureDetail.Response.Event) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(44.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${event.time?.elapsed}${event.time?.extra?.let { "+$it" } ?: ""}'",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// Plain fontSize/color Text left the digit visibly riding high in the badge circle — Android's
// default font padding reserves extra space above the glyph than below it. includeFontPadding =
// false plus a Center-aligned, trimmed line height is what actually centers it.
private val jerseyBadgeTextStyle = TextStyle(
    color = Color.White,
    fontSize = 9.sp,
    fontWeight = FontWeight.ExtraBold,
    textAlign = TextAlign.Center,
    lineHeight = 9.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both
    )
)

@Composable
private fun EventContent(
    event: FixtureDetail.Response.Event,
    isHome: Boolean,
    onPlayerClick: (PlayerNav) -> Unit,
    playerNumbers: Map<Int, Int> = emptyMap()
) {
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .debounceClick {
                event.player?.apply {
                    onPlayerClick(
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
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = if (isHome) Alignment.Start else Alignment.End
        ) {
            // Header Row: Player Image and Event Icon at the top
            val playerNum = event.player?.id?.let { playerNumbers[it] }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isHome) Arrangement.Start else Arrangement.End
            ) {
                if (isHome) {
                    if (event.player?.id != null) {
                        Box(contentAlignment = Alignment.Center) {
                            FootPlayerImage(
                                url = "https://media.api-sports.io/football/players/${event.player?.id}.png",
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                            )
                            if (playerNum != null && playerNum > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        // Nudged outward so it peeks off the photo's corner
                                        // instead of sitting on top of it (BottomEnd alone
                                        // placed it square on the corner, covering a chunk of
                                        // the player's face).
                                        .offset(x = 3.dp, y = 3.dp)
                                        .size(17.dp)
                                        .clip(CircleShape)
                                        .background(greenColor)
                                        .border(1.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = playerNum.toString(),
                                        style = jerseyBadgeTextStyle
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    EventIcon(event = event)
                } else {
                    EventIcon(event = event)
                    if (event.player?.id != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(contentAlignment = Alignment.Center) {
                            FootPlayerImage(
                                url = "https://media.api-sports.io/football/players/${event.player?.id}.png",
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                            )
                            if (playerNum != null && playerNum > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        // Nudged outward so it peeks off the photo's corner
                                        // instead of sitting on top of it (BottomEnd alone
                                        // placed it square on the corner, covering a chunk of
                                        // the player's face).
                                        .offset(x = 3.dp, y = 3.dp)
                                        .size(17.dp)
                                        .clip(CircleShape)
                                        .background(greenColor)
                                        .border(1.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = playerNum.toString(),
                                        style = jerseyBadgeTextStyle
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Information below the image/icon
            val playerName = event.player?.name?.takeIf { it.isNotBlank() } ?: "Player"
            Text(
                text = playerName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                textAlign = if (isHome) TextAlign.Start else TextAlign.End
            )

            if (event.type == EventType.SUBSTITUTION.eventType) {
                val assistName = event.assist?.name?.takeIf { it.isNotBlank() } ?: "Player"
                Text(
                    text = "Out: $assistName",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    textAlign = if (isHome) TextAlign.Start else TextAlign.End
                )
            } else if (!event.assist?.name.isNullOrBlank()) {
                val assistName = event.assist?.name.toStringOrEmpty()
                Text(
                    text = "Assist: $assistName",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    textAlign = if (isHome) TextAlign.Start else TextAlign.End
                )
            }

            // Additional Information (detail/comments)
            val extraInfo = event.detail?.takeIf { it.isNotBlank() }
                ?: event.comments?.takeIf { it.isNotBlank() }

            if (extraInfo != null && extraInfo != event.assist?.name) {
                Text(
                    text = extraInfo,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    textAlign = if (isHome) TextAlign.Start else TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun EventIcon(event: FixtureDetail.Response.Event) {
    val eventIcon = event.type.toStringOrEmpty().handleEvent()
    if (event.type.toStringOrEmpty().isGoal()) {
        Image(
            painter = painterResource(id = R.drawable.goal_event),
            modifier = Modifier.size(18.dp),
            contentDescription = null
        )
    } else {
        Image(
            painter = painterResource(id = eventIcon),
            modifier = Modifier.size(18.dp),
            contentDescription = null
        )
    }
}


val greenColor = Color("#1DB954".toColorInt())
val redColor = Color("#FF3322".toColorInt())
val greyColor = Color("#0000001A".toColorInt())
val headerColor = Color("#0000001A".toColorInt())


// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Event Loading (Light)", showBackground = true)
@Preview(
    name = "Event Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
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
