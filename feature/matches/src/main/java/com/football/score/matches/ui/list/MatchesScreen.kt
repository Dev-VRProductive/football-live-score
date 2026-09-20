package com.football.score.matches.ui.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.FixtureType
import com.football.common.R
import com.football.common.Utils
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.AdItem
import com.football.model.Filter
import com.football.model.Fixtures
import com.football.model.HideAll
import com.football.model.League
import com.football.model.LeagueHeader
import com.football.model.ListItem
import com.football.model.MatchUiModel
import com.football.model.SignIn
import com.football.score.app.ads.manager.BannerAdManager
import com.football.score.app.ads.manager.NativeAdManager
import com.football.score.app.ads.ui.AdmobNative
import com.football.score.app.ads.ui.FormatAd
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.MatchItem
import com.football.ui.stability.StableLeagueHeader
import com.football.ui.stability.StableMatchUiModel
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.DynamicTabRow
import designsystem.component.LiveChip
import designsystem.component.NotificationPermissionRequest
import designsystem.component.ShimmerLoading
import designsystem.component.SmallFlagIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
    modifier: Modifier = Modifier,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    matchDate: String? = null,
    currentMatchDate: (String) -> Unit,
    onVideoClick: (String) -> Unit = {},
    onOverflowState: (
        sortByTime: Boolean,
        onToggleSortByTime: () -> Unit,
        onCollapseAllLeagues: () -> Unit,
        onExpandAllLeagues: () -> Unit
    ) -> Unit = { _, _, _, _ -> },
    matchViewModel: MatchViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    // The overflow menu (⋮ next to the calendar icon) lives in the shared top app bar, outside
    // this screen's composition — push our state/actions up each time sortByTime changes instead
    // of rendering the menu here, mirroring how currentMatchDate/matchDateChange are hoisted.
    val sortByTime by matchViewModel.sortByTime.collectAsStateWithLifecycle(initialValue = false)
    LaunchedEffect(sortByTime) {
        onOverflowState(
            sortByTime,
            { matchViewModel.toggleSortByTime() },
            { matchViewModel.collapseAllLeagues() },
            { matchViewModel.expandAllLeagues() }
        )
    }
    var tabs by remember { mutableStateOf(Utils.generateDateSequenceAsLong(context)) }
    var tabIndex by remember { mutableIntStateOf(tabs.size / 2) }

    // ✅ Correct PagerState setup
    val pagerState = rememberPagerState(
        initialPage = tabIndex,
        pageCount = { tabs.size }
    )
    var adUnit by remember { mutableStateOf<com.football.model.AdUnit?>(null) }

    // Prefetch listing ad for maximum performance
    LaunchedEffect(Unit) {
        matchViewModel.getAdListing().collectLatest {
            if (it != null) {
                adUnit = it
                if (it.adUnit.isNotEmpty() && BannerAdManager.needsPreload(it.adUnit)) {
                    BannerAdManager.preloadAd(context, it.adUnit)
                }
            }
        }
    }

    var showPermissionRequest by remember { mutableStateOf(false) }

    // Delay the permission request by 1 second
    LaunchedEffect(Unit) {
        delay(1000) // 1 second delay
        showPermissionRequest = true
    }
    if (showPermissionRequest) {
        NotificationPermissionRequest {
            matchViewModel.logEventForEnableNotifications()
            Timber.d("Permission Notification permission granted!")
        }
    }
    // ✅ Sync `tabIndex` with `pagerState.currentPage`
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            tabIndex = page
        }
    }
    LaunchedEffect(tabIndex) {
        delay(250.milliseconds) // Debounce rapid tab swiping
        matchViewModel.logScreenEvent(tabs[tabIndex].second)
        currentMatchDate.invoke(tabs[tabIndex].second)
    }
    LaunchedEffect(matchDate) {
        if (matchDate?.isNotEmpty() == true) {
            tabs = Utils.generateDateSequenceAsLong(context, matchDate)
            tabIndex = tabs.size / 2
        }
    }

    // ✅ Sync `pagerState` with `tabIndex`
    LaunchedEffect(tabIndex) {
        if (pagerState.currentPage != tabIndex) {
            pagerState.scrollToPage(tabIndex)
        }
    }

    val tabRowHeight = 48.dp
    val maxScroll = with(LocalDensity.current) { tabRowHeight.toPx() }
    var scrollOffset by remember { mutableFloatStateOf(0f) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                val newOffset = (scrollOffset + delta).coerceIn(-maxScroll, 0f)
                val consumed = newOffset - scrollOffset
                scrollOffset = newOffset
                return Offset(0f, consumed)
            }
        }
    }

    val scrollProgress = (1f + scrollOffset / maxScroll).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
    ) {
        val items = tabs.map { it.first }

        // Removed Trending Carousel from sticky header

        // ✅ Collapsible Tab Row
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(tabRowHeight * scrollProgress)
                .graphicsLayer { alpha = scrollProgress }
        ) {
            DynamicTabRow(tabs = items, selectedIndex = tabIndex) { index ->
                tabIndex = index
            }
        }

        // ✅ Pager Scroll updates Tab
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            beyondViewportPageCount = 1
        ) { index ->
            key(tabs[index].second) {
                val isToday = Utils.isTodayDate(tabs[index].second)
                val isSelected = pagerState.currentPage == index
                if (isToday) {
                    TodayMatchListing(
                        date = tabs[index],
                        onFixtureClick = onFixtureClick,
                        onLeagueClick = onLeagueClick,
                        onVideoClick = onVideoClick,
                        matchViewModel = matchViewModel,
                        isSelected = isSelected
                    )
                } else {
                    MatchListing(
                        date = tabs[index],
                        onFixtureClick = onFixtureClick,
                        onLeagueClick = onLeagueClick,
                        onVideoClick = onVideoClick,
                        matchViewModel = matchViewModel,
                        isSelected = isSelected
                    )
                }
            }
        }
    }
}

