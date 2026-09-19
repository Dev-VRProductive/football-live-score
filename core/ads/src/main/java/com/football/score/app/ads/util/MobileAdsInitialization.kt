package com.football.score.app.ads.util

import android.content.Context
import com.football.common.Utils.logNonFatalException
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.common.RequestConfiguration
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.UnityAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean

object MobileAdsInitialization {

    private val isUnityInitialized = AtomicBoolean(false)

    fun isUnityAdsReady(): Boolean = isUnityInitialized.get()

    @JvmStatic
    fun initializeAds(context: Context) {
        val scope = CoroutineScope(Dispatchers.IO + Job())
        scope.launch {
            try {
                val requestConfiguration = RequestConfiguration.Builder().build()
                val initConfig =
                    InitializationConfig.Builder("ca-app-pub-3940256099942544~3347511713")
                        .setRequestConfiguration(requestConfiguration)
                        .build()
                MobileAds.initialize(context, initConfig) {
                    Timber.tag("MobileAds").d("SDK initialized")
                }
            } catch (e: Exception) {
                logNonFatalException(e)
            }
        }
    }

    @JvmStatic
    fun initializeUnityAds(context: Context) {
        if (isUnityInitialized.get()) return

        val scope = CoroutineScope(Dispatchers.IO + Job())
        scope.launch {
            try {
                // Enable debug mode for more detailed logs in logcat


                Timber.tag("UnityAds")
                    .d("Initializing with Game ID: 5841025, TestMode: ${AdConfig.isDebug}")

                UnityAds.initialize(
                    context,
                    "5841025",
                    AdConfig.isDebug,
                    object : IUnityAdsInitializationListener {
                        override fun onInitializationComplete() {
                            isUnityInitialized.set(true)
                            Timber.tag("UnityAds").d("Initialization Complete")
                        }

                        override fun onInitializationFailed(
                            error: UnityAds.UnityAdsInitializationError,
                            message: String
                        ) {
                            isUnityInitialized.set(false)
                            Timber.tag("UnityAds")
                                .e("Initialization Failed: [%s] %s", error, message)
                        }
                    })
            } catch (e: Exception) {
                logNonFatalException(e)
            }
        }
    }
}
