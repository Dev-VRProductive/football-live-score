package com.football.score.ads.appStartup

import android.content.Context
import android.util.Log
import androidx.startup.Initializer
import com.football.score.ads.util.MobileAdsInitialization

class MobileAdInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        Log.d("AppStartup:"," MobileAdInitializer Initialized")
        MobileAdsInitialization.initializeAds(context)
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return emptyList()
    }
}