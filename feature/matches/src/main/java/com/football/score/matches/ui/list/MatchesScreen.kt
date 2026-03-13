package com.football.score.matches.ui.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.FixtureType
import com.football.common.R
import com.football.common.Utils
import com.football.common.extensions.DrawColor
import com.football.common.extensions.GreenColor
import com.football.common.extensions.RedColor
import com.football.common.extensions.toDayDateFormatYear
import com.football.common.extensions.toIntOrDefault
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
import com.football.network.BuildConfig
import com.football.score.app.ads.manager.BannerAdManager
import com.football.score.app.ads.manager.NativeAdManager
import com.football.score.app.ads.ui.AdmobAdaptiveInline
import com.football.score.app.ads.ui.AdmobNative
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.DynamicTabRow
import designsystem.component.LiveChip
import designsystem.component.NotificationPermissionRequest
import designsystem.component.ShimmerLoading
import designsystem.component.SmallFlagIcon
import designsystem.component.SmallTeamIcon
import designsystem.component.debounceClick
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import com.football.score.video.ui.TrendingCarousel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
    modifier: Modifier = Modifier,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    matchDate: String? = null,
    currentMatchDate: (String) -> Unit,
    onVideoClick: (String) -> Unit = {},
    matchViewModel: MatchViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var tabs by remember { mutableStateOf(Utils.generateDateSequenceAsLong(context)) }
    var tabIndex by remember { mutableIntStateOf(tabs.size / 2) }

    // ✅ Correct PagerState setup
    val pagerState = rememberPagerState(
        initialPage = tabIndex,
        pageCount = { tabs.size }
    )
    var adUnitId by remember { mutableStateOf("") }

    // Prefetch listing ad for maximum performance
    LaunchedEffect(Unit) {
        matchViewModel.getAdListing().collectLatest {
            if (it != null && it.adUnit.isNotEmpty()) {
                adUnitId = it.adUnit
                BannerAdManager.preloadAd(context, it.adUnit)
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
            matchViewModel.logScreenEvent(tabs[page].second)
            currentMatchDate.invoke(tabs[page].second)
        }
    }
    LaunchedEffect(matchDate) {
        if (matchDate?.isNotEmpty() == true) {
            tabs = Utils.generateDateSequenceAsLong(context, matchDate)
            tabIndex = tabs.size / 2
        }
    }

    // ✅ Sync `pagerState` with `tabIndex`
    LaunchedEffect(tabIndex) {
        pagerState.scrollToPage(tabIndex)
    }

    val toolbarHeight = 0.dp // No toolbar, just tabs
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

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (adUnitId.isNotEmpty()) {
                com.football.score.app.ads.ui.AdmobBanner(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    isDebug = BuildConfig.DEBUG,
                    adUnitId = adUnitId,
                    adaptive = true
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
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
                    if (isToday) {
                        TodayMatchListing(
                            date = tabs[index],
                            onFixtureClick = onFixtureClick,
                            onLeagueClick = onLeagueClick,
                            onVideoClick = onVideoClick,
                            matchViewModel = matchViewModel
                        )
                    } else {
                        MatchListing(
                            date = tabs[index],
                            onFixtureClick = onFixtureClick,
                            onLeagueClick = onLeagueClick,
                            onVideoClick = onVideoClick,
                            matchViewModel = matchViewModel
                        )
                    }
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
    onVideoClick: (String) -> Unit = {}
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var fixtures by remember { mutableStateOf<Result<List<ListItem>>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()

    // ✅ Trigger recomposition when `date.second` changes
    LaunchedEffect(date.second) {
        matchViewModel.getMatches(date.second, false).collectLatest { result ->
            fixtures = result
        }
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchViewModel.getMatchesWithPullToRefresh(date.second, false).collectLatest { result ->
                fixtures = result
                delay(200)
                isRefreshing = false
            }
        }
    }

    MatchListingContent(
        fixtures = fixtures,
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        onFixtureClick = onFixtureClick,
        onLeagueClick = onLeagueClick,
        onVideoClick = onVideoClick
    )
}

@Composable
fun MatchListingContent(
    fixtures: Result<List<ListItem>>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    onVideoClick: (String) -> Unit = {}
) {
    CommonPullToRefresh(isRefreshing, onRefresh) {
        when (fixtures) {
            is Result.Error -> MatchError(
                false,
                exception = (fixtures as Result.Error).exception,
                onRetry = onRefresh
            )

            is Result.Success -> {
                val schedule = (fixtures as Result.Success).data
                if (schedule.isNotEmpty()) {
                    FixtureItems(
                        fixtures = schedule,
                        onFixtureClick = onFixtureClick,
                        onLeagueClick = onLeagueClick,
                        fixtureType = FixtureType.LISTING,
                        onVideoClick = onVideoClick,
                        matchViewModel = null
                    )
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
@Preview(name = "Dark Mode", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun MatchListingPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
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
        androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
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
        androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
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
    onVideoClick: (String) -> Unit = {}
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var fixtures by remember { mutableStateOf<Result<List<ListItem>>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val liveMatch by matchViewModel.live.collectAsStateWithLifecycle(false)

    // ✅ Trigger recomposition when `date.second` changes
    LaunchedEffect(date.second, liveMatch) {
        matchViewModel.getMatches(date.second, liveMatch).collectLatest { result ->
            fixtures = result
        }
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchViewModel.getMatchesWithPullToRefresh(date.second, liveMatch)
                .collectLatest { result ->
                    fixtures = result
                    delay(200)
                    isRefreshing = false
                }
        }
    }

    TodayMatchListingContent(
        date = date,
        fixtures = fixtures,
        liveMatch = liveMatch,
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        onFixtureClick = onFixtureClick,
        onLeagueClick = onLeagueClick,
        onVideoClick = onVideoClick,
        onToggleLive = { matchViewModel.toggleLive() }
    )
}

@Composable
fun TodayMatchListingContent(
    date: Pair<String, String>,
    fixtures: Result<List<ListItem>>,
    liveMatch: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onLeagueClick: (League) -> Unit,
    onVideoClick: (String) -> Unit = {},
    onToggleLive: () -> Unit
) {
    CommonPullToRefresh(isRefreshing, onRefresh) {
        when (fixtures) {
            is Result.Error -> MatchError(
                liveMatch,
                exception = (fixtures as Result.Error).exception,
                onRetry = onRefresh
            )

            is Result.Success -> {
                val schedule = (fixtures as Result.Success).data
                if (schedule.isNotEmpty()) {
                    FixtureItems(
                        fixtures = schedule,
                        onFixtureClick = onFixtureClick,
                        onLeagueClick = onLeagueClick,
                        fixtureType = FixtureType.LISTING,
                        onVideoClick = onVideoClick,
                        matchViewModel = null
                    )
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
                    modifier = Modifier
                        .wrapContentWidth()
                        .heightIn(min = 40.dp)
                        .align(Alignment.BottomEnd)
                        .offset(y = (-20).dp, x = (-30).dp),
                    selected = liveMatch,
                    onSelectedChange = { onToggleLive() },
                    leadingIcon = {
                        Image(
                            painter = painterResource(R.drawable.ic_live_ball),
                            contentDescription = "Live",
                            modifier = Modifier.size(15.dp)
                        )
                    }, label = {
                        Text(
                            stringResource(R.string.live).uppercase(),
                            style = TextStyle(
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (liveMatch) Color.White else Color.Black,

                            )
                    })
            }
        }
    }
}

@Preview(name = "Today Match Listing (Light Mode)")
@Preview(name = "Today Match Listing (Dark Mode)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun TodayMatchListingPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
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
    val isClickable = remember { mutableStateOf(true) } // Shared state for all items
    val context = LocalContext.current


    var adUnit by remember { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        matchViewModel?.getAdListing()?.collectLatest {
            if (it != null && it.adUnit.isNotEmpty()) {
                adUnit = it.adUnit
                BannerAdManager.preloadAd(context, it.adUnit)
            }
        }
    }
    
    LaunchedEffect(Unit) {
        NativeAdManager.loadAd(context, "ca-app-pub-1480118359142929/6342060374")
    }
    

    LaunchedEffect(Unit) {
        matchViewModel?.getDetailAdListing()?.collectLatest {
            if (it != null && it.adUnit.isNotEmpty()) {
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
        val initialCollapsed = fixtures.filterIsInstance<LeagueHeader>().filter { !it.isExpanded }.mapNotNull { it.league?.id }
        mutableStateListOf<Int>().apply { addAll(initialCollapsed) }
    }
    
    val leagueIds = remember(fixtures) { 
        fixtures.filterIsInstance<LeagueHeader>().mapNotNull { it.league?.id } 
    }
    val areAllCollapsed = remember(collapsedLeagueIds.size, leagueIds) {
        collapsedLeagueIds.containsAll(leagueIds) && leagueIds.isNotEmpty()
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

                // Group items by league for "listing" type to show inside a single card
                if (fixtureType == FixtureType.LISTING) {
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
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(groupedItems) { index, item ->
                                when (item) {
                                    is LeagueHeader -> {
                                        // Find the matches associated with this header (next item in list)
                                        val nextItem = groupedItems.getOrNull(index + 1)
                                        val matches = nextItem as? List<MatchUiModel> ?: emptyList()
                                        
                                        // We render the Card here containing Header + Matches
                                        LeagueCardGroup(
                                            leagueHeader = item,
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
                                            fixtureType = fixtureType,
                                            isClickable = isClickable
                                        )
                                    }
                                    is List<*> -> {
                                        // Skip, already rendered inside LeagueCardGroup
                                    }
                                    is AdItem -> {
                                         if (adUnit.isNotEmpty()) {
                                            AdmobAdaptiveInline(isDebug = BuildConfig.DEBUG, adUnit = adUnit)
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
                        horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(visibleFixtures, key = { index, item ->
                             when (item) {
                                is MatchUiModel -> "fixture_${item.id}"
                                is LeagueHeader -> "header_${item.league?.id}"
                                is com.football.model.DateHeader -> "date_${item.date}"
                                is AdItem -> "ad_$index"
                                else -> index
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
                                            fixtureItem = fixture,
                                            onFixtureClick = onFixtureClick,
                                            teamId = teamId,
                                            fixtureType,
                                            isClickable
                                        )
                                    }
                                }
                                is LeagueHeader -> {
                                     LeagueCardGroup(
                                            leagueHeader = fixture,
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
                                            fixtureType = fixtureType,
                                            isClickable = isClickable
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
                                    } else if (adUnit.isNotEmpty()) {
                                        AdmobAdaptiveInline(isDebug = BuildConfig.DEBUG, adUnit = adUnit)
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
@Preview(name = "Fixture Items (Dark Mode)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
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
            Text(text = "${stringResource(id = R.string.expand_all)} ($count)", modifier = Modifier.padding(5.dp))

        } else {
            Text(text = stringResource(id = R.string.hide_all), modifier = Modifier.padding(5.dp))

        }
    }
}

@Composable
fun LeagueCardGroup(
    modifier: Modifier = Modifier,
    leagueHeader: LeagueHeader,
    matches: List<MatchUiModel>,
    onLeagueClick: (League) -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    teamId: String?,
    fixtureType: FixtureType,
    isClickable: MutableState<Boolean>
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
                        .clickable { leagueHeader.league?.let { onLeagueClick(it) } }
                        .padding(8.dp)
                ) {
                    SmallFlagIcon(
                        url = leagueHeader.league?.flag.toStringOrEmpty(),
                        contentDescription = "Flag",
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${leagueHeader.league?.country.toStringOrEmpty()} - ${leagueHeader.league?.name.toStringOrEmpty()}",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        val round = leagueHeader.league?.round.toStringOrEmpty().trim()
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
                                text = leagueHeader.matchCount.toString(),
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
                matches.forEachIndexed { index, fixture ->
                    if (index == 0) {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = Color.Gray.copy(alpha = 0.2f),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                    MatchItem(
                        fixtureItem = fixture,
                        onFixtureClick = onFixtureClick,
                        teamId = teamId,
                        fixtureType = fixtureType,
                        isClickable = isClickable
                    )
                    if (index < matches.size - 1) {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = Color.Gray.copy(alpha = 0.1f),
                            modifier = Modifier.padding(horizontal = 40.dp) // Indented divider
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun MatchItem(
    fixtureItem: MatchUiModel,
    onFixtureClick: (Fixtures.Response) -> Unit,
    teamId: String? = null,
    fixtureType: FixtureType = FixtureType.LISTING,
    isClickable: MutableState<Boolean>
) {
    fixtureItem.apply {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .debounceClick(isClickable = isClickable) {
                    onFixtureClick.invoke(fixtureItem.originalData)
                }
        ) {
            if (fixtureType != FixtureType.LISTING) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = date.toDayDateFormatYear().toStringOrEmpty(),
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Light, color = Color.Gray)
                    )

                    if (fixtureType != FixtureType.H2H) {
                        Text(
                            text = leagueName,
                            modifier = Modifier.align(Alignment.CenterEnd),
                            style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Light, color = Color.Gray)
                        )
                    } else {
                         Row(
                            Modifier.align(Alignment.CenterEnd),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmallTeamIcon(
                                url = leagueLogo,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = leagueName,
                                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Light, color = Color.Gray)
                            )
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp), thickness = 0.5.dp, color = Color.DarkGray.copy(alpha = 0.2f))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                // Status Badge (Fixed Width)
                Box(
                    modifier = Modifier.width(40.dp), // Slightly wider to ensure alignment
                    contentAlignment = Alignment.CenterStart
                ) {
                    val displayStatus = when (statusShort.uppercase()) {
                        "PST" -> "PP"
                        "CANC" -> "CAN"
                        "NS", "TBD" -> ""
                        else -> statusShort.uppercase()
                    }

                    if (displayStatus.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFF333333), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayStatus,
                                color = Color.LightGray,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Teams and Score/Time Content
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Home Team Name
                    Text(
                        text = homeTeamName,
                        modifier = Modifier.weight(1f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        lineHeight = 16.sp,
                        style = TextStyle(
                            fontWeight = if (homeWinner) FontWeight.Bold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    // Home Team Logo & Red Card
                    Box(contentAlignment = Alignment.TopEnd) {
                        SmallTeamIcon(
                            url = homeTeamLogo,
                            modifier = Modifier.size(24.dp)
                        )
                        if (homeRedCards > 0) {
                            Box(
                                modifier = Modifier
                                    .size(width = 6.dp, height = 8.dp)
                                    .offset(x = 4.dp, y = (-4).dp)
                                    .background(Color.Red, RoundedCornerShape(1.dp))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Score or Time
                    Box(
                        modifier = Modifier.width(62.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val isPostponedOrCancelled = statusShort.uppercase() in listOf("PST", "CANC", "ABD")
                        val isNotStarted = statusShort.uppercase() in listOf("NS", "TBD")
                        val shouldShowScore = homeTeamScore.isNotEmpty() && awayTeamScore.isNotEmpty() && !isPostponedOrCancelled && !isNotStarted

                        if (shouldShowScore) {
                            val backgroundColor = if (teamId != null) {
                                if (awayTeamScore == homeTeamScore) DrawColor
                                else if ((teamId.toIntOrDefault() == awayTeamId && awayWinner) || (teamId.toIntOrDefault() == homeTeamId && homeWinner)) GreenColor
                                else RedColor
                            } else Color.Transparent

                            Text(
                                text = "${homeTeamScore} - ${awayTeamScore}",
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (teamId != null) Color.White else MaterialTheme.colorScheme.primary,
                                modifier = if (teamId != null) Modifier
                                    .background(backgroundColor, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp) else Modifier
                            )
                        } else {
                            Text(
                                text = if (time.isNotEmpty()) time else statusShort,
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                style = TextStyle(
                                    textDecoration = if (isPostponedOrCancelled) TextDecoration.LineThrough else TextDecoration.None
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Away Team Logo & Red Card
                    Box(contentAlignment = Alignment.TopStart) {
                        SmallTeamIcon(
                            url = awayTeamLogo,
                            modifier = Modifier.size(24.dp)
                        )
                        if (awayRedCards > 0) {
                            Box(
                                modifier = Modifier
                                    .size(width = 6.dp, height = 8.dp)
                                    .offset(x = (-4).dp, y = (-4).dp)
                                    .background(Color.Red, RoundedCornerShape(1.dp))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Away Team Name
                    Text(
                        text = awayTeamName,
                        modifier = Modifier.weight(1f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Start,
                        maxLines = 2,
                        lineHeight = 16.sp,
                        style = TextStyle(
                            fontWeight = if (awayWinner) FontWeight.Bold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        }
    }
}



@Preview
@Composable
fun MatchItemPreview() {
    MatchItem(
        fixtureItem = MatchUiModel(
            id = 1,
            date = "2023-10-21T15:00:00+00:00",
            status = "Match Finished",
            statusShort = "FT",
            time = "2023-10-21T15:00:00+00:00",
            homeTeamName = "Home Team",
            homeTeamLogo = "",
            homeTeamScore = "2",
            homeTeamId = 10,
            homeWinner = true,
            awayTeamName = "Away Team",
            awayTeamLogo = "",
            awayTeamScore = "1",
            awayTeamId = 11,
            awayWinner = false,
            homeRedCards = 0,
            awayRedCards = 0,
            leagueName = "Premier League",
            leagueLogo = "",
            originalData = Fixtures.Response(
                fixture = Fixtures.Response.Fixture(
                    date = "2023-10-21T15:00:00+00:00",
                    id = 1,
                    periods = null,
                    status = null,
                    timestamp = 1666364400,
                    timezone = "UTC",
                    venue = null
                ),
                goals = Fixtures.Response.Goals(home = 2, away = 1),
                league = League(name = "Premier League"),
                score = null,
                teams = Fixtures.Response.Teams()
            )
        ),
        onFixtureClick = {},
        isClickable = remember { mutableStateOf(true) }
    )
}
