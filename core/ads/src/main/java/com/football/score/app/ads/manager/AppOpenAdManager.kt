package com.football.score.app.ads.manager

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.football.score.app.ads.util.AdConfig

object AppOpenAdManager {

    private var appOpenAd: AppOpenAd? = null
    private var isShowingAd = false

    private var isDebug = AdConfig.isDebug

    fun loadAd(context: Context,isDebuggable: Boolean = AdConfig.isDebug,) {
        if (appOpenAd != null) return
        this.isDebug=isDebuggable
        val adRequest = AdRequest.Builder().build()
        AppOpenAd.load(
            context,
            if (isDebug) "ca-app-pub-3940256099942544/9257395921" else "ca-app-pub-1480118359142929/1249503454", // Replace with real ad ID
            adRequest,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad

                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    appOpenAd = null
                }
            }
        )
    }

    fun showAdIfAvailable(activity: Activity) {
        if (appOpenAd != null && !isShowingAd) {
            isShowingAd = true
            appOpenAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    appOpenAd = null
                    isShowingAd = false
                    loadAd(activity,isDebug) // Load next ad
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    isShowingAd = false
                    appOpenAd = null
                }

                override fun onAdShowedFullScreenContent() {
                    isShowingAd = true
                }
            }
            appOpenAd?.show(activity)
        } else {
            loadAd(activity,isDebug) // Preload again
        }
    }
}
