package com.football.score

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration.Short
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult.ActionPerformed
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.rememberNavController
import com.football.analytics.AnalyticsHelper
import com.football.common.LocaleHelper
import com.football.common.navigators.HOME
import com.football.common.result.Result
import com.football.data.di.MyEntryPoint
import com.football.data.util.NetworkMonitor
import com.football.data.util.TimeZoneMonitor
import com.football.score.home.navigation.MainNiaNavHost
import com.football.score.home.ui.NiaAppState
import com.football.score.home.ui.rememberNiaAppState
import com.football.score.ui.isSystemInDarkTheme
import com.google.android.play.core.review.ReviewException
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManager
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.perf.trace
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors
import designsystem.component.NiaBackground
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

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
    private val myEntryPoint by lazy {
        EntryPointAccessors.fromApplication(
            this,
            MyEntryPoint::class.java
        )
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase, FootKickApp.myLang))
    }

    fun showInAppReview() {
        try {
            inAppReview?.apply {
                val flow = manager.launchReviewFlow(this@MainActivity, this)
                flow.addOnCompleteListener { _ ->
                    // The flow has finished. The API does not indicate whether the user
                    // reviewed or not, or even whether the review dialog was shown. Thus, no
                    // matter the result, we continue our app flow.
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }


    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)
        appReview()
        var themeSettings by mutableStateOf(
            AppSetting(
                isDarkTheme = true,
                language ="en",
            ),
        )
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    isSystemInDarkTheme(),
                    mainViewModel.userConfig,
                ) { systemDark, uiState ->
                    AppSetting(
                        isDarkTheme = systemDark,
                        language = "en"
                    )
                }
                    .onEach { themeSettings = it }
                    .map { it.isDarkTheme }
                    .distinctUntilChanged()
                    .collect { darkTheme ->
                        trace("niaEdgeToEdge") {
                            enableEdgeToEdge(
                                statusBarStyle = SystemBarStyle.auto(
                                    android.graphics.Color.TRANSPARENT,
                                    android.graphics.Color.TRANSPARENT,
                                ) { darkTheme },
                                navigationBarStyle = SystemBarStyle.auto(
                                    lightScrim,
                                    darkScrim,
                                ) { darkTheme },
                            )
                            // Turn off the decor fitting system windows, which allows us to handle insets,
                            // including IME animations, and go edge-to-edge.
                            // This is the same parameters as the default enableEdgeToEdge call, but we manually
                            // resolve whether or not to show dark theme using uiState, since it can be different
                            // than the configuration's dark theme value based on the user preference.

                        }
                    }
            }
        }
        splashScreen.setKeepOnScreenCondition { mainViewModel.userConfig.value== Result.Loading }

        setContent {
            var currentLanguage by remember { mutableStateOf("") }

            /*LaunchedEffect(Unit) {
                mainViewModel.userConfig.collectLatest { language ->
                    currentLanguage=language
                    Log.e("MoreScreen: ",language )
                    LocaleHelper.setLocale(context = this@MainActivity,language)
                    Log.e("MainActivity: ",items )

                }
            }*/
            val navController = rememberNavController()

            val appState: NiaAppState = rememberNiaAppState(
                networkMonitor = networkMonitor,
                windowSizeClass = calculateWindowSizeClass(this@MainActivity),
                mainNavController = navController
            )
            val snackbarHostState = remember { SnackbarHostState() }

            CompositionLocalProvider(LocalConfiguration provides Configuration().apply {
                this.setLocale(Locale(currentLanguage))
            }) {

                FootballTheme(darkTheme = themeSettings.isDarkTheme, androidTheme = true, language = themeSettings.language) {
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

                            MainNiaNavHost(
                                appState = appState, mainController = navController,
                                onShowSnackbar = { message, action ->
                                    snackbarHostState.showSnackbar(
                                        message = message,
                                        actionLabel = action,
                                        duration = Short,
                                    ) == ActionPerformed
                                },
                                startDestination = HOME,
                            )
                        }
                    }


                }
            }
        }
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
                    if (task.exception is ReviewException){
                        (task.exception as ReviewException).errorCode
                    }
                }
            }
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
        }
    }

}

private val lightScrim = android.graphics.Color.argb(0xe6, 0xFF, 0xFF, 0xFF)

/**
 * The default dark scrim, as defined by androidx and the platform:
 * https://cs.android.com/androidx/platform/frameworks/support/+/androidx-main:activity/activity/src/main/java/androidx/activity/EdgeToEdge.kt;l=40-44;drc=27e7d52e8604a080133e8b842db10c89b4482598
 */
private val darkScrim = android.graphics.Color.argb(0x80, 0x1b, 0x1b, 0x1b)