// Removed MatchesScreenPreview due to unhoisted ViewModel. Previews focus on the stateless Content variants.


@Composable
fun MatchListing(
    date: Pair<String, String>,
    matchViewModel: MatchViewModel = hiltViewModel(),
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    onVideoClick: (String) -> Unit = {},
    isSelected: Boolean
) {
    val hasCache = remember(date.second) { matchViewModel.hasFetchedBefore(date.second, false) }
    val shouldLoad = isSelected || hasCache

    val matchFlow = remember(date.second, shouldLoad) {
        if (shouldLoad) {
            matchViewModel.getMatches(date.second, false)
        } else {
            kotlinx.coroutines.flow.flowOf(Result.Loading())
        }
    }
    val fixtures by matchFlow.collectAsStateWithLifecycle(initialValue = Result.Loading())
    val followedTeamIds by matchViewModel.followedTeamIds.collectAsStateWithLifecycle(initialValue = emptySet())

    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            // Re-triggering the fetch logic via ViewModel if needed,
            // though collectAsStateWithLifecycle will keep the latest result.
            // For forced refresh, we rely on the ViewModel's specific trigger.
            matchViewModel.getMatchesWithPullToRefresh(date.second, false).collectLatest {
                delay(200.milliseconds)
                isRefreshing = false
            }
        }
    }

    MatchListingContent(
        fixtures = fixtures,
        followedTeamIds = followedTeamIds,
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        onFixtureClick = onFixtureClick,
        onLeagueClick = onLeagueClick,
        onVideoClick = onVideoClick,
        matchViewModel = matchViewModel
    )
}

