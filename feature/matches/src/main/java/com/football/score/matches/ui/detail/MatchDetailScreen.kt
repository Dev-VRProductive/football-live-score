package com.football.score.matches.ui.detail

import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.filled.NotificationsActive
import com.football.ui.alerts.AlertSheetHost
import com.football.ui.alerts.rememberAlertSheetState
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.CalendarContract
import android.text.format.DateUtils
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Shortcut
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.MatchItem
import com.football.common.R
import com.football.common.extensions.canShowElapsedTime
import com.football.common.extensions.getLocalizedFixtureStatus
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.data.AppWidgetKeys.APP_WIDGET_TYPE
import com.football.data.AppWidgetKeys.MATCH_ID
import com.football.data.AppWidgetKeys.WIDGET_MESSAGE_ACTION
import com.football.model.FixtureDetail
import com.football.model.Fixtures
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.score.app.ads.manager.BannerAdManager
import com.football.score.app.ads.ui.FormatAd
import com.football.score.matches.ui.detail.tabItem.EventScreen
import com.football.score.matches.ui.detail.tabItem.H2HScreen
import com.football.score.matches.ui.detail.tabItem.InsightsScreen
import com.football.score.matches.ui.detail.tabItem.LineUpScreen
import com.football.score.matches.ui.detail.tabItem.PlayerStatsScreen
import com.football.score.matches.ui.detail.tabItem.PredictionScreen
import com.football.score.matches.ui.detail.tabItem.StatsScreen
import com.football.score.matches.ui.detail.tabItem.TableScreen
import com.football.ui.DevicePreviews
import designsystem.component.DynamicTabRow
import designsystem.component.FootImage
import designsystem.component.FootballTopAppBar
import designsystem.component.BackItem
import designsystem.component.CircleIconButton
import designsystem.component.MinSpace
import designsystem.icon.NiaIcons
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest
import timber.log.Timber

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
                if (it.adUnit.isNotEmpty() && BannerAdManager.needsPreload(
                        it.adUnit,
                        collapsible = true
                    )
                ) {
                    BannerAdManager.preloadAd(context, it.adUnit, collapsible = true)
                }
            }
        }
    }



    val snackbarHostState = remember { SnackbarHostState() }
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
                onTeam = onTeam,
                snackbarHostState = snackbarHostState,
                matchDetailViewModel = viewModel
            )
            SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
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
    snackbarHostState: SnackbarHostState,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {

    val tabs = matchDetailViewModel.tabs.collectAsStateWithLifecycle()
    val matchDetails by matchDetailViewModel.matchDetails.collectAsStateWithLifecycle()
    val isFetchingFreshData by matchDetailViewModel.isFetchingFreshData.collectAsStateWithLifecycle()

    // A fixed 80dp left as little as 26dp for the bar under tall cutout status bars.
    val toolbarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 56.dp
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
                isFetchingFreshData = isFetchingFreshData,
                progress = scrollProgress,
                onFlagClick = onFlagClick,
                onHeightMeasured = {
                    headerHeight = it
                }
            )

            FixtureDetailAppBar(
                onBack,
                Modifier,
                matchDetailViewModel,
                snackbarHostState,
                1f - scrollProgress
            )
        }
        if (tabs.value.size > 1) {
            FixturePage(
                onPlayerClick = onPlayerClick,
                onFixtureClick = onFixtureClick,
                onTeam = onTeam,
                onVideoClick = onVideoClick,
                matchHighlightsSlot = matchHighlightsSlot,
                tabs = tabs.value,
                matchDetailViewModel = matchDetailViewModel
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
    LaunchedEffect(pagerState, tabs) {
        // Collect from the snapshotFlow reading the currentPage safely
        var previousPage: Int? = null
        snapshotFlow { pagerState.currentPage }.collect { page ->
            if (previousPage != null && previousPage != page) {
                val fromTab = tabs.getOrNull(previousPage!!)?.name?.lowercase() ?: previousPage.toString()
                val toTab = tabs.getOrNull(page)?.name?.lowercase() ?: page.toString()
                matchDetailViewModel.onIntent(MatchDetailUiIntent.LogMatchTabSwitched(fromTab, toTab))
            }
            previousPage = page

            when (tabs.getOrNull(page)) {
                MatchItem.INSIGHTS -> matchDetailViewModel.logEvent("Insights")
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
                when (tabs.getOrNull(index)) {
                    MatchItem.INSIGHTS -> InsightsScreen(
                        fixtureId = this,
                        onPlayerClick = onPlayerClick,
                        onVideoClick = onVideoClick,
                        matchHighlightsSlot = matchHighlightsSlot,
                        matchDetailViewModel = matchDetailViewModel
                    )

                    MatchItem.EVENTS -> EventScreen(
                        fixtureId = this,
                        onPlayerClick = onPlayerClick,
                        onVideoClick = onVideoClick,
                        matchDetailViewModel = matchDetailViewModel
                    )

                    MatchItem.SUMMARY -> EventScreen(
                        fixtureId = this,
                        onPlayerClick = onPlayerClick,
                        showEvents = false,
                        onVideoClick = onVideoClick,
                        matchHighlightsSlot = matchHighlightsSlot,
                        matchDetailViewModel = matchDetailViewModel
                    )

                    MatchItem.PREVIEW -> PredictionScreen(
                        fixtureId = this,
                        viewModel = matchDetailViewModel
                    )
                    MatchItem.LINEUP -> LineUpScreen(
                        fixtureId = this,
                        onPlayerClick = onPlayerClick,
                        matchDetailViewModel = matchDetailViewModel
                    )

                    MatchItem.TABLE -> TableScreen(
                        onTeamClick = onTeam,
                        matchDetailViewModel = matchDetailViewModel
                    )
                    MatchItem.STATS -> StatsScreen(
                        fixtureId = this,
                        matchDetailViewModel = matchDetailViewModel
                    )
                    MatchItem.PLAYERS -> PlayerStatsScreen(
                        players = matchDetailViewModel.matchDetails.value.let {
                            if (it is Result.Success) it.data.players else null
                        },
                        team1Id = matchDetailViewModel.matchDetail.teamId1.toIntOrDefault(),
                        team2Id = matchDetailViewModel.matchDetail.teamId2.toIntOrDefault()
                    )

                    MatchItem.H2H -> H2HScreen(
                        onFixtureClick = onFixtureClick,
                        matchDetailViewModel = matchDetailViewModel
                    )
                    null -> {}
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
    snackbarHostState: SnackbarHostState,
    progress: Float = 0f
) {

    val matchDetails by matchDetailViewModel.matchDetails.collectAsStateWithLifecycle()
    val isFetchingFreshData by matchDetailViewModel.isFetchingFreshData.collectAsStateWithLifecycle()
    val alertSelection by matchDetailViewModel.alertSelection.collectAsStateWithLifecycle()
    val alertSheet = rememberAlertSheetState()
    val sheetMatch = (matchDetails as? Result.Success)?.data
    AlertSheetHost(
        state = alertSheet,
        selection = alertSelection.takeIf { sheetMatch != null },
        name = sheetMatch?.let { "${it.teams?.home?.name.orEmpty()} vs ${it.teams?.away?.name.orEmpty()}" }.orEmpty(),
        imageUrl = sheetMatch?.league?.logo,
        subtitle = sheetMatch?.league?.name,
        snackbarHostState = snackbarHostState,
        onPresetSelected = matchDetailViewModel::onAlertPresetSelected,
        onKindToggled = matchDetailViewModel::onAlertKindToggled,
    )
    val canShowPinWidget = remember(matchDetails) {
        (matchDetails as? Result.Success)?.data?.fixture?.status?.short?.canShowElapsedTime()
            ?: false
    }

    // Show background when collapsed for button visibility
    val appBarColor = Color.Transparent

    // Compact bar snaps to fully opaque well before the hero below is done fading out (starts at
    // 50% collapsed, fully formed by 80%), so it reads as a crisp toolbar rather than lingering
    // half-transparent alongside the fading hero content.
    val titleAlpha = ((progress - 0.5f) / 0.3f).coerceIn(0f, 1f)

    Box {
        FootballTopAppBar(
            modifier = Modifier.statusBarsPadding(),
            color = appBarColor,
            navigationIcon = {
                if (onBack != null) {
                    BackItem(onBack)
                }
            },
            title = {
                if (titleAlpha > 0f && matchDetails is Result.Success) {
                    val data = (matchDetails as Result.Success).data
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp)
                            .graphicsLayer { alpha = titleAlpha.coerceIn(0f, 1f) },
                        horizontalArrangement = Arrangement.spacedBy(
                            16.dp,
                            Alignment.CenterHorizontally
                        ),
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
                    (matchDetails as? Result.Success)?.data?.let { match ->
                        val statusShort = match.fixture?.status?.short
                        val isNotStarted = statusShort == "NS" || statusShort == "TBD"
                        if (isNotStarted) {
                            AddMatchToCalendarButton(match = match)
                        }
                        if (statusShort !in FINISHED_STATUSES) {
                            val followed = alertSelection?.kinds?.isNotEmpty() == true
                            MatchAlertsButton(
                                followed = followed,
                                onClick = {
                                    if (followed) {
                                        alertSheet.open()
                                    } else {
                                        matchDetailViewModel.followMatchAlerts()
                                        alertSheet.openAfterFollow()
                                    }
                                },
                            )
                        }
                        ShareMatchButton(
                            match = match,
                            onShared = matchDetailViewModel::logShareMatch
                        )
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && canShowPinWidget) {
                        PinMatchWidgetButton()
                    }
                    MinSpace()
                }

            },
        )

        // Same "still confirming real data" signal as MatchHeader's own bar, moved here too —
        // MatchHeader fades out once the hero has scrolled mostly out of view, and this compact
        // bar is the only thing left on screen at that point, so without this the indicator would
        // simply vanish partway through a scroll instead of handing off to the collapsed toolbar.
        if (isFetchingFreshData && titleAlpha > 0f) {
            LinearProgressIndicator(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .graphicsLayer { alpha = titleAlpha },
                color = Color.White.copy(alpha = 0.85f),
                trackColor = Color.White.copy(alpha = 0.2f),
                strokeCap = StrokeCap.Square
            )
        }
    }
}

@Composable
private fun AddMatchToCalendarButton(match: FixtureDetail.Response) {
    val context = LocalContext.current
    CircleIconButton(
        icon = NiaIcons.Calender,
        contentDescription = stringResource(R.string.add_to_calendar),
        onClick = {
            context.addMatchToCalendar(match)
        }
    )
}

private fun Context.addMatchToCalendar(match: FixtureDetail.Response) {
    val home = match.teams?.home?.name.orEmpty()
    val away = match.teams?.away?.name.orEmpty()
    val league = match.league?.name.orEmpty()
    val title = if (home.isNotEmpty() && away.isNotEmpty()) "$home vs $away" else league

    val timestamp = match.fixture?.timestamp ?: 0L
    val startMillis = if (timestamp > 0) timestamp * 1000L else System.currentTimeMillis() + 3600000L
    val endMillis = startMillis + (105 * 60 * 1000L)

    val venueName = match.fixture?.venue?.name
    val venueCity = match.fixture?.venue?.city
    val location = listOfNotNull(venueName, venueCity, league.takeIf { venueName.isNullOrEmpty() })
        .filter { it.isNotBlank() }
        .joinToString(", ")

    val matchId = match.fixture?.id
    val matchLink = if (matchId != null) "https://format11.com/match/$matchId" else "https://play.google.com/store/apps/details?id=$packageName"
    val description = getString(R.string.add_to_calendar_description, league, matchLink)

    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.Events.TITLE, title)
        putExtra(CalendarContract.Events.DESCRIPTION, description)
        putExtra(CalendarContract.Events.EVENT_LOCATION, location)
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
        putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)
    }

    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, getString(R.string.no_calendar_app_found), Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Timber.e(e, "Failed to launch calendar intent")
    }
}

