package com.football.score.matches.ui.list

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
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
import com.football.common.extensions.RedColor
import com.football.common.extensions.liveMatchesShortTags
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
import designsystem.component.ShimmerLoading
import designsystem.component.SmallFlagIcon
import designsystem.icon.NiaIcons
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

    val trackedOnFixtureClick: (Fixtures.Response) -> Unit = remember(onFixtureClick, matchViewModel) {
        { fixture ->
            matchViewModel.logFixtureCardClicked(fixture, "matches_calendar")
            onFixtureClick(fixture)
        }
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
                        onFixtureClick = trackedOnFixtureClick,
                        onLeagueClick = onLeagueClick,
                        onVideoClick = onVideoClick,
                        matchViewModel = matchViewModel,
                        isSelected = isSelected
                    )
                } else {
                    MatchListing(
                        date = tabs[index],
                        onFixtureClick = trackedOnFixtureClick,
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
    val onlyFavorites by matchViewModel.onlyFavorites.collectAsStateWithLifecycle(initialValue = true)
    val favoritesVersion by matchViewModel.favoritesVersion.collectAsStateWithLifecycle(initialValue = 0L)
    val hasCache = remember(date.second, onlyFavorites, favoritesVersion) {
        matchViewModel.hasFetchedBefore(date.second, false, onlyFavorites)
    }
    val shouldLoad = isSelected || hasCache

    // Retain previous success state across onlyFavorites filter toggles so we NEVER
    // reset to Result.Loading() when toggling between Fav and World.
    var fixturesResult by remember(date.second) {
        mutableStateOf<Result<List<ListItem>>>(Result.Loading())
    }

    LaunchedEffect(date.second, shouldLoad, onlyFavorites, favoritesVersion) {
        if (shouldLoad) {
            matchViewModel.getMatches(date.second, false, onlyFavorites).collect { result ->
                // Skip downgrading to Result.Loading() if we already have a successful list on screen
                if (result !is Result.Loading || fixturesResult !is Result.Success) {
                    fixturesResult = result
                }
            }
        }
    }
    val followedTeamIds by matchViewModel.followedTeamIds.collectAsStateWithLifecycle(initialValue = emptySet())

    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchViewModel.getMatchesWithPullToRefresh(date.second, false, onlyFavorites).collectLatest { result ->
                if (result !is Result.Loading) {
                    fixturesResult = result
                    delay(200.milliseconds)
                    isRefreshing = false
                }
            }
        }
    }

    MatchListingContent(
        fixtures = fixturesResult,
        followedTeamIds = followedTeamIds,
        onlyFavorites = onlyFavorites,
        onToggleOnlyFavorites = { matchViewModel.setOnlyFavorites(it) },
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        onFixtureClick = onFixtureClick,
        onLeagueClick = onLeagueClick,
        onVideoClick = onVideoClick,
        matchViewModel = matchViewModel
    )
}

@Composable
private fun MatchListStickyHeaderBar(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            content()
        }
    }
}