@Composable
fun MatchListingContent(
    fixtures: Result<List<ListItem>>,
    followedTeamIds: Set<Int> = emptySet(),
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    onVideoClick: (String) -> Unit = {},
    matchViewModel: MatchViewModel? = null
) {
    CommonPullToRefresh(isRefreshing, onRefresh) {
        when (fixtures) {
            is Result.Error -> MatchError(
                false,
                exception = fixtures.exception,
                onRetry = onRefresh
            )

            is Result.Success -> {
                val schedule = fixtures.data
                if (schedule.isNotEmpty()) {
                    Column(Modifier.fillMaxSize()) {
                        if (followedTeamIds.isNotEmpty()) {
                            val followingMatches = remember(schedule, followedTeamIds) {
                                schedule.filterIsInstance<MatchUiModel>().filter {
                                    followedTeamIds.contains(it.homeTeamId) ||
                                            followedTeamIds.contains(it.awayTeamId)
                                }
                            }
                            FollowingSection(
                                matches = followingMatches,
                                onFixtureClick = onFixtureClick
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            FixtureItems(
                                fixtures = schedule,
                                onFixtureClick = onFixtureClick,
                                onLeagueClick = onLeagueClick,
                                fixtureType = FixtureType.LISTING,
                                onVideoClick = onVideoClick,
                                matchViewModel = matchViewModel
                            )
                        }
                    }
                } else {
                    MatchError(liveMatch = false, onRetry = onRefresh)
                }
            }

            is Result.Loading -> {
                ShimmerLoading(
                    modifier = Modifier
                        .size(Dp.Infinity, 100.dp)
                        .padding(5.dp)
                )
            }
        }

    }

}

/**
 * Pinned above the date-grouped league list (not its own scroll region — small, bounded
 * content) so a signed-in-feeling personalization is visible before scrolling, matching
 * FotMob's "Following" section on its Matches home. Only rendered once the user actually
 * follows at least one team — otherwise it's a section with nothing meaningful to show.
 */
@Composable
private fun FollowingSection(
    matches: List<MatchUiModel>,
    onFixtureClick: (Fixtures.Response) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(id = R.string.following_section_title),
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (matches.isEmpty()) {
            Text(
                text = stringResource(id = R.string.no_following_matches_today),
                style = TextStyle(
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            )
        } else {
            matches.forEach { match ->
                F11Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    MatchItem(
                        fixtureItem = StableMatchUiModel(match),
                        onFixtureClick = onFixtureClick,
                        fixtureType = FixtureType.LISTING
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider()
    }
}

val mockLeague = League(
    id = 140,
    name = "La Liga",
    country = "Spain",
    logo = "https://media.api-sports.io/football/leagues/140.png",
    flag = "https://media.api-sports.io/flags/es.svg"
)

val mockLeagueHeader = LeagueHeader(
    league = mockLeague,
    matchCount = 1,
    isExpanded = true
)

val mockMatchUiModel = MatchUiModel(
    id = 12345,
    date = "2023-10-28T16:15:00+00:00",
    status = "Match Finished",
    statusShort = "FT",
    time = "18:15",
    homeTeamName = "Barcelona",
    homeTeamLogo = "https://media.api-sports.io/football/teams/529.png",
    homeTeamScore = "1",
    homeTeamId = 529,
    homeWinner = false,
    awayTeamName = "Real Madrid",
    awayTeamLogo = "https://media.api-sports.io/football/teams/541.png",
    awayTeamScore = "2",
    awayTeamId = 541,
    awayWinner = true,
    homeRedCards = 0,
    awayRedCards = 0,
    leagueName = "La Liga",
    leagueLogo = "https://media.api-sports.io/football/leagues/140.png",
    originalData = Fixtures.Response(null, null, null, null, null)
)

val mockFixturesList = listOf(mockLeagueHeader, mockMatchUiModel)

@Preview(name = "Light Mode", showBackground = true)
@Preview(
    name = "Dark Mode",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun MatchListingPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.background) {
            MatchListingContent(
                fixtures = Result.Success(mockFixturesList),
                isRefreshing = false,
                onRefresh = {},
                onFixtureClick = {},
                onLeagueClick = {}
            )
        }
    }
}

@Preview(name = "Loading State")
@Composable
fun MatchListingLoadingPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.background) {
            MatchListingContent(
                fixtures = Result.Loading(),
                isRefreshing = false,
                onRefresh = {},
                onFixtureClick = {},
                onLeagueClick = {}
            )
        }
    }
}

@Preview(name = "Error State")
@Composable
fun MatchListingErrorPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.background) {
            MatchListingContent(
                fixtures = Result.Error(Exception("Network error")),
                isRefreshing = false,
                onRefresh = {},
                onFixtureClick = {},
                onLeagueClick = {}
            )
        }
    }
}

