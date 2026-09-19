package com.football.score.app.ads.manager

import android.app.Activity
import android.content.Context
import com.football.model.AdUnit
import com.football.score.app.ads.util.AdConfig
import com.football.score.app.ads.util.MobileAdsInitialization
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.rewarded.OnUserEarnedRewardListener
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAds.UnityAdsShowError
import timber.log.Timber

object RewardedAdManager {
    private var admobRewardedAd: RewardedAd? = null
    private var isUnityAdLoaded = false
    private var currentAdNetwork: String? = null
    private var currentPlacementId: String? = null

    // Fallback queue variables
    private var adQueue: List<Pair<String, String>> = emptyList()
    private var currentQueueIndex = 0
    private var isDebug = AdConfig.isDebug

    fun loadAd(context: Context, adUnit: AdUnit?, isDebuggable: Boolean = AdConfig.isDebug) {
        if (adUnit == null) return

        this.isDebug = isDebuggable

        // Build ad queue based on mediators priority
        adQueue = if (adUnit.mediators.isNotEmpty()) {
            adUnit.mediators
                .sortedBy { it.priority }
                .map { Pair(it.id.lowercase(), it.unitId) }
        } else if (adUnit.adUnit.isNotEmpty()) {
            listOf(Pair("admob", adUnit.adUnit))
        } else {
            emptyList()
        }

        if (adQueue.isEmpty()) return

        currentQueueIndex = 0
        loadNextAdFromQueue(context)
    }

    private fun loadNextAdFromQueue(context: Context) {
        if (currentQueueIndex >= adQueue.size) {
            Timber.tag("RewardedAdManager").e("All ad networks failed to load")
            return
        }

        val (network, unitId) = adQueue[currentQueueIndex]
        currentAdNetwork = network
        currentPlacementId = unitId

        when (network) {
            "admob" -> loadAdmobAd(context, unitId)
            "unity" -> loadUnityAd(context, unitId)
            else -> {
                Timber.tag("RewardedAdManager").w("Unsupported network: $network")
                currentQueueIndex++
                loadNextAdFromQueue(context)
            }
        }
    }

    private fun loadAdmobAd(context: Context, adUnitId: String) {
        val finalAdUnitId = if (isDebug) "ca-app-pub-3940256099942544/5224354917" else adUnitId
        val adRequest = AdRequest.Builder(finalAdUnitId).build()

        RewardedAd.load(
            adRequest,
            object : AdLoadCallback<RewardedAd> {
                override fun onAdLoaded(ad: RewardedAd) {
                    admobRewardedAd = ad
                    isUnityAdLoaded = false
                    Timber.tag("RewardedAdManager").d("AdMob Loaded")
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    admobRewardedAd = null
                    Timber.tag("RewardedAdManager").e("AdMob failed to load: $adError")
                    currentQueueIndex++
                    loadNextAdFromQueue(context)
                }
            }
        )
    }

    private fun loadUnityAd(context: Context, placementId: String) {
        if (!MobileAdsInitialization.isUnityAdsReady()) {
            Timber.tag("RewardedAdManager").e("Unity Ads not initialized")
            currentQueueIndex++
            loadNextAdFromQueue(context)
            return
        }

        UnityAds.load(placementId, object : IUnityAdsLoadListener {
            override fun onUnityAdsAdLoaded(id: String) {
                isUnityAdLoaded = true
                admobRewardedAd = null
                Timber.tag("RewardedAdManager").d("Unity Loaded: $id")
            }

            override fun onUnityAdsFailedToLoad(
                id: String,
                error: UnityAds.UnityAdsLoadError,
                message: String
            ) {
                isUnityAdLoaded = false
                Timber.tag("RewardedAdManager").e("Unity failed to load: $id, $error, $message")
                currentQueueIndex++
                loadNextAdFromQueue(context)
            }
        })
    }

    fun showAd(activity: Activity, onRewardEarned: () -> Unit, onAdClosed: () -> Unit) {
        when {
            admobRewardedAd != null -> showAdmobAd(activity, onRewardEarned, onAdClosed)
            isUnityAdLoaded -> showUnityAd(
                activity,
                currentPlacementId ?: "",
                onRewardEarned,
                onAdClosed
            )

            else -> {
                Timber.tag("RewardedAdManager").e("No ad ready")
                onAdClosed.invoke()
                loadAd(activity, null, isDebug)
            }
        }
    }

    private fun showAdmobAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onAdClosed: () -> Unit
    ) {
        admobRewardedAd?.adEventCallback = object : RewardedAdEventCallback {
            override fun onAdDismissedFullScreenContent() {
                admobRewardedAd = null
                onAdClosed.invoke()
            }

            override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {
                admobRewardedAd = null
                onAdClosed.invoke()
            }
        }

        admobRewardedAd?.show(activity, OnUserEarnedRewardListener {
            onRewardEarned.invoke()
        })
    }

    private fun showUnityAd(
        activity: Activity,
        placementId: String,
        onRewardEarned: () -> Unit,
        onAdClosed: () -> Unit
    ) {
        UnityAds.show(activity, placementId, object : IUnityAdsShowListener {
            override fun onUnityAdsShowFailure(
                id: String,
                error: UnityAdsShowError,
                message: String
            ) {
                Timber.tag("RewardedAdManager").e("Unity show failure: $error, $message")
                isUnityAdLoaded = false
                onAdClosed.invoke()
            }

            override fun onUnityAdsShowStart(id: String) {}

            override fun onUnityAdsShowClick(id: String) {}

            override fun onUnityAdsShowComplete(
                id: String,
                state: UnityAds.UnityAdsShowCompletionState
            ) {
                isUnityAdLoaded = false
                if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                    onRewardEarned.invoke()
                }
                onAdClosed.invoke()
            }
        })
    }

    fun isAdReady(): Boolean = admobRewardedAd != null || isUnityAdLoaded
}
