package com.football.score.league.detail


import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.football.common.LeagueSeasonItem
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.model.Fixtures
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.score.app.ads.manager.BannerAdManager
import com.football.score.app.ads.ui.FormatAd
import com.football.score.league.detail.tabItem.InjuriesScreen
import com.football.score.league.detail.tabItem.LeagueKnockoutBracketScreen
import com.football.score.league.detail.tabItem.LeagueMatchesScreen
import com.football.score.league.detail.tabItem.LeaguePlayerStatsScreen
import com.football.score.league.detail.tabItem.LeaguePlayersScreen
import com.football.score.league.detail.tabItem.LeagueSeasonsScreen
import com.football.score.league.detail.tabItem.LeagueTableScreen
import com.football.score.league.detail.tabItem.TopAssistsScreen
import com.football.score.league.detail.tabItem.TopRedCardScreen
import com.football.score.league.detail.tabItem.TopScoresScreen
import com.football.score.league.detail.tabItem.TopYellowScreen
import com.football.ui.FavUnFavBtn
import com.football.ui.ItemError
import com.football.ui.getLeagueColor
import designsystem.component.DynamicTabRow
import designsystem.component.FootballTopAppBar
import designsystem.component.ShimmerLoading
import designsystem.component.SmallSpace
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LeagueDetailScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onPlayerClick: (PlayerNav) -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onTeamClick: (TeamNav) -> Unit,
    viewModel: LeagueDetailViewModel = hiltViewModel()
) {
    val teamColor by viewModel.tabColor.collectAsStateWithLifecycle(0xFF4CAF50)

    val isFollowing by viewModel.isLeagueFollowing.collectAsStateWithLifecycle(initialValue = false)
    val leagueItem by viewModel.leagueItem.collectAsStateWithLifecycle(initialValue = null)
    var adUnit by remember { mutableStateOf<com.football.model.AdUnit?>(null) }

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.getDetailAdUnit().collectLatest {
            if (it != null) {
                adUnit = it
                if (it.adUnit.isNotEmpty() && BannerAdManager.needsPreload(it.adUnit)) {
                    BannerAdManager.preloadAd(context, it.adUnit)
                }
            }
        }
    }
    // Fetch league details once when leagueId is set
    LaunchedEffect(viewModel.leagueId) {
        viewModel.leagueId.toIntOrNull()?.let { leagueId ->
            viewModel.getLeagueById(leagueId)
            viewModel.checkTeamFollowing(leagueId.toString())
        }
    }

    val toolbarHeight = 80.dp
    var headerHeight by remember { mutableStateOf(160.dp) }
    val maxScroll = with(LocalDensity.current) { (headerHeight - toolbarHeight).toPx() }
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



    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(nestedScrollConnection)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = toolbarHeight)
                        .then(
                            if (scrollOffset == 0f) {
                                Modifier.wrapContentHeight()
                            } else {
                                Modifier.height(toolbarHeight + (headerHeight - toolbarHeight) * scrollProgress)
                            }
                        )
                        .background(Color(teamColor))
                        .clipToBounds()
                ) {
                    LeagueHeaderContent(
                        viewModel = viewModel,
                        progress = scrollProgress,
                        onHeightMeasured = {
                            headerHeight = it
                        }
                    )

                    val appBarAlpha = (1f - scrollProgress * 2f).coerceIn(0f, 1f)
                    val appBarColor = Color(teamColor).copy(alpha = appBarAlpha)
                    val seasons by viewModel.seasons.collectAsStateWithLifecycle(null)
                    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle(null)

                    FootballTopAppBar(
                        color = appBarColor,
                        title = {
                            // Title is empty because we move the dropdown to navigationIcon for tight alignment
                        },
                        navigationIcon = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 4.dp)
                            ) {
                                onBack?.let { backFunc ->
                                    IconButton(onClick = backFunc) {
                                        Icon(
                                            imageVector = designsystem.icon.NiaIcons.ArrowBack,
                                            contentDescription = "Back",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                LeagueYearDropdown(
                                    selectedYear = selectedYear,
                                    seasons = seasons,
                                    fullSeasons = leagueItem?.seasons,
                                    onYearSelected = { viewModel.updateSelectedYear(it) }
                                )
                            }
                        },
                        actions = {
                            leagueItem?.league?.let { league ->
                                Row {
                                    SmallSpace()
                                    FavUnFavBtn(
                                        onFollowClick = {
                                            if (it) {
                                                viewModel.logFavoriteAction()
                                                viewModel.addLeagueToFollowing(league)
                                            } else {
                                                viewModel.removeLeagueToFollowing(league)
                                            }
                                        }, modifier = Modifier.align(Alignment.CenterVertically),
                                        isFollowing = isFollowing
                                    )
                                    SmallSpace()
                                }
                            }
                        },
                        modifier = Modifier
                            .statusBarsPadding()
                            .testTag("niaTopAppBar"),
                    )
                }

                // League content with tabs
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    LeaguePage(
                        viewModel = viewModel,
                        onFixtureClick = onFixtureClick,
                        onPlayerClick = onPlayerClick,
                        onTeamClick = onTeamClick,
                        dominantColor = teamColor
                    )
                }
            }
        }

        if (adUnit != null) {
            FormatAd(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),

                adUnit = adUnit
            )
        }
    }
}