@Composable
fun TodayMatchListing(
    date: Pair<String, String>,
    matchViewModel: MatchViewModel = hiltViewModel(),
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    onVideoClick: (String) -> Unit = {},
    isSelected: Boolean
) {
    val liveMatch by matchViewModel.live.collectAsStateWithLifecycle(false)

    // The LIVE button's count is independent of this page's own toggle/date-driven fetch above —
    // see MatchViewModel.refreshLiveMatchCount's doc comment for why it needs its own query
    // rather than being derived from whatever `fixtures` this page happens to be showing.
    val isTodayOrOngoing = date.first == stringResource(R.string.today) || date.first == stringResource(R.string.ongoing)
    LaunchedEffect(date.second, isTodayOrOngoing) {
        if (isTodayOrOngoing) {
            matchViewModel.refreshLiveMatchCount(date.second)
        }
    }

    val hasCache =
        remember(date.second, liveMatch) { matchViewModel.hasFetchedBefore(date.second, liveMatch) }
    val shouldLoad = isSelected || hasCache

    val matchFlow = remember(date.second, liveMatch, shouldLoad) {
        if (shouldLoad) {
            matchViewModel.getMatches(date.second, liveMatch)
        } else {
            kotlinx.coroutines.flow.flowOf(Result.Loading())
        }
    }
    val fixtures by matchFlow.collectAsStateWithLifecycle(initialValue = Result.Loading())
    val followedTeamIds by matchViewModel.followedTeamIds.collectAsStateWithLifecycle(initialValue = emptySet())

    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchViewModel.getMatchesWithPullToRefresh(date.second, liveMatch)
                .collectLatest {
                    delay(200.milliseconds)
                    isRefreshing = false
                }
        }
    }

    TodayMatchListingContent(
        date = date,
        fixtures = fixtures,
        followedTeamIds = followedTeamIds,
        liveMatch = liveMatch,
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        onFixtureClick = onFixtureClick,
        onLeagueClick = onLeagueClick,
        onVideoClick = onVideoClick,
        onToggleLive = { matchViewModel.toggleLive() },
        matchViewModel = matchViewModel
    )
}

@Composable
fun TodayMatchListingContent(
    date: Pair<String, String>,
    fixtures: Result<List<ListItem>>,
    followedTeamIds: Set<Int> = emptySet(),
    liveMatch: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    onVideoClick: (String) -> Unit = {},
    onToggleLive: () -> Unit,
    matchViewModel: MatchViewModel? = null
) {
    // Sourced from MatchViewModel's own independent query (see refreshLiveMatchCount) rather than
    // derived from `fixtures` above — deriving it from whichever list is currently on screen made
    // the same button show a different count depending on whether the LIVE toggle was already on,
    // since each toggle state's query can land on a different upstream cache snapshot.
    val liveMatchCount by (matchViewModel?.liveMatchCount ?: kotlinx.coroutines.flow.flowOf(0))
        .collectAsStateWithLifecycle(initialValue = 0)

    CommonPullToRefresh(isRefreshing, onRefresh) {
        when (fixtures) {
            is Result.Error -> MatchError(
                liveMatch,
                exception = fixtures.exception,
                onRetry = onRefresh
            )

            is Result.Success -> {
                val schedule = fixtures.data
                if (schedule.isNotEmpty()) {
                    Column(Modifier.fillMaxSize()) {
                        if (followedTeamIds.isNotEmpty()) {
                            val followingMatches = remember(schedule, followedTeamIds) {
                                schedule.filterIsInstance<MatchUiModel>().filter {
                                    followedTeamIds.contains(it.homeTeamId) ||
                                            followedTeamIds.contains(it.awayTeamId)
                                }
                            }
                            FollowingSection(
                                matches = followingMatches,
                                onFixtureClick = onFixtureClick
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            FixtureItems(
                                fixtures = schedule,
                                onFixtureClick = onFixtureClick,
                                onLeagueClick = onLeagueClick,
                                fixtureType = FixtureType.LISTING,
                                onVideoClick = onVideoClick,
                                matchViewModel = matchViewModel
                            )
                        }
                    }
                } else {
                    MatchError(liveMatch = liveMatch, onRetry = onRefresh)
                }
            }

            is Result.Loading -> {
                ShimmerLoading(
                    modifier = Modifier
                        .size(Dp.Infinity, 100.dp)
                        .padding(5.dp)
                )
            }
        }
        Box(modifier = Modifier.fillMaxSize()) {
            if (date.first == stringResource(R.string.today) || date.first == stringResource(R.string.ongoing)) {
                LiveChip(
                    // Sits at the true bottom-end corner; the "News" FAB (Scaffold's
                    // floatingActionButton slot in NiaApp.kt) is offset further up to stack
                    // above it instead of both anchoring to the same spot and overlapping.
                    // Sized and inset a bit more generously than the old FAB-adjacent spot it
                    // used to occupy — a bigger, better-cleared touch target with real elevation
                    // (see LiveChip in Chip.kt) reads as an inviting button, not fine print.
                    modifier = Modifier
                        .wrapContentWidth()
                        .heightIn(min = 44.dp)
                        .align(Alignment.BottomEnd)
                        .offset(y = (-20).dp, x = (-12).dp),
                    selected = liveMatch,
                    onSelectedChange = { onToggleLive() },
                    leadingIcon = {
                        // A plain coral dot instead of the ball icon — matches the reference look
                        // and reads as a "status" indicator (like a recording/live dot) rather
                        // than a decorative icon. Once the chip itself turns red (selected), the
                        // coral dot would nearly disappear against it, so it switches to white too.
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    if (liveMatch) Color.White else designsystem.component.liveChipDotColor(),
                                    CircleShape
                                )
                        )
                    }, label = {
                        val labelColor =
                            if (liveMatch) Color.White else designsystem.component.liveChipLabelColor()
                        // Only append a count once there's something to show — "Live 0" reads as
                        // broken/discouraging, plain "Live" doesn't.
                        if (liveMatchCount > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    stringResource(R.string.live),
                                    style = TextStyle(fontWeight = FontWeight.Bold),
                                    color = labelColor
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(
                                            designsystem.component.liveChipBadgeContainerColor(),
                                            CircleShape
                                        )
                                        .padding(horizontal = 7.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "$liveMatchCount",
                                        style = TextStyle(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ),
                                        color = designsystem.component.liveChipBadgeTextColor()
                                    )
                                }
                            }
                        } else {
                            Text(
                                stringResource(R.string.live),
                                style = TextStyle(fontWeight = FontWeight.Bold),
                                color = labelColor
                            )
                        }
                    })
            }
        }
    }
}

