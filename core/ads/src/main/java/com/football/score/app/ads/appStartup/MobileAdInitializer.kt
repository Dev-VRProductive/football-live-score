package com.football.score.app.ads.appStartup

import android.content.Context
import androidx.startup.Initializer
import com.facebook.ads.AudienceNetworkAds
import com.football.score.app.ads.util.MobileAdsInitialization
import timber.log.Timber

class MobileAdInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        Timber.d("AppStartup: MobileAdInitializer Initialized")
        MobileAdsInitialization.initializeAds(context)
        MobileAdsInitialization.initializeUnityAds(context)
        AudienceNetworkAds.initialize(context)

    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return emptyList()
    }
}