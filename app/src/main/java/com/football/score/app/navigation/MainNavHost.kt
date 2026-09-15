package com.football.score.app.navigation

import android.net.Uri
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.football.common.extensions.navigateToWebPage
import com.football.common.extensions.onBack
import com.football.common.navigators.HOME
import com.football.common.navigators.WELCOME
import com.football.data.util.NetworkMonitor
import com.football.score.app.ui.NiaApp
import com.football.score.home.navigation.navigateToHome
import com.football.score.home.navigation.navigateToOnboarding
import com.football.score.home.navigation.onBoardingScreen
import com.football.score.home.navigation.onWelcomeScreen
import com.football.score.more.navigation.webScreen
import com.football.score.news.navigation.newsDetailScreen
import com.football.score.video.navigation.videoDetailScreen


@Composable
fun MainNiaNavHost(
    isDarkMode: Boolean,
    onShowSnackbar: suspend (String, String?) -> Boolean,
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass,
    networkMonitor: NetworkMonitor,
    startDestination: String = WELCOME,
    deeplinkUri: Uri? = null, // <-- add this
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {

        composable(HOME) {
            NiaApp(
                isDarkMode = isDarkMode,
                windowSizeClass,
                networkMonitor,
                mainNavController = navController,
                deeplink = deeplinkUri
            )
        }
        onBoardingScreen(navController::navigateToHome)
        onWelcomeScreen(navController::navigateToOnboarding, navController::navigateToWebPage)
        webScreen(onBack = navController::onBack)
        newsDetailScreen(onBack = navController::onBack)
        videoDetailScreen(onBack = navController::onBack)
    }
}