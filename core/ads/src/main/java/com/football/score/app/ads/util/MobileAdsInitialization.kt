package com.football.score.app.ads.util

import android.content.Context
import com.football.common.Utils.logNonFatalException
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.unity3d.ads.UnityAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import timber.log.Timber


object MobileAdsInitialization {

    @JvmStatic
    fun initializeAds(context: Context) {
        val scope = CoroutineScope(Dispatchers.IO + Job())
        scope.launch {
            try {
                MobileAds.initialize(context) {
                    Timber.tag("MobileAds ").e( "sdk initialized")
                    MobileAds.setAppMuted(true)
                }
                val configuration = RequestConfiguration.Builder()
                    .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                    .build()
                MobileAds.setRequestConfiguration(configuration)
            } catch (e: Exception) {
                logNonFatalException(e)
            }
        }
    }

    @JvmStatic
    fun initializeUnityAds(context: Context) {
        val scope = CoroutineScope(Dispatchers.IO + Job())
        scope.launch {
            try {
                UnityAds.initialize(context, "5841025", false)

            } catch (e: Exception) {
                logNonFatalException(e)
            }
        }
    }
}
