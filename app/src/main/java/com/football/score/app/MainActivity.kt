package com.football.score.app

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarDuration.Short
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarResult.ActionPerformed
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.metrics.performance.JankStats
import com.football.analytics.AnalyticsHelper
import com.football.analytics.LocalAnalyticsHelper
import com.football.common.LocaleHelper
import com.football.common.navigators.HOME
import com.football.common.navigators.WELCOME
import com.football.data.util.NetworkMonitor
import com.football.data.util.TimeZoneMonitor
import com.football.model.AppSetting
import com.football.score.app.ads.manager.InterstitialAdManager
import com.football.score.app.ads.util.AdConfig
import com.football.score.app.navigation.MainNiaNavHost
import com.football.score.app.referral.ReferralTracker
import com.football.score.app.review.InAppReviewCoordinator
import com.football.score.app.ui.isSystemInDarkTheme
import com.football.score.app.update.InAppUpdateCoordinator
import com.football.score.app.widget.WidgetPinRequester
import com.google.firebase.perf.trace
import dagger.hilt.android.AndroidEntryPoint
import designsystem.component.NiaBackground
import designsystem.theme.FootballTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * The app's single Activity: navigation shell, theming, deep links and Compose content.
 *
 * Everything else this class used to own directly — in-app review, in-app update, install
 * referral tracking, and widget-pin handling — has been extracted into their own coordinators
 * below (see their KDoc for why each is independently testable now).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var networkMonitor: NetworkMonitor

    @Inject
    lateinit var timeZoneMonitor: TimeZoneMonitor

    @Inject
    lateinit var analyticsHelper: AnalyticsHelper

    @Inject
    lateinit var reviewPromptManager: com.football.score.app.review.ReviewPromptManager

    val mainViewModel: MainViewModel by viewModels()

    @Inject
    lateinit var lazyStats: dagger.Lazy<JankStats>

    private var isOnboardingDone: Boolean? = null
    private val deepLinkUri = mutableStateOf<Uri?>(null)

    // Constructed as properties (not lazily in onCreate) so any ActivityResult launcher they own
    // is registered before this Activity reaches STARTED, per the Activity Result API contract.
    private val inAppReview = InAppReviewCoordinator(this) { mainViewModel.inAppReviewShown() }
    private val inAppUpdate =
        InAppUpdateCoordinator(this) { mainViewModel.showAppUpdateCompleted() }
    private val widgetPinRequester = WidgetPinRequester(this) { widgetType, matchId ->
        mainViewModel.logEventForAppWidgetSelected(widgetType, matchId)
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase, Format11App.myLang))
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLink(intent) // If activity already running
    }

    private fun handleDeepLink(intent: Intent) {
        val notificationType = intent.extras?.getString("notification_type")
        val fixtureId = intent.extras?.getString("fixture_id")
        if (!notificationType.isNullOrEmpty() || !fixtureId.isNullOrEmpty()) {
            mainViewModel.trackPushNotificationTapped(
                notificationType = notificationType ?: "general",
                fixtureId = fixtureId ?: "",
                alertType = intent.extras?.getString("alert_kind") ?: "unknown"
            )
        }
        val deepLink = intent.extras?.getString("deeplink") // from FCM data payload
        if (!deepLink.isNullOrEmpty()) {
            Timber.d("DeepLink:  Handling: $deepLink")
            deepLinkUri.value = deepLink.toUri()
        } else {
            Timber.d("DeepLink:  Handling: ${intent.data}")
            deepLinkUri.value = intent.data
        }
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        val isDarkTheme = resources.configuration.isSystemInDarkTheme
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ) { isDarkTheme },
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ) { isDarkTheme },
        )
        handleDeepLink(intent)
        ReferralTracker(this) { referrerUrl -> mainViewModel.logEventForReferral(referrerUrl) }.track()

        var themeSettings by mutableStateOf(
            AppSetting(
                isDarkTheme = resources.configuration.isSystemInDarkTheme,
                language = "en",
            ),
        )

        lifecycleScope.launch {
            mainViewModel.inAppUpdateConfig.collectLatest { config ->
                config?.let { appUpdateConfig ->
                    val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        packageManager.getPackageInfo(
                            packageName,
                            PackageManager.PackageInfoFlags.of(0)
                        )
                    } else {
                        @Suppress("DEPRECATION") packageManager.getPackageInfo(packageName, 0)
                    }
                    val currentVersion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        packageInfo.longVersionCode
                    } else {
                        @Suppress("DEPRECATION") packageInfo.versionCode.toLong()
                    }
                    inAppUpdate.maybeStartUpdate(appUpdateConfig, currentVersion)
                }
            }
        }

        lifecycleScope.launch {
            reviewPromptManager.reviewEvents.collectLatest {
                inAppReview.requestReview()
            }
        }
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    isSystemInDarkTheme(),
                    mainViewModel.userConfig,
                ) { systemDark, uiState ->
                    isOnboardingDone = uiState.isOnboardingDone
                    AppSetting(
                        isDarkTheme = mainViewModel.isDarkMode(
                            systemDark, uiState.appTheme(uiState.appTheme)
                        ), language = uiState.appLanguage
                    )
                }.onEach {
                    themeSettings = it
                }.distinctUntilChanged().collect { darkTheme ->
                    trace("niaEdgeToEdge") {
                        enableEdgeToEdge(
                            statusBarStyle = SystemBarStyle.auto(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                            ) { darkTheme.isDarkTheme },
                            navigationBarStyle = SystemBarStyle.auto(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                            ) { darkTheme.isDarkTheme },
                        )
                    }
                }
            }
        }

        // DataStore's config read finishes in well under the splash icon's 500ms pop-in
        // animation (see ic_splash_animated.xml / windowSplashScreenAnimationDuration in
        // themes.xml), so gating purely on userConfig dismissed the splash mid-animation on
        // most devices — the "pop" was cut short before it visibly played. Holding the splash
        // for a fixed minimum on top of the real loading condition gives the animation room to
        // actually finish, regardless of how fast the underlying data load is.
        var minSplashTimeElapsed by mutableStateOf(false)
        lifecycleScope.launch {
            delay(700)
            minSplashTimeElapsed = true
        }
        splashScreen.setKeepOnScreenCondition {
            mainViewModel.userConfig.value.shouldKeepSplashScreen() || !minSplashTimeElapsed
        }

        setContent {

            LaunchedEffect(Unit) {
                mainViewModel.getInterstitialAdUnit().collectLatest {
                    if (it != null) {
                        InterstitialAdManager.configurePacing(it.secondaryValue)
                        InterstitialAdManager.loadAd(
                            this@MainActivity,
                            AdConfig.isDebug,
                            it.adUnit
                        )
                    }
                }
            }

            val snackbarHostState = remember { SnackbarHostState() }
            val hasUsedFor7Days by mainViewModel.hasUsedFor7Days.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) {
                mainViewModel.saveInstallTime()
            }
            if (hasUsedFor7Days) {
                inAppReview.requestReview()
            }
            val inAppUpdateCompleted by mainViewModel.appUpdateComplete.collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()

            CompositionLocalProvider(
                LocalAnalyticsHelper provides analyticsHelper,
            ) {

                FootballTheme(
                    darkTheme = themeSettings.isDarkTheme,
                    androidTheme = true,
                    language = themeSettings.language
                ) {
                    NiaBackground(Modifier.fillMaxSize()) {

                        Scaffold(
                            modifier = Modifier.semantics {
                                testTagsAsResourceId = true
                            },
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.onBackground,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0)
                        ) { padding0 ->
                            LaunchedEffect(inAppUpdateCompleted) {
                                if (inAppUpdateCompleted) {
                                    scope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "App updated successfully",
                                            actionLabel = "Restart",
                                            duration = SnackbarDuration.Indefinite // Non-dismissable
                                        )

                                        if (result == SnackbarResult.ActionPerformed) {
                                            inAppUpdate.completeUpdate()
                                        }
                                    }
                                }
                            }
                            if (isOnboardingDone != null) {
                                MainNiaNavHost(
                                    modifier = Modifier
                                        .padding(padding0)
                                        .fillMaxSize(),
                                    isDarkMode = themeSettings.isDarkTheme,
                                    networkMonitor = networkMonitor,
                                    windowSizeClass = calculateWindowSizeClass(this@MainActivity),
                                    onShowSnackbar = { message, action ->
                                        snackbarHostState.showSnackbar(
                                            message = message,
                                            actionLabel = action,
                                            duration = Short,
                                        ) == ActionPerformed
                                    },
                                    startDestination = if (isOnboardingDone == true) HOME else WELCOME,
                                    deeplinkUri = deepLinkUri.value
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lazyStats.get().isTrackingEnabled = true
    }

    override fun onPause() {
        super.onPause()
        lazyStats.get().isTrackingEnabled = false
    }
}
