package com.football.score.home.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration.Indefinite
import androidx.compose.material3.SnackbarDuration.Short
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult.ActionPerformed
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import com.football.common.extensions.navigateToSearch
import com.football.data.util.NetworkMonitor
import com.football.score.home.navigation.NiaNavHost
import com.football.score.home.navigation.TopLevelDestination
import com.football.score.matches.ui.list.MatchViewModel
import designsystem.component.MyTopAppBarWithNavigation
import designsystem.component.NiaBackground
import designsystem.component.NiaNavigationBar
import designsystem.component.NiaNavigationSuiteScaffold
import designsystem.theme.FootballTheme
import kotlin.reflect.KClass

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalComposeUiApi::class,
)
@Composable
fun NiaApp(
    windowAdaptiveInfo: WindowAdaptiveInfo = currentWindowAdaptiveInfo(),
    appState: NiaAppState
) {

    val currentDestination = appState.currentDestination

    val snackbarHostState = remember { SnackbarHostState() }

    NiaNavigationSuiteScaffold(
        navigationSuiteItems = {
            appState.topLevelDestinations.forEach { destination ->
                val selected = currentDestination
                    .isRouteInHierarchy(destination.baseRoute)
                item(
                    selected = selected,
                    onClick = { appState.navigateToTopLevelDestination(destination) },
                    icon = {
                        val iconColor =
                            if (isSystemInDarkTheme()) Color.White else Color(0xFF1A1C1A)
                        if (destination.unselectedIcon is ImageVector) {


                            Icon(
                                imageVector = destination.unselectedIcon,
                                contentDescription = null,
                                tint = iconColor

                            )
                        } else {
                            Image(
                                painter = painterResource(destination.unselectedIcon as Int),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(iconColor)

                            )
                        }
                    },
                    selectedIcon = {
                        if (destination.selectedIcon is ImageVector) {

                            Icon(
                                imageVector = destination.selectedIcon,
                                contentDescription = null,

                                )
                        } else {
                            Image(
                                painter = painterResource(destination.selectedIcon as Int),
                                contentDescription = null,
                            )
                        }
                    },
                    label = { Text(stringResource(destination.iconTextId)) },
                    modifier =
                        Modifier
                            .testTag("NiaNavItem"),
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
                    MyTopAppBarWithNavigation(
                        destination.titleTextId,
                        isLive = false,
                        onSearch = {
                            appState.navController.navigateToSearch("Leagues")
                        },
                        live = {

                            // matchViewModel.toggleLive()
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
                    NiaNavHost(
                        appState = appState,
                        onShowSnackbar = { message, action ->
                            snackbarHostState.showSnackbar(
                                message = message,
                                actionLabel = action,
                                duration = Short,
                            ) == ActionPerformed
                        },
                    )
                }

                // TODO: We may want to add padding or spacer when the snackbar is shown so that
                //  content doesn't display behind it.
            }
        }
    }
}


@Composable
private fun NiaBottomBar(
    destinations: List<TopLevelDestination>,
    onNavigateToDestination: (TopLevelDestination) -> Unit,
    currentDestination: NavDestination?,
    modifier: Modifier = Modifier,
) {
    NiaNavigationBar(
        modifier = modifier,
    ) {
        destinations.forEach { destination ->
/*
            val selected = currentDestination.isTopLevelDestinationInHierarchy(destination) == true
            Log.e( "NiaBottomBar: ","$selected ${destination.name}" )
            NiaNavigationBarItem(
                selected = selected,
                onClick = { onNavigateToDestination(destination) },
                icon = { UnselectedIcon(destination = destination) },
                selectedIcon = { SelectedIcon(destination = destination) },
                label = { Text(stringResource(destination.iconTextId)) },
                modifier = Modifier,
            )*/
        }

    }
}

/*@Composable
private fun UnselectedIcon(destination: TopLevelDestination) {
    val iconColor = if (isSystemInDarkTheme()) Color.White else Color(0xFF1A1C1A)
    if (destination.unselectedIcon is Int) {
        Image(
            painter = painterResource(id = destination.unselectedIcon),
            contentDescription = stringResource(destination.actionString),
            colorFilter = ColorFilter.tint(iconColor)
        )
    } else {
        Icon(
            destination.unselectedIcon as ImageVector,
            contentDescription = stringResource(destination.actionString),
            tint = iconColor
        )
    }
}

@Composable
private fun SelectedIcon(destination: TopLevelDestination) {
    if (destination.selectedIcon is Int) {
        Image(
            painter = painterResource(id = destination.selectedIcon),
            contentDescription = stringResource(destination.actionString),
            colorFilter = ColorFilter.tint(Color.White)
        )
    } else {
        Icon(
            destination.selectedIcon as ImageVector,
            contentDescription = stringResource(destination.actionString),
            tint = Color.White
        )
    }
}*/


private fun Modifier.notificationDot(): Modifier =
    composed {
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

private fun NavDestination?.isRouteInHierarchy(route: KClass<*>) =
    this?.hierarchy?.any {
        it.hasRoute(route)
    } ?: false

private fun NavDestination?.isTopLevelDestinationInHierarchy(destination: TopLevelDestination): Boolean? =
    this?.hierarchy?.any {
        it.route?.contains(destination.name, true) == true
    }
