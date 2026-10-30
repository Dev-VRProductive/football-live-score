package com.football.score.player.ui.detail

import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.defaultColor
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.League
import com.football.model.PlayerStatistics
import com.football.model.navigation.PlayerNav
import com.football.score.app.ads.manager.BannerAdManager
import com.football.score.app.ads.ui.FormatAd
import com.football.score.player.ui.detail.tabItem.PlayerProfileScreen
import com.football.score.player.ui.detail.tabItem.PlayerStatsScreen
import com.football.score.player.ui.detail.tabItem.PlayerTransferScreen
import com.football.score.player.ui.detail.tabItem.PlayerTrophiesScreen
import com.football.ui.HeaderFavUnFavBtn
import designsystem.component.DynamicTabRow
import designsystem.component.FootballTopAppBar
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerDetailScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onPlayerClick: ((PlayerNav) -> Unit),
    onLeagueClick: (League) -> Unit,
    viewModel: PlayerDetailViewModel = hiltViewModel()
) {

    val profileState =
        viewModel.profileState.collectAsStateWithLifecycle(initialValue = Result.Loading())
    val selectedSeason = viewModel.selectedYear.collectAsStateWithLifecycle(initialValue = null)
    // Once per player: in the composition body this started a new collector on every recomposition
    LaunchedEffect(viewModel.playerId) { viewModel.checkPlayerFollowing(viewModel.playerId) }
    val isFollowing by viewModel.isPlayerFollowing.collectAsStateWithLifecycle(initialValue = false)
    val selectedYear = viewModel.selectedYear.collectAsStateWithLifecycle(null)
    val items = viewModel.seasons.collectAsStateWithLifecycle(arrayListOf())
    var leagueExpand by remember { mutableStateOf(false) }
    var profileInfo by remember { mutableStateOf<PlayerStatistics.Response?>(null) }
    var adUnit by remember { mutableStateOf<com.football.model.AdUnit?>(null) }

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.getAdListing().collectLatest {
            if (it != null) {
                adUnit = it
                if (it.adUnit.isNotEmpty() && BannerAdManager.needsPreload(it.adUnit)) {
                    BannerAdManager.preloadAd(context, it.adUnit.toStringOrEmpty())
                }
            }
        }
    }
    when (profileState.value) {
        is Result.Error -> {

        }

        is Result.Loading -> {

        }

        is Result.Success -> {
            profileInfo = (profileState.value as Result.Success<PlayerStatistics.Response?>).data
        }
    }
    LaunchedEffect(viewModel.playerId) {
        viewModel.loadPlayerSeasons(viewModel.playerId)
    }
    LaunchedEffect(selectedSeason.value) {
        if (selectedSeason.value != null) {
            viewModel.loadProfileStats(
                viewModel.playerId,
                selectedSeason.value.toIntOrDefault()
            )
        }
    }


    // The bar below the status bar keeps a full 56dp, so its round buttons stay round
    val toolbarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 56.dp
    var headerHeight by remember { mutableStateOf(200.dp) }
    val maxScroll = with(LocalDensity.current) { (headerHeight - toolbarHeight).toPx() }
    var scrollOffset by remember { mutableFloatStateOf(0f) }

    // The header is measured after the first frame, so each scroll reads the latest limit
    val currentMaxScroll by rememberUpdatedState(maxScroll)
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                val newOffset = (scrollOffset + delta).coerceIn(-currentMaxScroll, 0f)
                val consumed = newOffset - scrollOffset
                scrollOffset = newOffset
                return Offset(0f, consumed)
            }
        }
    }

    val scrollProgress = (1f + scrollOffset / maxScroll).coerceIn(0f, 1f)

    // Prefetch ad for maximum performance
    androidx.compose.runtime.LaunchedEffect(adUnit) {
        if (adUnit != null && adUnit!!.adUnit.isNotEmpty() && BannerAdManager.needsPreload(adUnit!!.adUnit)) {
            BannerAdManager.preloadAd(context, adUnit!!.adUnit)
        }
    }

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
                        .background(Color(viewModel.colorCode.defaultColor()))
                        .clipToBounds()
                ) {
                    PlayerHeaderContent(
                        photoUrl = viewModel.logo.toStringOrEmpty(),
                        name = viewModel.name.toStringOrEmpty(),
                        teamName = viewModel.teamName,
                        profile = profileInfo,
                        progress = scrollProgress,
                        onHeightMeasured = {
                            headerHeight = it
                        }
                    )

                    val appBarAlpha = (1f - scrollProgress * 2f).coerceIn(0f, 1f)
                    val appBarColor =
                        Color(viewModel.colorCode.defaultColor()).copy(alpha = appBarAlpha)

                    FootballTopAppBar(
                        color = appBarColor,
                        title = {
                            if (appBarAlpha > 0.5f) {
                                Text(
                                    text = viewModel.name.toStringOrEmpty(),
                                    color = Color.White.copy(alpha = appBarAlpha),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                        },
                        navigationIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                onBack?.let { backFunc ->
                                    designsystem.component.BackItem(backFunc)
                                    Spacer(modifier = Modifier.width(8.dp))
                                }

                                PlayerYearDropdown(
                                    selectedYear = selectedYear.value,
                                    seasons = items.value,
                                    onYearSelected = { viewModel.updateSelectedYear(it) }
                                )
                            }
                        },
                        actions = {
                            Row {
                                SmallSpace()
                                profileInfo?.player?.apply {
                                    HeaderFavUnFavBtn(
                                        onFollowClick = {
                                            if (it) {
                                                viewModel.logFavoriteAction()
                                                viewModel.addPlayerToFollowing(this)
                                            } else {
                                                viewModel.removePlayerToFollowing(this)
                                            }
                                        }, modifier = Modifier.align(Alignment.CenterVertically),
                                        isFollowing = isFollowing
                                    )
                                }
                                SmallSpace()
                            }

                        },
                        modifier = Modifier
                            .statusBarsPadding()
                            .testTag("niaTopAppBar"),
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    PlayerPage(
                        tabContainerColor = Color(viewModel.colorCode.defaultColor()),
                        onTabSelected = viewModel::logEvent,
                        onPlayerClick = onPlayerClick,
                        onLeagueClick = onLeagueClick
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
 * Season dropdown pinned in the header's app bar, next to the back button — mirrors
 * LeagueYearDropdown's tight alignment so season selection reads the same way here as it does
 * on the league detail screen, instead of living inside the Stats tab's own scrollable content.
 */
@Composable
fun PlayerYearDropdown(
    selectedYear: Int?,
    seasons: List<Int?>?,
    onYearSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    selectedYear?.let { year ->
        Box {
            Row(
                modifier = Modifier.clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    year.toString(),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.size(4.dp))
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    tint = Color.White,
                    contentDescription = stringResource(R.string.season),
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.width(110.dp)
            ) {
                seasons?.forEach { y ->
                    if (y != null) {
                        DropdownMenuItem(
                            onClick = {
                                expanded = false
                                onYearSelected(y)
                            },
                            text = {
                                Text(
                                    text = y.toString(),
                                    fontWeight = if (y == year) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier.background(MaterialTheme.colorScheme.onPrimary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerHeaderContent(
    photoUrl: String,
    name: String,
    teamName: String,
    profile: PlayerStatistics.Response?,
    progress: Float,
    onHeightMeasured: ((androidx.compose.ui.unit.Dp) -> Unit)? = null
) {
    val density = LocalDensity.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .onGloballyPositioned { coordinates ->
                if (progress > 0.95f && profile?.player?.id != null) {
                    onHeightMeasured?.invoke(with(density) { coordinates.size.height.toDp() })
                }
            }
            .graphicsLayer { alpha = progress }
            .statusBarsPadding()
            .padding(top = 56.dp)
            .padding(horizontal = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "Player Photo",
                modifier = Modifier
                    .size(lerp(30.dp, 60.dp, progress))
                    .clip(CircleShape)
                    .align(Alignment.CenterVertically),
                placeholder = painterResource(R.drawable.ic_default_user),
                error = painterResource(R.drawable.ic_default_user)
            )
            Spacer(modifier = Modifier.size(15.dp))
            Column(modifier = (Modifier.weight(0.5f))) {
                Text(
                    text = name,
                    textAlign = TextAlign.Center,
                    fontSize = lerp(16.sp, 20.sp, progress),
                    style = TextStyle(color = Color.White, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.size(5.dp))
                val playerHeader = teamName.ifEmpty {
                    profile?.statistics?.firstOrNull()?.team?.name
                }
                Row(
                    modifier = Modifier
                ) {
                    SmallTeamIcon(
                        modifier = Modifier
                            .size(25.dp),
                        url = profile?.statistics?.firstOrNull()?.team?.logo.toStringOrEmpty()
                    )
                    Text(
                        text = playerHeader.toStringOrEmpty(),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .padding(start = 5.dp),
                        style = TextStyle(
                            fontSize = 14.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Light
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerPage(
    tabContainerColor: Color,
    onTabSelected: (String) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onLeagueClick: (League) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(id = R.string.profile),
        stringResource(id = R.string.stats),
        stringResource(id = R.string.transfers),
        stringResource(id = R.string.trophies),
    )
    val pagerState = rememberPagerState {
        tabs.size
    }
    LaunchedEffect(tabIndex) {
        pagerState.animateScrollToPage(tabIndex)
    }
    LaunchedEffect(key1 = pagerState.currentPage) {
        tabIndex = pagerState.currentPage
        val tabName = when (tabIndex) {
            0 -> AnalyticsEvent.TabName.PROFILE
            1 -> AnalyticsEvent.TabName.PLAYER_STATS
            2 -> AnalyticsEvent.TabName.TRANSFERS
            3 -> AnalyticsEvent.TabName.TROPHIES
            else -> ""
        }
        if (tabName.isNotEmpty()) {
            onTabSelected(tabName)
        }
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        DynamicTabRow(
            containerColor = tabContainerColor,
            tabs = tabs,
            selectedIndex = tabIndex
        ) {
            tabIndex = it
        }
        HorizontalPager(
            state = pagerState, modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { index ->

            if (pagerState.currentPage == index) {
                when (index) {
                    0 -> PlayerProfileScreen()
                    1 -> PlayerStatsScreen()
                    2 -> PlayerTransferScreen(
                        onPlayerClick = onPlayerClick
                    )

                    3 -> PlayerTrophiesScreen()

                }
            }
        }

    }
}


// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Player Detail Loading (Light)", showBackground = true)
@Preview(
    name = "Player Detail Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun PlayerDetailLoadingPreview() {
    FootballTheme {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxSize(),
            color = androidx.compose.material3.MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer)
                )
                designsystem.component.ShimmerLoading(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .height(44.dp)
                )
            }
        }
    }
}