// Over, or never going to be played: nothing left to alert about
private val FINISHED_STATUSES = setOf("FT", "AET", "PEN", "PST", "CANC", "ABD", "AWD", "WO")

/** Follows the match for alerts (first tap) and opens its alert sheet. */
@Composable
private fun MatchAlertsButton(followed: Boolean, onClick: () -> Unit) {
    CircleIconButton(
        icon = if (followed) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsNone,
        contentDescription = stringResource(if (followed) R.string.alert_bell_on else R.string.alert_bell_follow_match),
        onClick = onClick,
    )
}

@Composable
private fun ShareMatchButton(match: FixtureDetail.Response, onShared: () -> Unit) {
    val context = LocalContext.current
    CircleIconButton(
        icon = Icons.AutoMirrored.Outlined.Shortcut,
        contentDescription = stringResource(R.string.share_match),
        onClick = {
            onShared()
            context.shareMatch(match)
        }
    )
}

private fun Context.shareMatch(match: FixtureDetail.Response) {
    val home = match.teams?.home?.name.orEmpty()
    val away = match.teams?.away?.name.orEmpty()
    val status = match.fixture?.status?.short.orEmpty()
    val homeGoals = match.goals?.home
    val awayGoals = match.goals?.away
    val headline = if (status != "NS" && homeGoals != null && awayGoals != null) {
        "$home $homeGoals-$awayGoals $away · ${getLocalizedFixtureStatus(status)}"
    } else {
        val kickoff = match.fixture?.timestamp?.let {
            DateUtils.formatDateTime(
                this,
                it * 1000,
                DateUtils.FORMAT_SHOW_WEEKDAY or DateUtils.FORMAT_SHOW_DATE or
                    DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_ALL
            )
        }
        listOfNotNull("$home vs $away", kickoff).joinToString(" · ")
    }
    val matchId = match.fixture?.id
    val shareLink = if (matchId != null) "https://format11.com/match/$matchId" else "https://play.google.com/store/apps/details?id=$packageName"
    val intent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, getString(R.string.share_match_text, headline, shareLink))
    startActivity(Intent.createChooser(intent, null))
}

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PinMatchWidgetButton(
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    // Small widget is temporarily withdrawn (disabled in the manifest) until its layout is
    // fixed, so tapping this pins the big widget directly instead of opening a size-choice
    // sheet with only one real option in it.
    CircleIconButton(
        icon = Icons.Outlined.Widgets,
        contentDescription = stringResource(R.string.Big_widget),
        onClick = { addWidget(matchDetailViewModel.matchDetail.matchId, "big", context) }
    )
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Match Detail - Loading (Light)", showBackground = true)
@Preview(
    name = "Match Detail - Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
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