@Preview(name = "Today Match Listing (Light Mode)")
@Preview(
    name = "Today Match Listing (Dark Mode)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun TodayMatchListingPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.background) {
            TodayMatchListingContent(
                date = Pair("Today", "2023-10-21"),
                fixtures = Result.Success(mockFixturesList),
                liveMatch = true,
                isRefreshing = false,
                onRefresh = {},
                onFixtureClick = {},
                onLeagueClick = {},
                onToggleLive = {}
            )
        }
    }
}

@Composable
private fun MatchError(
    liveMatch: Boolean,
    exception: Throwable? = Exception(),
    onRetry: () -> Unit
) {
    if (liveMatch) {
        Error(errorType = ErrorType.LIVE_MATCHES, throwable = exception, onRetry = onRetry)
    } else {
        Error(errorType = ErrorType.MATCHES, throwable = exception, onRetry = onRetry)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixtureItems(
    modifier: Modifier = Modifier,
    fixtures: List<ListItem>,
    onFixtureClick: (Fixtures.Response) -> Unit,
    teamId: String? = null,
    onLeagueClick: (League) -> Unit,
    onVideoClick: (String) -> Unit = {},
    fixtureType: FixtureType,
    matchViewModel: MatchViewModel? = null

) {
    val context = LocalContext.current


    var inlineAdUnit by remember { mutableStateOf<com.football.model.AdUnit?>(null) }
    LaunchedEffect(Unit) {
        matchViewModel?.getAdListing()?.collectLatest {
            if (it != null) {
                inlineAdUnit = it
                if (it.adUnit.isNotEmpty() && BannerAdManager.needsPreload(it.adUnit)) {
                    BannerAdManager.preloadAd(context, it.adUnit)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        NativeAdManager.loadAd(context, "ca-app-pub-1480118359142929/6342060374")
    }


    LaunchedEffect(Unit) {
        matchViewModel?.getDetailAdListing()?.collectLatest {
            if (it != null && it.adUnit.isNotEmpty() && BannerAdManager.needsPreload(it.adUnit)) {
                BannerAdManager.preloadAd(context, it.adUnit, collapsible = false)
            }
        }
    }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            NativeAdManager.clear()
        }
    }
    val collapsedLeagueIds = remember(fixtures) {
        val initialCollapsed = fixtures.filterIsInstance<LeagueHeader>().filter { !it.isExpanded }
            .mapNotNull { it.league?.id }
        mutableStateListOf<Int>().apply { addAll(initialCollapsed) }
    }

    val leagueIds = remember(fixtures) {
        fixtures.filterIsInstance<LeagueHeader>().mapNotNull { it.league?.id }
    }
    val areAllCollapsed = remember(collapsedLeagueIds.size, leagueIds) {
        collapsedLeagueIds.containsAll(leagueIds) && leagueIds.isNotEmpty()
    }

    // "By time" flattens the whole grouped-by-league view into one chronological list; the
    // collapse-all/expand-all menu commands are one-shot signals applied to this screen's own
    // per-fixtures-list collapsed state, which is why they're observed here rather than owned
    // by the ViewModel directly.
    val sortByTime =
        matchViewModel?.sortByTime?.collectAsStateWithLifecycle(initialValue = false)?.value
            ?: false
    val expansionCommand =
        matchViewModel?.leagueExpansionCommand?.collectAsStateWithLifecycle(initialValue = null)?.value
    LaunchedEffect(expansionCommand) {
        when (expansionCommand?.type) {
            MatchViewModel.LeagueExpansionCommand.Type.COLLAPSE_ALL -> {
                collapsedLeagueIds.clear()
                collapsedLeagueIds.addAll(leagueIds)
            }

            MatchViewModel.LeagueExpansionCommand.Type.EXPAND_ALL -> collapsedLeagueIds.clear()
            null -> Unit
        }
    }

    val visibleFixtures = remember(fixtures, collapsedLeagueIds.size) {
        val result = mutableListOf<ListItem>()
        var currentLeagueId = -1
        var isCollapsed = false

        fixtures.forEach { item ->
            if (item is LeagueHeader) {
                currentLeagueId = item.league?.id ?: -1
                isCollapsed = collapsedLeagueIds.contains(currentLeagueId)
                result.add(item)
            } else if (item is MatchUiModel) {
                if (!isCollapsed) {
                    result.add(item)
                }
            } else {
                result.add(item)
            }
        }
        result
    }

    Box(modifier = Modifier.fillMaxSize()) {

        if (sortByTime) {
            // Flattened chronological view across all leagues — kickoff time is a
            // parseable ISO-8601 offset datetime, so sorting the raw fixtures (not
            // visibleFixtures, since per-league collapse state has no meaning once
            // leagues aren't grouped) by parsed instant gives a real time-of-day order.
            val timeSorted = remember(fixtures) {
                fixtures.filterIsInstance<MatchUiModel>().sortedBy { match ->
                    runCatching { java.time.OffsetDateTime.parse(match.date).toInstant() }
                        .getOrDefault(java.time.Instant.MAX)
                }
            }
            LazyColumn(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                itemsIndexed(timeSorted, key = { _, item -> "fixture_${item.id}" }) { _, fixture ->
                    F11Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                    ) {
                        MatchItem(
                            fixtureItem = StableMatchUiModel(fixture),
                            onFixtureClick = onFixtureClick,
                            teamId = teamId,
                            fixtureType = fixtureType
                        )
                    }
                }
            }
        } else if (fixtureType == FixtureType.LISTING) {
            val groupedItems = visibleFixtures.fold(mutableListOf<Any>()) { acc, item ->
                if (item is LeagueHeader) {
                    acc.add(item)
                    acc.add(mutableListOf<MatchUiModel>()) // Prepare list for matches
                } else if (item is MatchUiModel) {
                    val last = acc.lastOrNull()
                    if (last is MutableList<*>) {
                        (last as MutableList<MatchUiModel>).add(item)
                    } else {
                        acc.add(item) // Fallback if no header seen
                    }
                } else {
                    acc.add(item)
                }
                acc
            }

            if (groupedItems.isNotEmpty()) {
                LazyColumn(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxSize(),
                    // Clears the FAB/ad-banner/bottom-nav stack so the last rows aren't
                    // left sitting under the FAB once scrolled to the end.
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    itemsIndexed(groupedItems) { index, item ->
                        when (item) {
                            is LeagueHeader -> {
                                // Find the matches associated with this header (next item in list)
                                val nextItem = groupedItems.getOrNull(index + 1)
                                val matches = nextItem as? List<MatchUiModel> ?: emptyList()

                                // We render the Card here containing Header + Matches
                                LeagueCardGroup(
                                    leagueHeader = StableLeagueHeader(item),
                                    matches = matches,
                                    onLeagueClick = onLeagueClick,
                                    onFixtureClick = onFixtureClick,
                                    isExpanded = !collapsedLeagueIds.contains(item.league?.id),
                                    onToggleExpand = {
                                        val id = item.league?.id ?: return@LeagueCardGroup
                                        if (collapsedLeagueIds.contains(id)) {
                                            collapsedLeagueIds.remove(id)
                                        } else {
                                            collapsedLeagueIds.add(id)
                                        }
                                    },
                                    teamId = teamId,
                                    fixtureType = fixtureType
                                )
                            }

                            is List<*> -> {
                                // Skip, already rendered inside LeagueCardGroup
                            }

                            is AdItem -> {
                                if (inlineAdUnit != null) {
                                    FormatAd(adUnit = inlineAdUnit)
                                }
                            }

                            is HideAll -> {
                                HideAll(
                                    modifier = Modifier,
                                    onTap = {
                                        if (areAllCollapsed) {
                                            collapsedLeagueIds.clear()
                                        } else {
                                            collapsedLeagueIds.clear()
                                            collapsedLeagueIds.addAll(leagueIds)
                                        }
                                    },
                                    isHidden = areAllCollapsed,
                                    count = item.count
                                )
                            }
                            // Handle other types if necessary
                        }
                    }
                }
            }
        } else {
            val listState = rememberLazyListState()
            LaunchedEffect(visibleFixtures.size) {
                if (visibleFixtures.isNotEmpty() && fixtureType == FixtureType.LEAGUES) {
                    listState.scrollToItem(visibleFixtures.size - 1)
                }
            }

            // Fallback for non-listing types (maintain old behavior if needed, or unify)
            LazyColumn(
                state = listState,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                itemsIndexed(visibleFixtures, key = { index, item ->
                    when (item) {
                        is MatchUiModel -> "fixture_${item.id}_$index"
                        is LeagueHeader -> "header_${item.league?.id}_$index"
                        is com.football.model.DateHeader -> "date_${item.date}_$index"
                        is AdItem -> "ad_$index"
                        else -> "item_$index"
                    }
                }) { index, fixture ->
                    when (fixture) {
                        is com.football.model.DateHeader -> {
                            Text(
                                text = fixture.date,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                textAlign = TextAlign.Center
                            )
                        }

                        is MatchUiModel -> {
                            F11Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                            ) {
                                MatchItem(
                                    fixtureItem = StableMatchUiModel(fixture),
                                    onFixtureClick = onFixtureClick,
                                    teamId = teamId,
                                    fixtureType = fixtureType
                                )
                            }
                        }

                        is LeagueHeader -> {
                            LeagueCardGroup(
                                leagueHeader = StableLeagueHeader(fixture),
                                matches = emptyList(), // No matches in this view in collapsed/fallback mode or handled differently
                                onLeagueClick = onLeagueClick,
                                onFixtureClick = onFixtureClick,
                                isExpanded = !collapsedLeagueIds.contains(fixture.league?.id),
                                onToggleExpand = {
                                    val id = fixture.league?.id ?: return@LeagueCardGroup
                                    if (collapsedLeagueIds.contains(id)) {
                                        collapsedLeagueIds.remove(id)
                                    } else {
                                        collapsedLeagueIds.add(id)
                                    }
                                },
                                teamId = teamId,
                                fixtureType = fixtureType
                            )
                        }
                        // ... other cases ...
                        is AdItem -> {
                            if (fixture.adType == 1) {
                                AdmobNative(
                                    adUnit = "ca-app-pub-1480118359142929/6342060374",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                )
                            } else if (inlineAdUnit != null) {
                                FormatAd(adUnit = inlineAdUnit)
                            }
                        }

                        is HideAll -> {
                            HideAll(
                                modifier = Modifier,
                                onTap = {
                                    if (areAllCollapsed) {
                                        collapsedLeagueIds.clear()
                                    } else {
                                        collapsedLeagueIds.clear()
                                        collapsedLeagueIds.addAll(leagueIds)
                                    }
                                },
                                isHidden = areAllCollapsed,
                                count = fixture.count
                            )
                        }

                        is Filter -> {
                            //FilterItem()
                        }

                        is SignIn -> {
                            // SignInItem()
                        }
                    }
                }
            }
        }

    }


}

@Preview(name = "Fixture Items (Light Mode)")
@Preview(
    name = "Fixture Items (Dark Mode)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun FixtureItemsPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
            FixtureItems(
                fixtures = mockFixturesList,
                onFixtureClick = {},
                onLeagueClick = {},
                fixtureType = FixtureType.LISTING,
                matchViewModel = null // Using the nullable fix
            )
        }
    }
}

