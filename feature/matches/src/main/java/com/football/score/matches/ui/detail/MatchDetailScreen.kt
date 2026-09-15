package com.football.score.matches.ui.detail

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.MatchItem
import com.football.common.R
import com.football.common.extensions.canShowElapsedTime
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.data.AppWidgetKeys.APP_WIDGET_TYPE
import com.football.data.AppWidgetKeys.MATCH_ID
import com.football.data.AppWidgetKeys.WIDGET_MESSAGE_ACTION
import com.football.model.Fixtures
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.network.BuildConfig
import com.football.score.app.ads.manager.BannerAdManager
import com.football.score.app.ads.ui.FormatAd
import com.football.score.matches.ui.detail.tabItem.EventScreen
import com.football.score.matches.ui.detail.tabItem.H2HScreen
import com.football.score.matches.ui.detail.tabItem.LineUpScreen
import com.football.score.matches.ui.detail.tabItem.PlayerStatsScreen
import com.football.score.matches.ui.detail.tabItem.PredictionScreen
import com.football.score.matches.ui.detail.tabItem.StatsScreen
import com.football.score.matches.ui.detail.tabItem.TableScreen
import com.football.ui.DevicePreviews
import androidx.compose.ui.tooling.preview.Preview
import designsystem.component.BackItem
import designsystem.component.DynamicTabRow
import designsystem.component.FootImage
import designsystem.component.FootballTopAppBar
import designsystem.component.MatchMiniWidgetContentPreview
import designsystem.component.MatchWidgetContentPreview
import designsystem.component.MinSpace
import designsystem.component.debounceClick
import designsystem.theme.FootballTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@DevicePreviews
@Composable
fun MatchDetailScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onTeam: (TeamNav) -> Unit,
    onFlagClick: ((TeamNav) -> Unit)? = null,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onVideoClick: (String) -> Unit = {},
    matchHighlightsSlot: (@Composable (homeTeam: String, awayTeam: String) -> Unit)? = null,
    viewModel: MatchDetailViewModel = hiltViewModel()
) {
    var adUnit by remember { mutableStateOf<com.football.model.AdUnit?>(null) }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.getAdUnit().collectLatest {
            if (it != null) {
                adUnit = it
                if (it.adUnit.isNotEmpty() && BannerAdManager.needsPreload(it.adUnit, collapsible = true)) {
                    BannerAdManager.preloadAd(context, it.adUnit, collapsible = true)
                }
            }
        }
    }



    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            FixtureDetailScreen(
                modifier = Modifier.fillMaxSize(),
                onFlagClick = onFlagClick,
                onBack = onBack,
                onFixtureClick = onFixtureClick,
                onPlayerClick = onPlayerClick,
                onVideoClick = onVideoClick,
                matchHighlightsSlot = matchHighlightsSlot,
                onTeam = onTeam
            )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixtureDetailScreen(
    modifier: Modifier = Modifier,
    onFlagClick: ((TeamNav) -> Unit)? = null,
    onBack: (() -> Unit)?,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onPlayerClick: (PlayerNav) -> Unit,
    onVideoClick: (String) -> Unit = {},
    matchHighlightsSlot: (@Composable (homeTeam: String, awayTeam: String) -> Unit)? = null,
    onTeam: (TeamNav) -> Unit,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
){

    val tabs = matchDetailViewModel.tabs.collectAsStateWithLifecycle()
    val matchDetails by matchDetailViewModel.matchDetails.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()
    val context = LocalContext.current

    val showBottomSheet =
        matchDetailViewModel.showAppWidgetBottomsheet.collectAsStateWithLifecycle()

    val toolbarHeight = 80.dp
    var headerHeight by remember { mutableStateOf(260.dp) }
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
    // 1.0 is fully expanded, 0.0 is fully collapsed

    Column(
        modifier = modifier.nestedScroll(nestedScrollConnection)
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
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            MatchHeader(
                matchDetailArgs = matchDetailViewModel.matchDetail,
                matchDetailsResult = matchDetails,
                progress = scrollProgress,
                onFlagClick = onFlagClick,
                onHeightMeasured = {
                    headerHeight = it
                }
            )

            // App handle bar for the bottom sheet (optional but adds polish)
            FixtureDetailAppBar(
                onBack,
                Modifier,
                matchDetailViewModel,
                1f - scrollProgress
            )

            ShowWidgetChooseOption(
                showBottomSheet,
                scope,
                sheetState,
                matchDetailViewModel,
                context
            )
        }
        if (tabs.value.size > 1) {
            FixturePage(
                onPlayerClick,
                onFixtureClick,
                onTeam,
                onVideoClick,
                matchHighlightsSlot,
                tabs.value
            )
        }

    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ShowWidgetChooseOption(
    showBottomSheet: State<Boolean>,
    scope: CoroutineScope,
    sheetState: SheetState,
    matchDetailViewModel: MatchDetailViewModel,
    context: Context
) {
    if (showBottomSheet.value) {
        LaunchedEffect(Unit) {
            sheetState.show()
        }
        ModalBottomSheet(
            onDismissRequest = {
                matchDetailViewModel.hideBottomSheet()
            },
            sheetState = sheetState,
        )
        {
            // The content of the bottom sheet
            WidgetSizeOptionsWidget(
                onApply = { size ->
                    println("Selected size: $size") //  Handle the selected size
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            matchDetailViewModel.hideBottomSheet()
                            /*val activity = context.findActivity()
                            if (activity != null) {
                                InterstitialAdManager.showAdImmediately(activity, {
                                    addWidget(
                                        matchDetailViewModel.matchDetail.matchId,
                                        size,
                                        context
                                    )
                                })
                            } else {
                                addWidget(matchDetailViewModel.matchDetail.matchId, size, context)
                            }*/
                            addWidget(
                                matchDetailViewModel.matchDetail.matchId,
                                size,
                                context
                            )
                        }
                    }

                },
                onDismiss = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            matchDetailViewModel.hideBottomSheet()
                        }
                    }
                },
                matchDetailViewModel
            )
        }

    }
}

