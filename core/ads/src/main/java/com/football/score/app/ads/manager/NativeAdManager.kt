package com.football.score.app.ads.manager

import android.content.Context
import com.football.score.app.ads.manager.NativeAdManager.MAX_POOL_SIZE
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import timber.log.Timber

object NativeAdManager {
    private const val MAX_POOL_SIZE = 3

    // Map of AdUnitId -> Queue of Loaded Native Ads
    private val adCache = mutableMapOf<String, ArrayDeque<NativeAd>>()

    // Track last failure time to implement backoff. Map of AdUnitId -> Long (timestamp)
    private val lastFailureTime = mutableMapOf<String, Long>()

    // Track loading state to prevent redundant calls. Map of AdUnitId -> Boolean (isLoading)
    private val loadingState = mutableMapOf<String, Boolean>()
    private const val RETRY_DELAY_MS = 10000L // 10 seconds backoff on failure

    /**
     * Prefetch ads for the given [adUnitId].
     * Will load up to [MAX_POOL_SIZE] ads.
     */
    fun loadAd(context: Context, adUnitId: String) {
        val shouldLoad = synchronized(this) {
            val lastFail = lastFailureTime[adUnitId] ?: 0L
            val isBackingOff = (System.currentTimeMillis() - lastFail) < RETRY_DELAY_MS

            val queue = adCache.getOrPut(adUnitId) { ArrayDeque() }
            val isAlreadyLoading = loadingState[adUnitId] == true

            if (queue.size >= MAX_POOL_SIZE || isAlreadyLoading || isBackingOff) {
                false
            } else {
                loadingState[adUnitId] = true
                Timber.d("NativeAdManager: Starting load for $adUnitId. Current pool size: ${queue.size}")
                true
            }
        }

        if (!shouldLoad) return

        val request =
            NativeAdRequest.Builder(adUnitId, listOf(NativeAd.NativeAdType.NATIVE)).build()
        NativeAdLoader.load(request, object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                synchronized(this@NativeAdManager) {
                    loadingState[adUnitId] = false
                    lastFailureTime.remove(adUnitId) // Reset failure on success
                    val currentQueue = adCache.getOrPut(adUnitId) { ArrayDeque() }
                    currentQueue.add(nativeAd)
                    Timber.d("NativeAdManager: Ad Loaded for $adUnitId. New Pool size: ${currentQueue.size}")
                }
                // Call outside lock to trigger next load if pool isn't full
                loadAd(context.applicationContext, adUnitId)
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                synchronized(this@NativeAdManager) {
                    loadingState[adUnitId] = false
                    lastFailureTime[adUnitId] = System.currentTimeMillis()
                }
                Timber.e("Native ad failed to load for $adUnitId: ${adError.message}")
            }
        })
    }

    /**
     * Returns a valid NativeAd from the pool if available.
     * Also triggers a replenishment load.
     */
    fun getAd(context: Context, adUnitId: String): NativeAd? {
        val ad = synchronized(this) {
            val queue = adCache[adUnitId]
            queue?.removeFirstOrNull()
        }

        // Always try to replenish the pool after consumption
        // Use application context to avoid leaks if activity context is passed
        loadAd(context.applicationContext, adUnitId)

        return ad
    }

    /**
     * Clears and destroys all cached ads.
     */
    fun clear() {
        synchronized(this) {
            adCache.forEach { (_, queue) ->
                queue.forEach { it.destroy() }
            }
            adCache.clear()
            loadingState.clear()
            lastFailureTime.clear()
        }
    }
}