/**
 * 🔹 Separate Composable for Year Dropdown - shows two-year format e.g. "2024/2025" but passes
 * only the actual API year when selected.
 */
@Composable
fun LeagueYearDropdown(
    selectedYear: Int?,
    seasons: List<Int>?,
    fullSeasons: List<com.football.model.Leagues.Response.Season?>? = null,
    onYearSelected: (Int) -> Unit
) {
    var leagueExpand by remember { mutableStateOf(false) }

    /** Format a single year int into display string e.g. 2024 -> "2024/2025" */
    fun formatYear(year: Int): String {
        val season = fullSeasons?.firstOrNull { it?.year == year }
        val startY = season?.start?.take(4)?.toIntOrNull()
        val endY = season?.end?.take(4)?.toIntOrNull()
        return if (startY != null && endY != null && endY > startY) "$startY/$endY"
        else year.toString()
    }

    selectedYear?.let { year ->
        Box {
            Row(
                modifier = Modifier.clickable { leagueExpand = !leagueExpand },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    formatYear(year),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.size(4.dp))
                Image(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    colorFilter = ColorFilter.tint(Color.White),
                    contentDescription = stringResource(R.string.season),
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }

            DropdownMenu(
                expanded = leagueExpand,
                onDismissRequest = { leagueExpand = false },
                modifier = Modifier.width(130.dp)
            ) {
                seasons?.forEach { y ->
                    DropdownMenuItem(
                        onClick = {
                            leagueExpand = false
                            onYearSelected(y)
                        },
                        text = { Text(text = formatYear(y)) },
                        modifier = Modifier.background(MaterialTheme.colorScheme.onPrimary)
                    )
                }
            }
        }
    }
}


