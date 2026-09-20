package com.football.score.app.ui

import android.annotation.SuppressLint
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration.Short
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult.ActionPerformed
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.football.common.Utils
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToMatchDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.navigateToTeamDetail
import com.football.common.extensions.toStringOrEmpty
import com.football.data.util.NetworkMonitor
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import com.football.score.app.ads.manager.BannerAdManager
import com.football.score.app.ads.ui.FormatAd
import com.football.score.app.navigation.NiaNavHost
import com.football.score.app.navigation.TopLevelDestination
import com.football.score.matches.ui.search.SearchScreen
import designsystem.component.DatePickerBottomSheet
import designsystem.component.MyTopAppBarWithNavigation
import designsystem.component.NiaNavigationSuiteScaffold
import designsystem.theme.FootballTheme
import designsystem.theme.GoalColor
import kotlinx.coroutines.flow.collectLatest
import kotlin.reflect.KClass


@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalComposeUiApi::class,
)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun NiaApp(
    isDarkMode: Boolean,
    windowSizeClass: WindowSizeClass,
    networkMonitor: NetworkMonitor,
    mainNavController: NavHostController,
    windowAdaptiveInfo: WindowAdaptiveInfo = currentWindowAdaptiveInfo(),
    niaAppViewModel: NiaAppViewModel = hiltViewModel(),
    deeplink: Uri? = null
) {
    val navController = rememberNavController()

    val appState: NiaAppState = rememberNiaAppState(
        networkMonitor = networkMonitor,
        windowSizeClass = windowSizeClass,
        isDarkTheme = isDarkMode,
        navController = navController
    )
    val currentDestination = appState.currentDestination

    val snackbarHostState = remember { SnackbarHostState() }
    var lastClickTime by rememberSaveable { mutableLongStateOf(0L) }

    var showSheet by remember { mutableStateOf(false) }
    var matchDateChange by remember { mutableStateOf("") }
    var currentMatch by remember { mutableStateOf("") }
    var adUnit by remember { mutableStateOf<com.football.model.AdUnit?>(null) }

    // Search used to be its own nav destination (navController.navigateToSearch), replacing
    // whatever screen was underneath. It's now an in-place overlay — same pattern as showSheet/
    // DatePickerBottomSheet below — so it draws on top of the current screen instead of
    // navigating away from it.
    var showSearch by remember { mutableStateOf(false) }
    var searchType by remember { mutableStateOf("") }

    // Matches screen's overflow menu (⋮ next to the calendar icon) lives in the shared top app
    // bar, outside MatchesScreen's own composition — MatchesScreen pushes its sortByTime state
    // and actions up here via onMatchesOverflowState, mirroring matchDateChange/currentMatch.
    var matchesSortByTime by remember { mutableStateOf(false) }
    var onToggleMatchesSortByTime by remember { mutableStateOf<() -> Unit>({}) }
    var onCollapseAllLeagues by remember { mutableStateOf<() -> Unit>({}) }
    var onExpandAllLeagues by remember { mutableStateOf<() -> Unit>({}) }

    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) {
        niaAppViewModel.getHomeAdUnit().collectLatest {
            if (it != null) {
                adUnit = it
                if (it.adUnit.isNotEmpty() && BannerAdManager.needsPreload(it.adUnit)) {
                    BannerAdManager.preloadAd(context, it.adUnit)
                }
            }
        }
    }

    NiaAppContent(
        adUnit = adUnit,
        appState = appState,
        windowAdaptiveInfo = windowAdaptiveInfo,
        currentDestination = currentDestination,
        snackbarHostState = snackbarHostState,
        showSheet = showSheet,
        onShowSheetChange = { showSheet = it },
        matchDateChange = matchDateChange,
        onMatchDateChange = { matchDateChange = it },
        currentMatch = currentMatch,
        onCurrentMatchChange = { currentMatch = it },
        onNavigateToTopLevel = { destination ->
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastClickTime < 500) {
                appState.popupBackStack(destination)
            } else {
                appState.navigateToTopLevelDestination(destination)
            }
            lastClickTime = currentTime
        },
        onNavigateToNews = { appState.navigateToNews() },
        onSearch = { query ->
            searchType = query
            showSearch = true
            niaAppViewModel.logEventForSearchAction()
        },
        onMatchScheduleClick = {
            showSheet = true
            niaAppViewModel.logEventForCalenderAction()
        },
        matchesSortByTime = matchesSortByTime,
        onToggleMatchesSortByTime = onToggleMatchesSortByTime,
        onCollapseAllLeagues = onCollapseAllLeagues,
        onExpandAllLeagues = onExpandAllLeagues,
        showSearch = showSearch,
        searchType = searchType,
        searchDate = currentMatch,
        onDismissSearch = { showSearch = false },
        onSearchLeagueClick = { league ->
            showSearch = false
            navController.navigateToLeagueDetail(league)
        },
        onSearchTeamClick = { team ->
            showSearch = false
            navController.navigateToTeamDetail(team)
        },
        onSearchPlayerClick = { player ->
            showSearch = false
            navController.navigateToPlayerDetail(player)
        },
        onSearchFixtureClick = { fixture ->
            showSearch = false
            navController.navigateToMatchDetail(fixture)
        }
    ) { padding, shouldShowTopAppBar ->
        // This lambda holds the actual NavHost content injection
        NiaNavHost(
            appState = appState,
            mainNavHostController = mainNavController,
            onShowSnackbar = { message, action ->
                snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = action,
                    duration = Short,
                ) == ActionPerformed
            },
            matchDateChange = matchDateChange,
            currentMatchDate = { currentMatch = it },
            onMatchesOverflowState = { sortByTime, toggle, collapseAll, expandAll ->
                matchesSortByTime = sortByTime
                onToggleMatchesSortByTime = toggle
                onCollapseAllLeagues = collapseAll
                onExpandAllLeagues = expandAll
            },
            onSearch = { query ->
                searchType = query
                showSearch = true
                niaAppViewModel.logEventForSearchAction()
            },
            uri = deeplink
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NiaAppContent(
    adUnit: com.football.model.AdUnit?,
    appState: NiaAppState?, // Nullable to easily mock in Previews
    windowAdaptiveInfo: WindowAdaptiveInfo,
    currentDestination: NavDestination?,
    snackbarHostState: SnackbarHostState,
    showSheet: Boolean,
    onShowSheetChange: (Boolean) -> Unit,
    matchDateChange: String,
    onMatchDateChange: (String) -> Unit,
    currentMatch: String,
    onCurrentMatchChange: (String) -> Unit,
    onNavigateToTopLevel: (TopLevelDestination) -> Unit,
    onNavigateToNews: () -> Unit,
    onSearch: (String) -> Unit,
    onMatchScheduleClick: () -> Unit,
    matchesSortByTime: Boolean = false,
    onToggleMatchesSortByTime: () -> Unit = {},
    onCollapseAllLeagues: () -> Unit = {},
    onExpandAllLeagues: () -> Unit = {},
    showSearch: Boolean = false,
    searchType: String = "",
    searchDate: String = "",
    onDismissSearch: () -> Unit = {},
    onSearchLeagueClick: (League) -> Unit = {},
    onSearchTeamClick: (TeamNav?) -> Unit = {},
    onSearchPlayerClick: (PlayerNav) -> Unit = {},
    onSearchFixtureClick: (Fixtures.Response) -> Unit = {},
    content: @Composable (PaddingValues, Boolean) -> Unit // NavHost injection
) {
    val topLevelDestinations = TopLevelDestination.entries
    val currentTopLevelDestination = appState?.currentTopLevelDestination

    // The "LIVE" toggle chip (MatchesScreen.kt's LiveChip) only renders on the Matches
    // destination's "Today" pager page — mirror that exact condition here so the FAB only
    // moves up when the chip it's stacking above is actually on screen, not for the whole
    // Matches destination regardless of which date tab is selected.
    val isLiveChipVisible = currentTopLevelDestination == TopLevelDestination.MATCHES &&
            Utils.isTodayDate(currentMatch)
    val newsFabBottomPadding by animateDpAsState(
        targetValue = if (isLiveChipVisible) 64.dp else 16.dp,
        animationSpec = tween(durationMillis = 250),
        label = "newsFabBottomPadding"
    )

    NiaNavigationSuiteScaffold(
        navigationSuiteItems = {
            topLevelDestinations.forEach { destination ->
                val selected = currentDestination.isRouteInHierarchy(destination.baseRoute)

                // MaterialTheme.colorScheme.onSurface (Black) was used for both the selected AND
                // unselected icon/label — meaning every bottom-nav item, active or not, rendered
                // in the exact same color with no visual indicator of which tab you're on.
                // onSurfaceVariant isn't a safe substitute either: it's literally Color.White in
                // this app's light theme (invisible on the white bottom bar) — see Theme.kt. Using
                // explicit, known-good colors instead: brand green for selected, muted gray for not.
                val unselectedNavColor = Color(0xFF8A8F98)
                item(
                    selected = selected,
                    onClick = { onNavigateToTopLevel(destination) },
                    icon = {
                        if (destination.unselectedIcon is ImageVector) {
                            Icon(
                                imageVector = destination.unselectedIcon,
                                contentDescription = stringResource(destination.titleTextId),
                                tint = unselectedNavColor
                            )
                        } else {
                            Image(
                                painter = painterResource(destination.unselectedIcon as Int),
                                contentDescription = stringResource(destination.titleTextId),
                                colorFilter = ColorFilter.tint(unselectedNavColor)
                            )
                        }
                    },
                    selectedIcon = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (destination.selectedIcon is ImageVector) {
                                Icon(
                                    imageVector = destination.selectedIcon,
                                    contentDescription = stringResource(destination.titleTextId),
                                    tint = GoalColor
                                )
                            } else {
                                Image(
                                    painter = painterResource(destination.selectedIcon as Int),
                                    contentDescription = stringResource(destination.titleTextId),
                                    colorFilter = ColorFilter.tint(GoalColor)
                                )
                            }
                        }
                    },
                    label = {
                        Text(
                            stringResource(destination.iconTextId),
                            color = if (selected) GoalColor else unselectedNavColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    modifier = Modifier.testTag("NiaNavItem"),
                )
            }
        },
        modifier = Modifier.fillMaxSize(),
        windowAdaptiveInfo = windowAdaptiveInfo,
    ) {
      // Search overlays only this content slot, not the navigation suite item strip that
      // NiaNavigationSuiteScaffold draws around it (the real bottom nav bar/rail) — mirrors
      // FotMob, where the bottom tab bar stays fully visible and interactive while its search
      // panel is open, instead of the panel burying it under a full-screen replacement.
      Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.semantics {
                testTagsAsResourceId = true
            },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (currentTopLevelDestination != null && currentTopLevelDestination != TopLevelDestination.VIDEO) {
                    // Scaffold already lifts the FAB above bottomBar (bottom nav + ad banner)
                    // automatically. The Matches destination previously added an extra 90.dp on
                    // top of that, which floated the FAB up into the middle of the scrolling
                    // match list and clipped row content (team names, the LIVE badge) instead of
                    // sitting just above the ad banner like every other destination.
                    FloatingActionButton(
                        onClick = onNavigateToNews,
                        // Animates between stacking above the Matches tab's "LIVE" toggle chip
                        // (when it's actually on screen — the Today pager page) and the FAB's
                        // normal lower position everywhere else, instead of jump-cutting between
                        // the two or sitting with a dead gap beneath it when the chip is hidden.
                        modifier = Modifier.padding(
                            bottom = newsFabBottomPadding,
                            end = 8.dp
                        ),
                        // MaterialTheme.colorScheme.primary is literally Color.Black in this
                        // app's light theme (and white in dark theme, see Theme.kt) — not the
                        // brand green — so this rendered as a flat black button. GoalColor is
                        // the same #1DB954 green used across the header/badges/score accents.
                        containerColor = GoalColor,
                        contentColor = Color.White,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Newspaper,
                            contentDescription = stringResource(com.football.common.R.string.news),
                            tint = Color.White
                        )
                    }
                }
            },
            bottomBar = {
                if (currentTopLevelDestination != null && currentTopLevelDestination != TopLevelDestination.VIDEO && adUnit != null) {
                    FormatAd(
                        modifier = Modifier.fillMaxWidth(),
                        adUnit = adUnit
                    )
                }
            }
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .consumeWindowInsets(padding)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Horizontal,
                        ),
                    ),
            ) {
                // Show the top app bar on top level destinations.
                val shouldShowTopAppBar =
                    currentTopLevelDestination != null && currentTopLevelDestination != TopLevelDestination.VIDEO

                if (shouldShowTopAppBar) {
                    MyTopAppBarWithNavigation(
                        titleTextId = currentTopLevelDestination!!.titleTextId,
                        onSearch = onSearch,
                        onMatchSchedule = onMatchScheduleClick,
                        sortByTime = matchesSortByTime,
                        onToggleSortByTime = onToggleMatchesSortByTime,
                        onCollapseAllLeagues = onCollapseAllLeagues,
                        onExpandAllLeagues = onExpandAllLeagues
                    )
                }

                Box(
                    modifier = Modifier.consumeWindowInsets(
                        if (shouldShowTopAppBar) {
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Top)
                        } else {
                            WindowInsets(0, 0, 0, 0)
                        },
                    ),
                ) {
                    if (showSheet) {
                        DatePickerBottomSheet(
                            onDismiss = { onShowSheetChange(false) },
                            matchDate = { onMatchDateChange(it.toStringOrEmpty()) }
                        )
                    }

                    // Inject the navigation host / content
                    content(padding, shouldShowTopAppBar)
                }
            }
        }

        // The overlay isn't a real nav destination, so nothing normally consumes system back
        // while it's open. SearchScreen's own SearchBar registers its own back handler while
        // expanded and is usually the first to see the press (redirected to onDismissSearch —
        // see its onExpandedChange), but that handler only exists while the SearchBar is
        // actually composed and expanded; if it isn't (e.g. mid-recomposition), an unhandled
        // back press falls through to the Activity's default behavior and exits the whole app
        // instead of just closing search. This is the guaranteed fallback for that gap.
        androidx.activity.compose.BackHandler(enabled = showSearch) {
            onDismissSearch()
        }

        // FotMob-style search: a top-anchored panel that overlaps the current screen instead of
        // replacing it — a dim scrim over the content below (tapping it dismisses, like tapping
        // outside any dropdown), the panel itself capped short of the full height so the scrim
        // remains visible and reachable beneath it, and rounded only at the bottom edge since it
        // sits flush against the top of this content area.
        AnimatedVisibility(
            visible = showSearch,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(200)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onDismissSearch() }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.8f)
                        .align(Alignment.TopCenter)
                        // Consumes taps so they don't fall through to the scrim's dismiss handler
                        // behind it.
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {},
                    shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    SearchScreen(
                        type = searchType,
                        date = searchDate,
                        onBack = onDismissSearch,
                        onLeagueClick = onSearchLeagueClick,
                        onTeamClick = onSearchTeamClick,
                        onPlayerClick = onSearchPlayerClick,
                        onFixtureClick = onSearchFixtureClick
                    )
                }
            }
        }
      }
    }

}

private fun NavDestination?.isRouteInHierarchy(route: KClass<*>) = this?.hierarchy?.any {
    it.hasRoute(route)
} == true

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Home Scaffold (Light Mode)", showBackground = true, device = "id:pixel_7_pro")
@Preview(
    name = "Home Scaffold (Dark Mode)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    device = "id:pixel_7_pro"
)
@Composable
fun NiaAppPreview() {
    FootballTheme {
        NiaAppContent(
            adUnit = null,
            appState = null, // Handled safely via nullable architecture
            windowAdaptiveInfo = currentWindowAdaptiveInfo(),
            currentDestination = null, // Defaults to nothing selected, perfectly fine for layout Preview
            snackbarHostState = remember { SnackbarHostState() },
            showSheet = false,
            onShowSheetChange = {},
            matchDateChange = "",
            onMatchDateChange = {},
            currentMatch = "",
            onCurrentMatchChange = {},
            onNavigateToTopLevel = {},
            onNavigateToNews = {},
            onSearch = {},
            onMatchScheduleClick = {}
        ) { padding, _ ->
            // Inject dummy content to simulate the NavHost
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Screen Content Area",
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

