package com.football.score.app.ads.util

import android.content.Context
import android.util.Log
import com.football.common.Utils.logNonFatalException
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch


object MobileAdsInitialization {

    @JvmStatic
    fun initializeAds(context: Context) {
        val scope = CoroutineScope(Dispatchers.IO + Job())
        scope.launch {
            try {
                MobileAds.initialize(context) {
                    Log.i("MobileAds ","sdk initialized")
                    MobileAds.setAppMuted(true)
                }
                val testDeviceIds: List<String> = mutableListOf("33BE2250B43518CCDA7DE426D04EE231")
                val configuration =
                    RequestConfiguration.Builder().setTestDeviceIds(testDeviceIds).build()
                MobileAds.setRequestConfiguration(configuration)
            } catch (e: Exception) {
                logNonFatalException(e)
            }
        }
    }
}