@Composable
fun MatchListingContent(
    fixtures: Result<List<ListItem>>,
    followedTeamIds: Set<Int> = emptySet(),
    onlyFavorites: Boolean = true,
    onToggleOnlyFavorites: (Boolean) -> Unit = {},
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    onVideoClick: (String) -> Unit = {},
    matchViewModel: MatchViewModel? = null
) {
    val stickyHeaderContent: @Composable () -> Unit = {
        MatchListStickyHeaderBar {
            designsystem.component.MatchFilterToggle(
                onlyFavorites = onlyFavorites,
                onToggle = onToggleOnlyFavorites
            )
        }
    }

    var lastSuccessFixtures by remember { mutableStateOf<List<ListItem>?>(null) }
    if (fixtures is Result.Success) {
        lastSuccessFixtures = fixtures.data
    }

    val displayResult = when {
        fixtures is Result.Success -> fixtures
        fixtures is Result.Loading && lastSuccessFixtures != null -> Result.Success(lastSuccessFixtures!!)
        else -> fixtures
    }

    CommonPullToRefresh(isRefreshing, onRefresh) {
        when (displayResult) {
            is Result.Error -> MatchError(
                false,
                exception = displayResult.exception,
                onRetry = onRefresh
            )

            is Result.Success -> {
                Box(Modifier.fillMaxSize()) {
                    FixtureItems(
                        fixtures = displayResult.data,
                        onFixtureClick = onFixtureClick,
                        onLeagueClick = onLeagueClick,
                        fixtureType = FixtureType.LISTING,
                        onVideoClick = onVideoClick,
                        matchViewModel = matchViewModel,
                        stickyHeader = stickyHeaderContent,
                        liveMatch = false,
                        onRetry = onRefresh
                    )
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

    val favoritesVersion by matchViewModel.favoritesVersion.collectAsStateWithLifecycle(initialValue = 0L)
    val hasCache =
        remember(date.second, liveMatch, favoritesVersion) { matchViewModel.hasFetchedBefore(date.second, liveMatch) }
    val shouldLoad = isSelected || hasCache

    var fixturesResult by remember(date.second) {
        mutableStateOf<Result<List<ListItem>>>(Result.Loading())
    }

    LaunchedEffect(date.second, liveMatch, shouldLoad, favoritesVersion) {
        if (shouldLoad) {
            matchViewModel.getMatches(date.second, liveMatch).collect { result ->
                if (result !is Result.Loading || fixturesResult !is Result.Success) {
                    fixturesResult = result
                }
            }
        }
    }
    val followedTeamIds by matchViewModel.followedTeamIds.collectAsStateWithLifecycle(initialValue = emptySet())

    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchViewModel.getMatchesWithPullToRefresh(date.second, liveMatch)
                .collectLatest { result ->
                    if (result !is Result.Loading) {
                        fixturesResult = result
                        delay(200.milliseconds)
                        isRefreshing = false
                    }
                }
        }
    }

    TodayMatchListingContent(
        date = date,
        fixtures = fixturesResult,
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

    val isTodayOrOngoing = date.first == stringResource(R.string.today) || date.first == stringResource(R.string.ongoing)
    val stickyHeaderContent: (@Composable () -> Unit)? = if (isTodayOrOngoing) {
        {
            MatchListStickyHeaderBar {
                LiveChip(
                    modifier = Modifier.wrapContentWidth(),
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
    } else null

    var lastSuccessFixtures by remember { mutableStateOf<List<ListItem>?>(null) }
    if (fixtures is Result.Success) {
        lastSuccessFixtures = fixtures.data
    }

    val displayResult = when {
        fixtures is Result.Success -> fixtures
        fixtures is Result.Loading && lastSuccessFixtures != null -> Result.Success(lastSuccessFixtures!!)
        else -> fixtures
    }

    CommonPullToRefresh(isRefreshing, onRefresh) {
        when (displayResult) {
            is Result.Error -> MatchError(
                liveMatch,
                exception = displayResult.exception,
                onRetry = onRefresh
            )

            is Result.Success -> {
                Box(Modifier.fillMaxSize()) {
                    FixtureItems(
                        fixtures = displayResult.data,
                        onFixtureClick = onFixtureClick,
                        onLeagueClick = onLeagueClick,
                        fixtureType = FixtureType.LISTING,
                        onVideoClick = onVideoClick,
                        matchViewModel = matchViewModel,
                        stickyHeader = stickyHeaderContent,
                        liveMatch = liveMatch,
                        onRetry = onRefresh
                    )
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

private sealed interface ListingUiItem {
    val key: String

    data class League(
        val header: LeagueHeader,
        val matches: List<MatchUiModel>
    ) : ListingUiItem {
        override val key: String
            get() = header.league?.id?.let { "league_$it" } ?: "league_hash_${header.hashCode()}"
    }

    data class TimeGroup(
        val timeKey: String,
        val displayTime: String,
        val earliestTimestamp: Long,
        val isLive: Boolean,
        val matches: List<MatchUiModel>
    ) : ListingUiItem {
        override val key: String
            get() = "time_$timeKey"
    }

    data class Ad(
        val adItem: AdItem,
        val adIndex: Int
    ) : ListingUiItem {
        override val key: String
            get() = "ad_$adIndex"
    }

    data class Hide(
        val hideAll: HideAll
    ) : ListingUiItem {
        override val key: String
            get() = "hide_all"
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FixtureItems(
    modifier: Modifier = Modifier,
    fixtures: List<ListItem>,
    onFixtureClick: (Fixtures.Response) -> Unit,
    teamId: String? = null,
    onLeagueClick: (League) -> Unit,
    onVideoClick: (String) -> Unit = {},
    fixtureType: FixtureType,
    matchViewModel: MatchViewModel? = null,
    stickyHeader: (@Composable () -> Unit)? = null,
    liveMatch: Boolean = false,
    onRetry: (() -> Unit)? = null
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

    val allTimeKeys = remember(fixtures) {
        fixtures.filterIsInstance<MatchUiModel>()
            .map { if (it.time.isNotBlank()) it.time else "TBD" }
            .distinct()
    }
    val collapsedTimeKeys = remember(fixtures) {
        mutableStateListOf<String>()
    }

    val sortByTime =
        matchViewModel?.sortByTime?.collectAsStateWithLifecycle(initialValue = false)?.value
            ?: false

    val areAllCollapsed = remember(sortByTime, collapsedLeagueIds.size, leagueIds, collapsedTimeKeys.size, allTimeKeys) {
        if (sortByTime) {
            collapsedTimeKeys.containsAll(allTimeKeys) && allTimeKeys.isNotEmpty()
        } else {
            collapsedLeagueIds.containsAll(leagueIds) && leagueIds.isNotEmpty()
        }
    }

    val expansionCommand =
        matchViewModel?.leagueExpansionCommand?.collectAsStateWithLifecycle(initialValue = null)?.value
    LaunchedEffect(expansionCommand) {
        when (expansionCommand?.type) {
            MatchViewModel.LeagueExpansionCommand.Type.COLLAPSE_ALL -> {
                if (sortByTime) {
                    collapsedTimeKeys.clear()
                    collapsedTimeKeys.addAll(allTimeKeys)
                } else {
                    collapsedLeagueIds.clear()
                    collapsedLeagueIds.addAll(leagueIds)
                }
            }

            MatchViewModel.LeagueExpansionCommand.Type.EXPAND_ALL -> {
                if (sortByTime) {
                    collapsedTimeKeys.clear()
                } else {
                    collapsedLeagueIds.clear()
                }
            }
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

        if (fixtureType == FixtureType.LISTING) {
            val groupedItems = remember(fixtures, sortByTime) {
                val liveTags = liveMatchesShortTags()
                var adCounter = 0

                if (sortByTime) {
                    val matches = fixtures.filterIsInstance<MatchUiModel>()
                    val adItems = fixtures.filterIsInstance<AdItem>()
                    val hideAllItem = fixtures.filterIsInstance<HideAll>().firstOrNull()

                    val timeGroups = matches.groupBy { match ->
                        if (match.time.isNotBlank()) match.time else "TBD"
                    }

                    val sortedTimeGroups = timeGroups.map { (timeKey, groupMatches) ->
                        val hasLive = groupMatches.any { it.statusShort.uppercase() in liveTags }
                        val earliestTimestamp = groupMatches.minOfOrNull {
                            it.originalData.fixture?.timestamp ?: Long.MAX_VALUE
                        } ?: Long.MAX_VALUE
                        val sortedMatches = groupMatches.sortedWith(
                            compareByDescending<MatchUiModel> { it.statusShort.uppercase() in liveTags }
                                .thenBy { it.leagueName }
                                .thenBy { it.originalData.fixture?.timestamp ?: 0L }
                        )
                        ListingUiItem.TimeGroup(
                            timeKey = timeKey,
                            displayTime = timeKey,
                            earliestTimestamp = earliestTimestamp,
                            isLive = hasLive,
                            matches = sortedMatches
                        )
                    }.sortedWith(
                        compareByDescending<ListingUiItem.TimeGroup> { if (it.isLive) 1 else 0 }
                            .thenBy { it.earliestTimestamp }
                    )

                    val resultItems = mutableListOf<ListingUiItem>()
                    sortedTimeGroups.forEachIndexed { index, group ->
                        resultItems.add(group)
                        if (index == 2 && hideAllItem != null) {
                            resultItems.add(ListingUiItem.Hide(hideAllItem))
                        }
                        if ((index + 1) % 4 == 0 && adCounter < adItems.size) {
                            resultItems.add(ListingUiItem.Ad(adItems[adCounter], adCounter))
                            adCounter++
                        }
                    }
                    if (hideAllItem != null && resultItems.none { it is ListingUiItem.Hide }) {
                        resultItems.add(ListingUiItem.Hide(hideAllItem))
                    }
                    resultItems
                } else {
                    val items = mutableListOf<ListingUiItem>()
                    var currentHeader: LeagueHeader? = null
                    val currentMatches = mutableListOf<MatchUiModel>()

                    fun flush() {
                        currentHeader?.let { h ->
                            val sortedMatches = currentMatches.sortedWith(
                                compareByDescending<MatchUiModel> { it.statusShort.uppercase() in liveTags }
                                    .thenBy { it.originalData.fixture?.timestamp ?: 0L }
                            )
                            items.add(ListingUiItem.League(h, sortedMatches))
                            currentHeader = null
                            currentMatches.clear()
                        }
                    }

                    for (item in fixtures) {
                        when (item) {
                            is LeagueHeader -> {
                                flush()
                                currentHeader = item
                            }
                            is MatchUiModel -> {
                                currentMatches.add(item)
                            }
                            is AdItem -> {
                                flush()
                                items.add(ListingUiItem.Ad(item, adCounter++))
                            }
                            is HideAll -> {
                                flush()
                                items.add(ListingUiItem.Hide(item))
                            }
                        }
                    }
                    flush()
                    items
                }
            }

            // A league can show up twice (split by an ad / "hide all" row, or repeated in the
            // feed), which gave two items the same "league_<id>" key and crashed LazyColumn.
            // Repeats get a numbered suffix so every key stays unique and stable.
            val itemKeys = remember(groupedItems) {
                val seen = HashMap<String, Int>()
                groupedItems.map { item ->
                    val count = seen.getOrDefault(item.key, 0)
                    seen[item.key] = count + 1
                    if (count == 0) item.key else "${item.key}_$count"
                }
            }

            LazyColumn(
                horizontalAlignment = Alignment.CenterHorizontally,
                // Scrolled by the baseline profile generator (:benchmark)
                modifier = Modifier.fillMaxSize().testTag("match_list"),
                // Clears the FAB/ad-banner/bottom-nav stack so the last rows aren't
                // left sitting under the FAB once scrolled to the end.
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                if (stickyHeader != null) {
                    stickyHeader(key = "fixture_sticky_header") {
                        stickyHeader()
                    }
                }
                if (groupedItems.isEmpty()) {
                    item(key = "empty_matches_state") {
                        Box(
                            modifier = Modifier
                                .fillParentMaxSize()
                                .animateItem(
                                    fadeInSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing),
                                    fadeOutSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            MatchError(liveMatch = liveMatch, onRetry = onRetry ?: {})
                        }
                    }
                } else {
                    itemsIndexed(
                        items = groupedItems,
                        key = { index, _ -> itemKeys[index] }
                    ) { _, item ->
                        Box(
                            modifier = Modifier.animateItem(
                                fadeInSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing),
                                fadeOutSpec = tween(durationMillis = 200, easing = FastOutLinearInEasing),
                                placementSpec = spring(
                                    stiffness = Spring.StiffnessMediumLow,
                                    dampingRatio = Spring.DampingRatioNoBouncy
                                )
                            )
                        ) {
                            when (item) {
                                is ListingUiItem.League -> {
                                    LeagueCardGroup(
                                        leagueHeader = StableLeagueHeader(item.header),
                                        matches = item.matches,
                                        onLeagueClick = onLeagueClick,
                                        onFixtureClick = onFixtureClick,
                                        isExpanded = !collapsedLeagueIds.contains(item.header.league?.id),
                                        onToggleExpand = {
                                            val id = item.header.league?.id ?: return@LeagueCardGroup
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

                                is ListingUiItem.TimeGroup -> {
                                    TimeCardGroup(
                                        displayTime = item.displayTime,
                                        matches = item.matches,
                                        isLive = item.isLive,
                                        onFixtureClick = onFixtureClick,
                                        onLeagueClick = onLeagueClick,
                                        isExpanded = !collapsedTimeKeys.contains(item.timeKey),
                                        onToggleExpand = {
                                            if (collapsedTimeKeys.contains(item.timeKey)) {
                                                collapsedTimeKeys.remove(item.timeKey)
                                            } else {
                                                collapsedTimeKeys.add(item.timeKey)
                                            }
                                        },
                                        teamId = teamId,
                                        fixtureType = fixtureType
                                    )
                                }

                                is ListingUiItem.Ad -> {
                                    if (inlineAdUnit != null) {
                                        FormatAd(adUnit = inlineAdUnit)
                                    }
                                }

                                is ListingUiItem.Hide -> {
                                    HideAll(
                                        modifier = Modifier,
                                        onTap = {
                                            if (areAllCollapsed) {
                                                if (sortByTime) {
                                                    collapsedTimeKeys.clear()
                                                } else {
                                                    collapsedLeagueIds.clear()
                                                }
                                            } else {
                                                if (sortByTime) {
                                                    collapsedTimeKeys.clear()
                                                    collapsedTimeKeys.addAll(allTimeKeys)
                                                } else {
                                                    collapsedLeagueIds.clear()
                                                    collapsedLeagueIds.addAll(leagueIds)
                                                }
                                            }
                                        },
                                        isHidden = areAllCollapsed,
                                        count = if (sortByTime) allTimeKeys.size else item.hideAll.count
                                    )
                                }
                            }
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
                modifier = Modifier.fillMaxSize().testTag("match_list"),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                if (stickyHeader != null) {
                    stickyHeader(key = "fixture_sticky_header") {
                        stickyHeader()
                    }
                }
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
        modifier = modifier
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

@Composable
fun TimeCardGroup(
    modifier: Modifier = Modifier,
    displayTime: String,
    matches: List<MatchUiModel>,
    isLive: Boolean,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    teamId: String?,
    fixtureType: FixtureType
) {
    F11Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column {
            // Header Content
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onToggleExpand() }
                    .padding(vertical = 4.dp, horizontal = 8.dp)
            ) {
                // Left Area: Clock Icon / Live indicator and Time Text
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    if (isLive) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    color = RedColor.copy(alpha = 0.15f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(RedColor, CircleShape)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = NiaIcons.Time,
                                contentDescription = "Time",
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = displayTime,
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            if (isLive) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.live),
                                    style = TextStyle(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RedColor
                                    ),
                                    modifier = Modifier
                                        .background(RedColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        val liveCount = matches.count { it.statusShort.uppercase() in liveMatchesShortTags() }
                        val finishedCount = matches.count { it.statusShort.uppercase() in listOf("FT", "AET", "PEN") }
                        val subtitleText = when {
                            isLive && liveCount > 0 -> "$liveCount live • ${matches.size} matches"
                            finishedCount == matches.size -> "Finished • ${matches.size} matches"
                            else -> "${matches.size} matches"
                        }
                        Text(
                            text = subtitleText,
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Light,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        )
                    }
                }

                // Toggle Area: Match Count Pill and Arrow
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(8.dp)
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
                                text = matches.size.toString(),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Icon(
                        imageVector = if (isExpanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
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
                        fixtureType = fixtureType,
                        showLeagueHeader = true,
                        onLeagueClick = onLeagueClick
                    )
                }
            }
        }
    }
}

