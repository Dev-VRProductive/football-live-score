package com.football.score.home.ui

import android.annotation.SuppressLint
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.football.common.extensions.navigateToSearch
import com.football.common.extensions.toStringOrEmpty
import com.football.data.util.NetworkMonitor
import com.football.network.BuildConfig
import com.football.score.app.ads.manager.BannerAdManager
import com.football.score.app.ads.ui.FormatAd
import com.football.score.home.navigation.NiaNavHost
import com.football.score.home.navigation.TopLevelDestination
import androidx.compose.ui.tooling.preview.Preview
import designsystem.component.DatePickerBottomSheet
import designsystem.component.MyTopAppBarWithNavigation
import designsystem.component.NiaNavigationSuiteScaffold
import designsystem.theme.FootballTheme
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
    deeplink: Uri?=null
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
            navController.navigateToSearch(query, currentMatch)
            niaAppViewModel.logEventForSearchAction()
        },
        onMatchScheduleClick = {
            showSheet = true
            niaAppViewModel.logEventForCalenderAction()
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
    content: @Composable (PaddingValues, Boolean) -> Unit // NavHost injection
) {
    val topLevelDestinations = TopLevelDestination.entries
    val currentTopLevelDestination = appState?.currentTopLevelDestination

    NiaNavigationSuiteScaffold(
        navigationSuiteItems = {
            topLevelDestinations.forEach { destination ->
                val selected = currentDestination.isRouteInHierarchy(destination.baseRoute)

                item(
                    selected = selected,
                    onClick = { onNavigateToTopLevel(destination) },
                    icon = {
                        val iconColor = MaterialTheme.colorScheme.onSurface
                        if (destination.unselectedIcon is ImageVector) {
                            Icon(
                                imageVector = destination.unselectedIcon,
                                contentDescription = stringResource(destination.titleTextId),
                                tint = iconColor
                            )
                        } else {
                            Image(
                                painter = painterResource(destination.unselectedIcon as Int),
                                contentDescription = stringResource(destination.titleTextId),
                                colorFilter = ColorFilter.tint(iconColor)
                            )
                        }
                    },
                    selectedIcon = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val iconColor = MaterialTheme.colorScheme.onSurface
                            if (destination.selectedIcon is ImageVector) {
                                Icon(
                                    imageVector = destination.selectedIcon,
                                    contentDescription = stringResource(destination.titleTextId),
                                    tint = iconColor
                                )
                            } else {
                                Image(
                                    painter = painterResource(destination.selectedIcon as Int),
                                    contentDescription = stringResource(destination.titleTextId),
                                    colorFilter = ColorFilter.tint(iconColor)
                                )
                            }
                        }
                    },
                    label = {
                        val iconColor = MaterialTheme.colorScheme.onSurface
                        Text(
                            stringResource(destination.iconTextId),
                            color = iconColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            fontSize = 11.sp
                        )
                    },
                    modifier = Modifier.testTag("NiaNavItem"),
                )
            }
        },
        modifier = Modifier.fillMaxSize(),
        windowAdaptiveInfo = windowAdaptiveInfo,
    ) {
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
                    val bottomPadding = if (currentTopLevelDestination == TopLevelDestination.MATCHES) 90.dp else 16.dp
                    FloatingActionButton(
                        onClick = onNavigateToNews,
                        modifier = Modifier.padding(bottom = bottomPadding, end = 8.dp),
                        containerColor = MaterialTheme.colorScheme.primary, // Using primary for more visibility
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Newspaper,
                            contentDescription = stringResource(com.football.common.R.string.news),
                            tint = MaterialTheme.colorScheme.onPrimary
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
                val shouldShowTopAppBar = currentTopLevelDestination != null && currentTopLevelDestination != TopLevelDestination.VIDEO

                if (shouldShowTopAppBar) {
                    MyTopAppBarWithNavigation(
                        titleTextId = currentTopLevelDestination!!.titleTextId,
                        onSearch = onSearch,
                        onMatchSchedule = onMatchScheduleClick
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
    }

}

private fun NavDestination?.isRouteInHierarchy(route: KClass<*>) = this?.hierarchy?.any {
    it.hasRoute(route)
} == true

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Home Scaffold (Light Mode)", showBackground = true, device = "id:pixel_7_pro")
@Preview(name = "Home Scaffold (Dark Mode)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true, device = "id:pixel_7_pro")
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