@Preview
@Composable
fun HideAllPreview() {
    HideAll(modifier = Modifier, onTap = {}, isHidden = false, count = 10)
}

/*@OptIn(ExperimentalMaterial3Api::class)
@DevicePreviews
@Composable
fun SignInItem(
    modifier: Modifier = Modifier,
    googleSignInViewModel: GoogleSignInViewModel = hiltViewModel()
) {
    var isBottomSheetVisible by remember { mutableStateOf(false) }
    val uiContext = LocalContext.current
    if (isBottomSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = { isBottomSheetVisible = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row {
                    Text(
                        stringResource(id = R.string.we_can_keep_your_settings_safe),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(0.9f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "",
                        modifier = Modifier
                            .weight(0.1f)
                            .clickable {
                                isBottomSheetVisible = false
                            })
                }
                Spacer(modifier = Modifier.height(45.dp))
                Image(
                    painter = painterResource(id = R.drawable.android_neutral_sq_si),
                    contentDescription = "Google signin",
                    modifier = Modifier.clickable {
                        googleSignInViewModel.signInWithGoogle(
                            context = uiContext,
                            onSuccess = { t, yp ->

                            },
                            onError = {

                            })
                    })

                Spacer(modifier = Modifier.height(15.dp))

            }
        }
    }
    F11Card(
        Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            Icon(imageVector = Icons.Filled.PersonAddAlt1, contentDescription = "Add")
            SmallSpace()
            Text(
                text = stringResource(id = R.string.signin),
                style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                modifier = Modifier.clickable {

                }
            )
            SmallSpace()
            Text(
                text = stringResource(id = R.string.keep_your_info_safe),
                style = TextStyle(fontWeight = FontWeight.Light, fontSize = 14.sp)
            )
            SmallSpace()
            Row(Modifier.align(Alignment.End)) {
                Text(text = stringResource(id = R.string.not_now), modifier = Modifier.clickable {

                })
                Space()
                Text(text = stringResource(id = R.string.signin), modifier = Modifier.clickable {
                    isBottomSheetVisible = true
                })
            }
        }
    }
}*/