fun addWidget(matchId: String, size: String, context: Context) {
    val intent =
        Intent(WIDGET_MESSAGE_ACTION).apply {
            putExtra("source", "widget")
            putExtra(MATCH_ID, matchId)
            putExtra(APP_WIDGET_TYPE, size)
            setPackage(context.packageName) // Ensures it's only delivered within your app
        }
    context.sendBroadcast(intent)
}

@Composable
private fun FixturePage(
    onPlayerClick: (PlayerNav) -> Unit,
    onFixtureClick: (Fixtures.Response) -> Unit,
    onTeam: (TeamNav) -> Unit,
    onVideoClick: (String) -> Unit = {},
    matchHighlightsSlot: (@Composable (homeTeam: String, awayTeam: String) -> Unit)? = null,
    tabs: List<MatchItem>,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var tabIndex by remember { mutableIntStateOf(0) }


    val pagerState = rememberPagerState {
        tabs.size
    }
    LaunchedEffect(tabIndex) {
        pagerState.animateScrollToPage(tabIndex)
    }
    LaunchedEffect(key1 = pagerState.currentPage) {
        tabIndex = pagerState.currentPage
    }
    LaunchedEffect(pagerState) {
        // Collect from the a snapshotFlow reading the currentPage
        snapshotFlow { pagerState.currentPage }.collect { page ->
            // Do something with each page change, for example:
            // viewModel.sendPageSelectedEvent(page)
            when (tabs[page]) {
                MatchItem.EVENTS -> matchDetailViewModel.logEvent("Events")
                MatchItem.SUMMARY -> matchDetailViewModel.logEvent("Summary")
                MatchItem.PREVIEW -> matchDetailViewModel.logEvent("Preview")
                MatchItem.LINEUP -> matchDetailViewModel.logEvent("LineUp")
                MatchItem.TABLE -> matchDetailViewModel.logEvent("Table")
                MatchItem.STATS -> matchDetailViewModel.logEvent("Stats")
                MatchItem.H2H -> matchDetailViewModel.logEvent("H2H")

                else -> {}
            }
        }
    }
    Column(Modifier) {
        val items = tabs.map {
            stringResource(
                id = it.res
            )
        }
        DynamicTabRow(tabs = items, selectedIndex = tabIndex) {
            tabIndex = it
        }
        HorizontalPager(
            state = pagerState,
            key = { index -> tabs.getOrNull(index) ?: index },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { index ->
            matchDetailViewModel.matchDetail.matchId.apply {
                when (tabs[index]) {
                    MatchItem.EVENTS -> EventScreen(
                        fixtureId = this,
                        onPlayerClick = onPlayerClick,
                        onVideoClick = onVideoClick
                    )

                    MatchItem.SUMMARY -> EventScreen(
                        fixtureId = this,
                        onPlayerClick = onPlayerClick,
                        showEvents = false,
                        onVideoClick = onVideoClick,
                        matchHighlightsSlot = matchHighlightsSlot
                    )

                    MatchItem.PREVIEW -> PredictionScreen(fixtureId = this)
                    MatchItem.LINEUP -> LineUpScreen(
                        fixtureId = this,
                        onPlayerClick = onPlayerClick
                    )

                    MatchItem.TABLE -> TableScreen(onTeamClick = onTeam)
                    MatchItem.STATS -> StatsScreen(fixtureId = this)
                    MatchItem.PLAYERS -> PlayerStatsScreen(
                        players = matchDetailViewModel.matchDetails.value.let {
                            if (it is Result.Success) it.data.players else null
                        },
                        team1Id = matchDetailViewModel.matchDetail.teamId1.toIntOrDefault(),
                        team2Id = matchDetailViewModel.matchDetail.teamId2.toIntOrDefault()
                    )
                    MatchItem.H2H -> H2HScreen(onFixtureClick = onFixtureClick)

                }
            }
        }
    }
}


@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun FixtureDetailAppBar(
    onBack: (() -> Unit)?,
    modifier: Modifier,
    matchDetailViewModel: MatchDetailViewModel,
    progress: Float = 0f
) {

    val matchDetails by matchDetailViewModel.matchDetails.collectAsStateWithLifecycle()
    val canShowPinWidget = remember(matchDetails) {
        (matchDetails as? Result.Success)?.data?.fixture?.status?.short?.canShowElapsedTime() ?: false
    }

    // Show background when collapsed for button visibility
    val appBarColor = Color.Transparent

    FootballTopAppBar(
        modifier = Modifier.statusBarsPadding(),
        color = appBarColor,
        navigationIcon = {
            if (onBack != null) {
                BackItem(onBack)
            }
        },
        title = {
            // Compact bar snaps to fully opaque well before the hero below is done fading out
            // (starts at 50% collapsed, fully formed by 80%), so it reads as a crisp toolbar
            // rather than lingering half-transparent alongside the fading hero content.
            val titleAlpha = ((progress - 0.5f) / 0.3f).coerceIn(0f, 1f)
            if (titleAlpha > 0f && matchDetails is Result.Success) {
                val data = (matchDetails as Result.Success).data
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 16.dp)
                        .graphicsLayer { alpha = titleAlpha.coerceIn(0f, 1f) },
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FootImage(
                        url = data.teams?.home?.logo.toStringOrEmpty(),
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "${data.goals?.home ?: 0}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = data.fixture?.status?.short ?: "FT",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "${data.goals?.away ?: 0}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    FootImage(
                        url = data.teams?.away?.logo.toStringOrEmpty(),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        actions = {
            Row {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && canShowPinWidget) {
                    PinMatchWidgetButton()
                }
                MinSpace()
            }

        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PinMatchWidgetButton(
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    Icon(
        Icons.Outlined.Widgets,
        modifier = Modifier
            .padding(5.dp)
            .size(25.dp)
            .debounceClick {

                matchDetailViewModel.showBottomSheet()
            }, contentDescription = "",
        tint = Color.White

    )


}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetSizeOptionsWidget(
    onApply: (String) -> Unit,
    onDismiss: () -> Unit,
    matchDetailViewModel: MatchDetailViewModel
) {
    var selectedSize by rememberSaveable { mutableStateOf("small") }
    val matchDetails by matchDetailViewModel.matchDetails.collectAsStateWithLifecycle()
    val fixture = (matchDetails as? Result.Success)?.data
    Column(modifier = Modifier.padding(20.dp)) {
        Text(
            text = stringResource(R.string.choose_widget_size),
            style = TextStyle(fontSize = 16.sp),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { selectedSize = "small" },
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                onClick = { selectedSize = "small" },
                selected = selectedSize == "small",
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (fixture != null) {

                    MatchMiniWidgetContentPreview(data = fixture)
                    MinSpace()
                    Text(
                        text = stringResource(R.string.small_widget),
                        style = TextStyle(fontSize = 16.sp)
                    )
                }
            }

        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { selectedSize = "medium" },
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                onClick = { selectedSize = "medium" },
                selected = selectedSize == "medium",
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (fixture != null) {

                    MatchWidgetContentPreview(data = fixture)
                    MinSpace()
                    Text(
                        text = stringResource(R.string.Big_widget),
                        style = TextStyle(fontSize = 16.sp),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { onApply(selectedSize) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.apply))
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Match Detail - Loading (Light)", showBackground = true)
@Preview(name = "Match Detail - Loading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun MatchDetailLoadingPreview() {
    FootballTheme {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxSize(),
            color = androidx.compose.material3.MaterialTheme.colorScheme.background
        ) {
            designsystem.component.ShimmerLoading(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(80.dp)
            )
        }
    }
}
