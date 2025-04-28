package com.football.score.app

import android.annotation.SuppressLint
import android.app.Activity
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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.metrics.performance.JankStats
import com.football.analytics.AnalyticsHelper
import com.football.analytics.LocalAnalyticsHelper
import com.football.common.LocaleHelper
import com.football.common.extensions.recordException
import com.football.common.navigators.HOME
import com.football.common.navigators.WELCOME
import com.football.data.util.NetworkMonitor
import com.football.data.util.TimeZoneMonitor
import com.football.model.AppSetting
import com.football.score.app.ui.isSystemInDarkTheme
import com.football.score.home.navigation.MainNiaNavHost
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.review.ReviewException
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManager
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.perf.trace
import dagger.hilt.android.AndroidEntryPoint
import designsystem.component.NiaBackground
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import androidx.core.net.toUri
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener

@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    @Inject
    lateinit var networkMonitor: NetworkMonitor

    @Inject
    lateinit var timeZoneMonitor: TimeZoneMonitor

    @Inject
    lateinit var analyticsHelper: AnalyticsHelper

    val mainViewModel: MainViewModel by viewModels()

    lateinit var manager: ReviewManager
    private var inAppReview: ReviewInfo? = null

    @Inject
    lateinit var lazyStats: dagger.Lazy<JankStats>

    private val appUpdateManager by lazy { AppUpdateManagerFactory.create(this) }

    private var isOnboardingDone: Boolean?=null
    private val deepLinkUri = mutableStateOf<Uri?>(null)


    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase, Format11App.myLang))
    }

    fun showInAppReview() {
        try {
            inAppReview?.apply {
                val flow = manager.launchReviewFlow(this@MainActivity, this)
                flow.addOnCompleteListener { _ ->
                    mainViewModel.inAppReviewShown()
                    // The flow has finished. The API does not indicate whether the user
                    // reviewed or not, or even whether the review dialog was shown. Thus, no
                    // matter the result, we continue our app flow.
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    override fun onNewIntent(intent: Intent) {
        handleDeepLink(intent) // If activity already running
        super.onNewIntent(intent)

    }

    private fun handleDeepLink(intent: Intent) {
        val deepLink = intent.extras?.getString("deeplink") // from FCM data payload
        if (!deepLink.isNullOrEmpty()) {
            // Now route this to your NavController or handle manually
            Timber.d("DeepLink:  Handling: $deepLink")
            // If using Jetpack Compose Navigation
            deepLinkUri.value = deepLink.toUri()
            // Send it to your Navigation graph if you support deep links
        }
    }
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        handleDeepLink(intent)

        var themeSettings by mutableStateOf(
            AppSetting(
                isDarkTheme = resources.configuration.isSystemInDarkTheme,
                language = "en",
            ),
        )
        trackReferralEvents()
        lifecycleScope.launch {
            mainViewModel.inAppUpdateConfig.collectLatest {
                it?.let { appUpdateConfig ->
                    Timber.d("InAppUpdate: Init")
                    appUpdateConfig.apply {
                        try {
                            val packageInfo =
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    packageManager.getPackageInfo(
                                        packageName, PackageManager.PackageInfoFlags.of(0)
                                    )
                                } else {
                                    @Suppress("DEPRECATION") packageManager.getPackageInfo(
                                        packageName,
                                        0
                                    )
                                }

                            val currentVersion =
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                    packageInfo.longVersionCode
                                } else {
                                    @Suppress("DEPRECATION") packageInfo.versionCode.toLong()
                                }

                            if (inAppUpdateEnable) {
                                if ((updateType == "IMMEDIATE" && currentVersion < targetForcedVersion) || (updateType == "FLEXIBLE" && currentVersion < targetFlexibleVersion)) {
                                    Timber.d("InAppUpdate: Starting UpdateFlow")
                                    startUpdateFlow(updateType)
                                }
                            }
                        } catch (e: Exception) {
                            // Log or report exception properly
                            e.recordException()
                            // FirebaseCrashlytics.getInstance().recordException(e) // Uncomment if using Firebase
                        }

                    }
                }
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
                                lightScrim,
                                darkScrim,
                            ) { darkTheme.isDarkTheme },
                        )
                    }
                }
            }

        }

        splashScreen.setKeepOnScreenCondition { mainViewModel.userConfig.value.shouldKeepSplashScreen() }

        setContent {

            val snackbarHostState = remember { SnackbarHostState() }
            val hasUsedFor7Days by mainViewModel.hasUsedFor7Days.collectAsState()
            LaunchedEffect(Unit) {
                mainViewModel.saveInstallTime() // ✅ Ensure install time is saved once
            }
            if (hasUsedFor7Days) {
                appReview()
            }
            val inAppUpdateCompleted by mainViewModel.appUpdateComplete.collectAsState()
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
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                                            // 🔁 User clicked on "Restart" action
                                            // Handle your restart logic here
                                            appUpdateManager.completeUpdate()
                                        }
                                    }
                                }
                            }
                            if (isOnboardingDone!=null){
                                MainNiaNavHost(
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
                                    startDestination = if (isOnboardingDone==true) HOME else WELCOME,
                                    deeplinkUri = deepLinkUri.value
                                    //startDestination = HOME
                                )
                            }
                        }
                    }


                }
            }
        }
    }

    private fun trackReferralEvents() {
        try {
            val referrerClient = InstallReferrerClient.newBuilder(this).build()
            referrerClient.startConnection(object : InstallReferrerStateListener {
                override fun onInstallReferrerSetupFinished(responseCode: Int) {
                    when (responseCode) {
                        InstallReferrerClient.InstallReferrerResponse.OK -> {
                            val response = referrerClient.installReferrer
                            val referrerUrl = response.installReferrer

                            // Now send to Firebase
                            logInstallReferrerToFirebase(referrerUrl)
                        }
                        else -> {
                            // Failed to get referrer
                        }
                    }
                }

                override fun onInstallReferrerServiceDisconnected() {
                    // Handle if needed
                }
            })
        } catch (e: Exception) {
            e.recordException()
        }
    }

    private fun logInstallReferrerToFirebase(referrerUrl: String) {

        mainViewModel.logEventForReferral(referrerUrl)
    }
    override fun onResume() {
        super.onResume()
        lazyStats.get().isTrackingEnabled = true
    }

    override fun onPause() {
        super.onPause()
        lazyStats.get().isTrackingEnabled = false
    }

    private fun appReview() {
        try {
            manager = ReviewManagerFactory.create(this)
            val request = manager.requestReviewFlow()
            request.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // We got the ReviewInfo object
                    inAppReview = task.result
                    showInAppReview()
                } else {
                    // There was some problem, log or handle the error code.
                    if (task.exception is ReviewException) {
                        (task.exception as ReviewException).errorCode
                    }
                }
            }
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
        }
    }

    private fun startUpdateFlow(updateType: String) {
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        try {
            Timber.d("InAppUpdate: startUpdateFlow")
            appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
                Timber.d("InAppUpdate: ${appUpdateInfo.updateAvailability()}")

                if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                    Timber.d("InAppUpdate: UPDATE_AVAILABLE")
                    Timber.d("InAppUpdate: $updateType")

                    val installType = when (updateType) {
                        "IMMEDIATE" -> AppUpdateType.IMMEDIATE
                        else -> AppUpdateType.FLEXIBLE
                    }
                    val listener = InstallStateUpdatedListener { state ->
                        // (Optional) Provide a download progress bar.
                        if (state.installStatus() == InstallStatus.DOWNLOADING) {
                            val bytesDownloaded = state.bytesDownloaded()
                            val totalBytesToDownload = state.totalBytesToDownload()
                            // Show update progress bar.
                        }
                        if (state.installStatus() == InstallStatus.DOWNLOADED) {
                            // After the update is downloaded, show a notification
                            // and request user confirmation to restart the app.
                            mainViewModel.showAppUpdateCompleted()
                        }
                        // Log state or install the update.
                    }
                    appUpdateManager.registerListener(listener)

                    appUpdateManager.startUpdateFlowForResult(
                        // Pass the intent that is returned by 'getAppUpdateInfo()'.
                        appUpdateInfo,
                        // an activity result launcher registered via registerForActivityResult
                        intentSenderLauncher,
                        // Or pass 'AppUpdateType.FLEXIBLE' to newBuilder() for
                        // flexible updates.
                        AppUpdateOptions.newBuilder(installType).build()
                    )
                }
            }
            appUpdateInfoTask.addOnFailureListener {
                Timber.d("InAppUpdate: Failure: ${it.localizedMessage}")
            }


        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private val intentSenderLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                // Handle success
                val data = result.data
                Timber.d("InAppUpdate:${data?.extras}")

                // Process returned data if needed
            } else {
                Timber.d("InAppUpdate: ${result.resultCode}")

                // Handle failure or cancellation
            }
        }
}


private val lightScrim = android.graphics.Color.argb(0xe6, 0xFF, 0xFF, 0xFF)

/**
 * The default dark scrim, as defined by androidx and the platform:
 * https://cs.android.com/androidx/platform/frameworks/support/+/androidx-main:activity/activity/src/main/java/androidx/activity/EdgeToEdge.kt;l=40-44;drc=27e7d52e8604a080133e8b842db10c89b4482598
 */
private val darkScrim = android.graphics.Color.argb(0x80, 0x1b, 0x1b, 0x1b)