@Composable
fun HideAll(modifier: Modifier = Modifier, onTap: () -> Unit, isHidden: Boolean, count: Int) {
    F11Card(
        modifier = modifier
            .wrapContentWidth()

            .padding(10.dp)
            .clickable {
                onTap.invoke()
            }) {

        if (isHidden) {
            Text(
                text = "${stringResource(id = R.string.expand_all)} ($count)",
                modifier = Modifier.padding(5.dp)
            )

        } else {
            Text(text = stringResource(id = R.string.hide_all), modifier = Modifier.padding(5.dp))

        }
    }
}

@Composable
fun LeagueCardGroup(
    modifier: Modifier = Modifier,
    leagueHeader: StableLeagueHeader,
    matches: List<MatchUiModel>,
    onLeagueClick: (League) -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    teamId: String?,
    fixtureType: FixtureType
) {
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column {
            // Header Content
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp, horizontal = 8.dp)
            ) {
                // Navigation Area: Flag and League Name
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { leagueHeader.value.league?.let { onLeagueClick(it) } }
                        .padding(8.dp)
                ) {
                    SmallFlagIcon(
                        url = leagueHeader.value.league?.flag.toStringOrEmpty(),
                        contentDescription = "Flag",
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${leagueHeader.value.league?.country.toStringOrEmpty()} - ${leagueHeader.value.league?.name.toStringOrEmpty()}",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        val round = leagueHeader.value.league?.round.toStringOrEmpty().trim()
                        if (round.isNotBlank()) {
                            Text(
                                text = round,
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Light,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            )
                        }
                    }
                }

                // Toggle Area: Match Count and Arrow
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleExpand() }
                        .padding(8.dp)
                ) {
                    if (!isExpanded) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = leagueHeader.value.matchCount.toString(),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Icon(
                        imageVector = if (isExpanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "Expand",
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            // Matches (only if Expanded)
            if (isExpanded) {
                matches.forEach { fixture ->
                    MatchItem(
                        fixtureItem = StableMatchUiModel(fixture),
                        onFixtureClick = onFixtureClick,
                        teamId = teamId,
                        fixtureType = fixtureType
                    )
                }
            }
        }
    }
}