@Composable
fun LeagueHeaderContent(
    viewModel: LeagueDetailViewModel,
    progress: Float,
    onHeightMeasured: ((Dp) -> Unit)? = null
) {
    val leagueItem by viewModel.leagueItem.collectAsStateWithLifecycle(initialValue = null)
    val density = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .onGloballyPositioned { coordinates ->
                if (progress > 0.95f && leagueItem?.league?.id != null) {
                    onHeightMeasured?.invoke(with(density) { coordinates.size.height.toDp() })
                }
            }
            .graphicsLayer { alpha = progress }
            .statusBarsPadding()
            .padding(top = 56.dp)
            .padding(horizontal = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            val context = LocalContext.current
            val painter = rememberAsyncImagePainter(
                model = ImageRequest.Builder(context)
                    .data(viewModel.logo.toStringOrEmpty())
                    .allowHardware(false)
                    .size(coil.size.Size.ORIGINAL)
                    .build()
            )

            // Extract dominant color efficiently
            val bitmap = (painter.state as? AsyncImagePainter.State.Success)
                ?.result
                ?.drawable
                ?.let { it as? BitmapDrawable }
                ?.bitmap

            bitmap?.let {
                getLeagueColor(it) { color ->
                    viewModel.updateTabColor(color)
                }
            }

            Image(
                painter = painter,
                contentDescription = stringResource(R.string.league),
                modifier = Modifier
                    .size(lerp(30.dp, 60.dp, progress))
                    .align(Alignment.CenterVertically)
            )

            Spacer(modifier = Modifier.size(15.dp))

            Column(modifier = Modifier.weight(0.5f)) {
                Text(
                    text = viewModel.name.toStringOrEmpty(),
                    textAlign = TextAlign.Start,
                    fontSize = lerp(16.sp, 18.sp, progress),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                // Country name (e.g. "England", skip "World" for international competitions)
                val country = leagueItem?.country?.name
                if (!country.isNullOrEmpty() && country != "World") {
                    Text(
                        text = country,
                        textAlign = TextAlign.Start,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.75f),
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun LeaguePage(
    viewModel: LeagueDetailViewModel,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onTeamClick: (TeamNav) -> Unit,
    dominantColor: Long
) {
    val tabs = remember { mutableStateListOf<LeagueSeasonItem>() }
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle(null)
    val leagueItem by viewModel.leagueItem.collectAsStateWithLifecycle(null)
    val leagueError by viewModel.leagueError.collectAsStateWithLifecycle(null)

    // Update tabs when the selected year changes
    LaunchedEffect(selectedYear) {
        viewModel.getLeagueTabs()?.let {
            tabs.clear()
            tabs.addAll(it)
        }
    }

    if (tabs.isNotEmpty() && leagueItem != null) {
        leagueItem?.let {
            var tabIndex by remember { mutableIntStateOf(0) }
            val pagerState = rememberPagerState { tabs.size }

            LaunchedEffect(tabIndex) {
                pagerState.animateScrollToPage(tabIndex)
            }
            tabIndex = tabIndex.coerceAtMost(tabs.lastIndex)
            LaunchedEffect(pagerState.currentPage) {
                tabIndex = pagerState.currentPage
            }

            if (tabs.isNotEmpty()) {
                val items = tabs.map { stringResource(it.res) }
                Column(modifier = Modifier.fillMaxWidth()) {
                    DynamicTabRow(
                        containerColor = Color(dominantColor),
                        tabs = items,
                        selectedIndex = tabIndex
                    ) {
                        tabIndex = it
                    }

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { index ->
                        when (tabs[index]) {
                            LeagueSeasonItem.FIXTURES -> LeagueMatchesScreen(onFixtureClick = onFixtureClick)
                            LeagueSeasonItem.TABLE -> LeagueTableScreen(onTeamClick = onTeamClick)
                            LeagueSeasonItem.PLAYERS -> LeaguePlayersScreen(onPlayerClick = onPlayerClick)
                            LeagueSeasonItem.PLAYERS_STATS -> LeaguePlayerStatsScreen(
                                onPlayerClick = onPlayerClick
                            )

                            LeagueSeasonItem.TOP_SCORERS -> TopScoresScreen()
                            LeagueSeasonItem.TOP_ASSISTS -> TopAssistsScreen()
                            LeagueSeasonItem.TOP_YELLOW_CARDS -> TopYellowScreen()
                            LeagueSeasonItem.TOP_RED_CARDS -> TopRedCardScreen()
                            LeagueSeasonItem.INJURIES -> InjuriesScreen(onPlayerClick = onPlayerClick)
                            LeagueSeasonItem.KNOCKOUT -> LeagueKnockoutBracketScreen(onFixtureClick = onFixtureClick)
                            LeagueSeasonItem.SEASONS -> LeagueSeasonsScreen()
                        }
                    }
                }
            }
        }
    } else if (leagueError != null) {
        ItemError(
            type = stringResource(R.string.league),
            throwable = leagueError,
            onRetry = {
                viewModel.leagueId.toIntOrNull()?.let { viewModel.getLeagueById(it) }
            }
        )
    } else {
        ShimmerLoading(
            modifier = Modifier
                .size(Dp.Infinity, 100.dp)
                .padding(5.dp) // Adjust size as needed
        )
    }
}


// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "LeagueDetail Loading (Light)", showBackground = true)
@Preview(
    name = "LeagueDetail Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun LeagueDetailLoadingPreview() {
    FootballTheme {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxSize(),
            color = androidx.compose.material3.MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Simulate league header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .background(androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer)
                )
                // Simulate tab loading
                ShimmerLoading(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .height(44.dp)
                )
            }
        }
    }
}

@Preview(name = "League Year Dropdown", showBackground = true)
@Composable
fun LeagueYearDropdownPreview() {
    FootballTheme {
        androidx.compose.material3.Surface {
            LeagueYearDropdown(
                selectedYear = 2024,
                seasons = listOf(2024, 2023, 2022),
                fullSeasons = null,
                onYearSelected = {}
            )
        }
    }
}
