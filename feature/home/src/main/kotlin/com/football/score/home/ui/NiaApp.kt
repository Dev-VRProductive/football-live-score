package com.football.score.home.ui

import android.app.Activity
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.football.common.extensions.navigateToSearch
import com.football.common.extensions.toStringOrEmpty
import com.football.data.util.NetworkMonitor
import com.football.network.BuildConfig
import com.football.score.app.ads.ui.AdmobBanner
import com.football.score.app.ads.ui.BannerAdWithFallback
import com.football.score.home.navigation.NiaNavHost
import designsystem.component.DatePickerBottomSheet
import designsystem.component.MyTopAppBarWithNavigation
import designsystem.component.NiaNavigationSuiteScaffold
import kotlinx.coroutines.flow.collectLatest
import kotlin.reflect.KClass


@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalComposeUiApi::class,
)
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
    var lastClickTime by rememberSaveable { mutableStateOf(0L) }

    var showSheet by remember { mutableStateOf(false) }
    var matchDateChange by remember { mutableStateOf("") }
    var currentMatch by remember { mutableStateOf("") }
    var adUnit by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        niaAppViewModel.getHomeAdUnit().collectLatest {
            if (it != null) {
                adUnit = it.adUnit.toStringOrEmpty()
            }
        }
    }
    NiaNavigationSuiteScaffold(
        navigationSuiteItems = {
            appState.topLevelDestinations.forEach { destination ->
                val selected = currentDestination.isRouteInHierarchy(destination.baseRoute)

                item(
                    selected = selected,
                    onClick = {
                        val currentTime = System.currentTimeMillis()
                        // Check for double tap within 500ms
                        if (currentTime - lastClickTime < 500) {
                            appState.popupBackStack(destination)
                        } else {
                            appState.navigateToTopLevelDestination(destination)

                        }
                        lastClickTime = currentTime
                    },
                    icon = {
                        val iconColor = if (isDarkMode) Color.White else Color(0xFF1A1C1A)
                        if (destination.unselectedIcon is ImageVector) {


                            Icon(
                                imageVector = destination.unselectedIcon,
                                contentDescription = "Item",
                                tint = iconColor

                            )
                        } else {
                            Image(
                                painter = painterResource(destination.unselectedIcon as Int),
                                contentDescription = "Item",
                                colorFilter = ColorFilter.tint(iconColor)

                            )

                        }
                    },
                    selectedIcon = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val iconColor = if (isDarkMode) Color.White else Color(0xFF1A1C1A)
                            HorizontalDivider(
                                thickness = 3.dp,
                                modifier = Modifier
                                    .width(40.dp)
                                    .offset(y = (-12).dp),
                                color = iconColor
                            )
                            if (destination.selectedIcon is ImageVector) {
                                Icon(
                                    imageVector = destination.selectedIcon,
                                    contentDescription = "Item",
                                    tint = iconColor
                                )
                            } else {
                                Image(
                                    painter = painterResource(destination.selectedIcon as Int),
                                    contentDescription = "Item",
                                    colorFilter = ColorFilter.tint(iconColor)
                                )

                            }
                        }
                    },
                    label = {

                        val iconColor = if (isDarkMode) Color.White else Color(0xFF1A1C1A)
                        Text(
                            stringResource(destination.iconTextId),
                            color = iconColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("NiaNavItem"),
                )
            }
        },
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
                val destination = appState.currentTopLevelDestination
                var shouldShowTopAppBar = false

                if (destination != null) {
                    shouldShowTopAppBar = true
                    MyTopAppBarWithNavigation(titleTextId = destination.titleTextId, onSearch = {
                        navController.navigateToSearch(it, currentMatch)
                        niaAppViewModel.logEventForSearchAction()
                    }, onMatchSchedule = {
                        showSheet = true
                        niaAppViewModel.logEventForCalenderAction()
                    })
                }

                Box(
                    // Workaround for https://issuetracker.google.com/338478720
                    modifier = Modifier.consumeWindowInsets(
                        if (shouldShowTopAppBar) {
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Top)
                        } else {
                            WindowInsets(0, 0, 0, 0)
                        },
                    ),
                ) {
                    if (showSheet) {
                        DatePickerBottomSheet(onDismiss = {
                            showSheet = false
                        }, matchDate = {
                            matchDateChange = it.toStringOrEmpty()
                        })
                    }
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.TopCenter
                        ) {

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
                                currentMatchDate = {
                                    currentMatch = it
                                }, uri = deeplink)
                        }
                        if (destination != null && adUnit.isNotEmpty()) {
                            val context= LocalContext.current
                            BannerAdWithFallback(
                                activity = context as Activity,
                                modifier = Modifier
                                    .fillMaxWidth(),
                                unityAdUnitId = "Banner_Android",
                                isDebug = BuildConfig.DEBUG,
                                admobAdUnitId= adUnit
                            )
                        }
                    }
                }
            }
        }
    }


}


private fun Modifier.notificationDot(): Modifier = composed {
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    drawWithContent {
        drawContent()
        drawCircle(
            tertiaryColor,
            radius = 5.dp.toPx(),
            // This is based on the dimensions of the NavigationBar's "indicator pill";
            // however, its parameters are private, so we must depend on them implicitly
            // (NavigationBarTokens.ActiveIndicatorWidth = 64.dp)
            center = center + Offset(
                64.dp.toPx() * .45f,
                32.dp.toPx() * -.45f - 6.dp.toPx(),
            ),
        )
    }
}

private fun NavDestination?.isRouteInHierarchy(route: KClass<*>) = this?.hierarchy?.any {
    it.hasRoute(route)
} == true

