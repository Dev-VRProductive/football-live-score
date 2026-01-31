package com.football.score.app.ads.manager

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.util.DisplayMetrics
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import timber.log.Timber

object BannerAdManager {
    private const val MAX_POOL_SIZE = 3
    private val adCache = mutableMapOf<String, ArrayDeque<AdView>>()
    internal val lastFailureTime = mutableMapOf<String, Long>()
    private val loadingState = mutableMapOf<String, Boolean>()
    internal const val RETRY_DELAY_MS = 10000L // 10 seconds backoff on failure

    fun getAdaptiveSize(context: Context): AdSize {
        val displayMetrics = context.resources.displayMetrics
        val adWidthPx = displayMetrics.widthPixels.toFloat()
        val density = displayMetrics.density
        val adWidth = (adWidthPx / density).toInt()
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidth)
    }

    fun preloadAd(context: Context, adUnitId: String, collapsible: Boolean = false) {
        loadAd(context, adUnitId, collapsible)
    }

    fun loadAd(context: Context, adUnitId: String, collapsible: Boolean = false) {
        val cacheKey = if (collapsible) "${adUnitId}_collapsible" else adUnitId
        val shouldLoad = synchronized(this) {
            val lastFail = lastFailureTime[cacheKey] ?: 0L
            val isBackingOff = (System.currentTimeMillis() - lastFail) < RETRY_DELAY_MS
            
            val queue = adCache.getOrPut(cacheKey) { ArrayDeque() }
            val isAlreadyLoading = loadingState[cacheKey] == true
            
            if (queue.size >= MAX_POOL_SIZE || isAlreadyLoading || isBackingOff) {
                false
            } else {
                loadingState[cacheKey] = true
                Timber.d("BannerAdManager: Starting load for $cacheKey. Current pool size: ${queue.size}")
                true
            }
        }

        if (!shouldLoad) return

        try {
            val adView = AdView(context.applicationContext)
            adView.adUnitId = adUnitId
            adView.setAdSize(getAdaptiveSize(context))

            adView.adListener = object : com.google.android.gms.ads.AdListener() {
                override fun onAdLoaded() {
                    val cacheKey = if (collapsible) "${adUnitId}_collapsible" else adUnitId
                    synchronized(this@BannerAdManager) {
                        loadingState[cacheKey] = false
                        lastFailureTime.remove(cacheKey)
                        val currentQueue = adCache.getOrPut(cacheKey) { ArrayDeque() }
                        currentQueue.add(adView)
                        Timber.d("BannerAdManager: Ad Loaded for $cacheKey. New Pool size: ${currentQueue.size}")
                    }
                    // Try to load more if pool isn't full
                    loadAd(context, adUnitId, collapsible)
                }

                override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
                    val cacheKey = if (collapsible) "${adUnitId}_collapsible" else adUnitId
                    synchronized(this@BannerAdManager) {
                        loadingState[cacheKey] = false
                        lastFailureTime[cacheKey] = System.currentTimeMillis()
                    }
                    Timber.e("Banner ad failed to load for $cacheKey: ${error.message}")
                }
            }

            adView.loadAd(buildRequest(collapsible))
        } catch (e: Exception) {
            val cacheKey = if (collapsible) "${adUnitId}_collapsible" else adUnitId
            synchronized(this) {
                loadingState[cacheKey] = false
            }
            Timber.e(e, "Failed to load banner")
        }
    }

    internal fun buildRequest(collapsible: Boolean): AdRequest {
        val builder = AdRequest.Builder()
        if (collapsible) {
            val extras = Bundle()
            extras.putString("collapsible", "bottom")
            builder.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
        }
        return builder.build()
    }

    fun getAd(context: Context, adUnitId: String, collapsible: Boolean = false): AdView? {
        val cacheKey = if (collapsible) "${adUnitId}_collapsible" else adUnitId
        val ad = synchronized(this) {
            val queue = adCache[cacheKey]
            queue?.removeFirstOrNull()
        }
        
        if (ad != null) {
            Timber.d("Retrieved pool ad for $cacheKey")
            // Replenish the pool
            loadAd(context.applicationContext, adUnitId, collapsible)
        }
        
        return ad
    }

    fun createFreshAd(context: Context, adUnitId: String, collapsible: Boolean = false): AdView {
        val adView = AdView(context)
        adView.adUnitId = adUnitId
        adView.setAdSize(getAdaptiveSize(context))

        adView.loadAd(buildRequest(collapsible))
        return adView
    }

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
