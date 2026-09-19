package com.football.score.app.ads.manager

import android.app.Activity
import android.content.Context
import com.football.common.extensions.toStringOrEmpty
import com.football.score.app.ads.util.AdConfig
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import timber.log.Timber

object InterstitialAdManager {
    private var interstitialAd: InterstitialAd? = null
    private var displayCounter = 0
    private const val DISPLAY_THRESHOLD = 7 // show ad every 7 navigations
    private var adUnit: String? = null
    private var isDebug = AdConfig.isDebug
    fun loadAd(context: Context, isDebuggable: Boolean = AdConfig.isDebug, adUnit: String?) {
        this.adUnit = adUnit
        isDebug = isDebuggable
        val effectiveAdUnitId =
            if (isDebug) "ca-app-pub-3940256099942544/1033173712" else adUnit.toStringOrEmpty()
        val adRequest = AdRequest.Builder(effectiveAdUnitId).build()
        InterstitialAd.load(
            adRequest,
            object : AdLoadCallback<InterstitialAd> {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    Timber.tag("InterstitialAdManager").e("Ad Loaded")

                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    interstitialAd = null
                    Timber.tag("InterstitialAdManager").e("Ad failed to load: $adError")
                }
            }
        )
    }

    fun showAdIfReady(activity: Activity, onAdClosedOrSkipped: () -> Unit) {
        Timber.tag("InterstitialAdManager").d("ShowAdIFReady")

        displayCounter++
        if (displayCounter >= DISPLAY_THRESHOLD && interstitialAd != null) {
            displayCounter = 0 // reset counter after showing ad
            showAd(activity, onAdClosedOrSkipped)
        } else {
            Timber.tag("InterstitialAdManager").e("Skiped")

            onAdClosedOrSkipped.invoke() // just proceed with navigation or action
        }
    }

    fun showAdImmediately(activity: Activity, onAdClosedOrSkipped: () -> Unit) {
        Timber.tag("InterstitialAdManager").d("ShowAdIFReady")
        if (interstitialAd != null) {
            showAd(activity, onAdClosedOrSkipped)
        } else {
            onAdClosedOrSkipped.invoke() // just proceed with navigation or action
        }
    }

    private fun showAd(activity: Activity, onAdClosed: () -> Unit) {
        Timber.tag("InterstitialAdManager").e("Ad Showing")

        interstitialAd?.adEventCallback = object : InterstitialAdEventCallback {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                loadAd(activity, isDebug, adUnit)
                Timber.tag("InterstitialAdManager").e("Ad Dismissed")
                onAdClosed.invoke()
            }

            override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {
                Timber.tag("InterstitialAdManager").e("Ad Full screen error")

                interstitialAd = null
                onAdClosed.invoke()
            }

        }
        interstitialAd?.show(activity)
    }
}

