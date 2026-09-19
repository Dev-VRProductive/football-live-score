package com.football.score.app.ads.manager

import android.app.Activity
import android.content.Context
import com.football.score.app.ads.util.AdConfig
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAd
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError

object AppOpenAdManager {

    private var appOpenAd: AppOpenAd? = null
    private var isShowingAd = false

    private var isDebug = AdConfig.isDebug

    fun loadAd(context: Context, isDebuggable: Boolean = AdConfig.isDebug) {
        if (appOpenAd != null) return
        this.isDebug = isDebuggable
        val adUnitId =
            if (isDebug) "ca-app-pub-3940256099942544/9257395921" else "ca-app-pub-1480118359142929/1249503454"
        val adRequest = AdRequest.Builder(adUnitId).build()
        AppOpenAd.load(
            adRequest,
            object : AdLoadCallback<AppOpenAd> {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    appOpenAd = null
                }
            }
        )
    }

    fun showAdIfAvailable(activity: Activity) {
        if (appOpenAd != null && !isShowingAd) {
            isShowingAd = true
            appOpenAd?.adEventCallback = object : AppOpenAdEventCallback {
                override fun onAdDismissedFullScreenContent() {
                    appOpenAd = null
                    isShowingAd = false
                    loadAd(activity, isDebug)
                }

                override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {
                    isShowingAd = false
                    appOpenAd = null
                }

                override fun onAdShowedFullScreenContent() {
                    isShowingAd = true
                }
            }
            appOpenAd?.show(activity)
        } else {
            loadAd(activity, isDebug)
        }
    }
}
