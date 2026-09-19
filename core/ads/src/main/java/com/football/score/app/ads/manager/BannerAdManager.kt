package com.football.score.app.ads.manager

import android.content.Context
import android.os.Bundle
import com.football.score.app.ads.util.AdConfig
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import timber.log.Timber

object BannerAdManager {
    private const val MAX_POOL_SIZE = 3
    private const val STALE_AD_TIMEOUT_MS = 4 * 60 * 60 * 1000L // 4 hours
    private val adCache = mutableMapOf<String, ArrayDeque<AdView>>()
    private val adTimestamps = mutableMapOf<String, ArrayDeque<Long>>()
    internal val lastFailureTime = mutableMapOf<String, Long>()
    private val loadingState = mutableMapOf<String, Boolean>()
    internal const val RETRY_DELAY_MS = 10000L // 10 seconds backoff on failure

    /**
     * Check if the pool actually needs more ads before triggering a network request.
     * Returns true only if the pool is below capacity and we're not in a backoff period.
     */
    fun needsPreload(adUnitId: String, collapsible: Boolean = false): Boolean {
        val cacheKey = if (collapsible) "${adUnitId}_collapsible" else adUnitId
        return synchronized(this) {
            val lastFail = lastFailureTime[cacheKey] ?: 0L
            val isBackingOff = (System.currentTimeMillis() - lastFail) < RETRY_DELAY_MS
            val queue = adCache[cacheKey]
            val currentSize = queue?.size ?: 0
            val isLoading = loadingState[cacheKey] == true
            !isBackingOff && !isLoading && currentSize < MAX_POOL_SIZE
        }
    }

    /**
     * Evict ads that have been sitting in the pool unused for too long.
     * Prevents memory bloat from holding stale AdView instances.
     */
    fun evictStaleAds() {
        synchronized(this) {
            val now = System.currentTimeMillis()
            val keysToClean = mutableListOf<String>()
            adTimestamps.forEach { (key, timestamps) ->
                val queue = adCache[key] ?: return@forEach
                while (timestamps.isNotEmpty() && queue.isNotEmpty()) {
                    if (now - timestamps.first() > STALE_AD_TIMEOUT_MS) {
                        timestamps.removeFirst()
                        queue.removeFirst().destroy()
                        Timber.d("BannerAdManager: Evicted stale ad for $key")
                    } else {
                        break
                    }
                }
                if (queue.isEmpty()) keysToClean.add(key)
            }
            keysToClean.forEach {
                adCache.remove(it)
                adTimestamps.remove(it)
            }
        }
    }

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
            // If in debug mode, substitute for test unit ID to ensure fill
            val effectiveUnitId = if (AdConfig.isDebug) {
                if (collapsible) "ca-app-pub-3940256099942544/2014213617" // Test collapsible id
                else "ca-app-pub-3940256099942544/6300978111" // Standard test id
            } else {
                adUnitId
            }
            val adSize = getAdaptiveSize(context)
            val request = buildRequest(effectiveUnitId, adSize, collapsible)

            adView.loadAd(request, object : AdLoadCallback<BannerAd> {
                override fun onAdLoaded(ad: BannerAd) {
                    val cacheKey = if (collapsible) "${adUnitId}_collapsible" else adUnitId
                    synchronized(this@BannerAdManager) {
                        loadingState[cacheKey] = false
                        lastFailureTime.remove(cacheKey)
                        val currentQueue = adCache.getOrPut(cacheKey) { ArrayDeque() }
                        currentQueue.add(adView)
                        val timestamps = adTimestamps.getOrPut(cacheKey) { ArrayDeque() }
                        timestamps.add(System.currentTimeMillis())
                        Timber.d("BannerAdManager: Ad Loaded for $cacheKey. New Pool size: ${currentQueue.size}")
                    }
                    // Try to load more if pool isn't full
                    loadAd(context, adUnitId, collapsible)
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    val cacheKey = if (collapsible) "${adUnitId}_collapsible" else adUnitId
                    synchronized(this@BannerAdManager) {
                        loadingState[cacheKey] = false
                        lastFailureTime[cacheKey] = System.currentTimeMillis()
                    }
                    Timber.e("Banner ad failed to load for $cacheKey: ${adError.message}")
                }
            })
        } catch (e: Exception) {
            val cacheKey = if (collapsible) "${adUnitId}_collapsible" else adUnitId
            synchronized(this) {
                loadingState[cacheKey] = false
            }
            Timber.e(e, "Failed to load banner")
        }
    }

    internal fun buildRequest(
        adUnitId: String,
        adSize: AdSize,
        collapsible: Boolean
    ): BannerAdRequest {
        val builder = BannerAdRequest.Builder(adUnitId, adSize)
        if (collapsible) {
            val extras = Bundle()
            extras.putString("collapsible", "bottom")
            builder.setGoogleExtrasBundle(extras)
        }
        return builder.build()
    }

    fun getAd(context: Context, adUnitId: String, collapsible: Boolean = false): AdView? {
        val cacheKey = if (collapsible) "${adUnitId}_collapsible" else adUnitId
        val ad = synchronized(this) {
            val queue = adCache[cacheKey]
            val ts = adTimestamps[cacheKey]
            if (queue?.isNotEmpty() == true) {
                ts?.removeFirstOrNull()
            }
            queue?.removeFirstOrNull()
        }

        if (ad != null) {
            Timber.d("Retrieved pool ad for $cacheKey")
            // Replenish the pool
            loadAd(context.applicationContext, adUnitId, collapsible)
        }

        return ad
    }

    fun createFreshAd(
        context: Context,
        adUnitId: String,
        collapsible: Boolean = false,
        callback: AdLoadCallback<BannerAd>? = null
    ): AdView {
        val adView = AdView(context)
        val effectiveUnitId = if (AdConfig.isDebug) {
            if (collapsible) "ca-app-pub-3940256099942544/2014213617"
            else "ca-app-pub-3940256099942544/6300978111"
        } else {
            adUnitId
        }
        val adSize = getAdaptiveSize(context)
        val request = buildRequest(effectiveUnitId, adSize, collapsible)
        adView.loadAd(request, callback ?: object : AdLoadCallback<BannerAd> {
            override fun onAdLoaded(ad: BannerAd) {}
            override fun onAdFailedToLoad(adError: LoadAdError) {}
        })
        return adView
    }

    fun clear() {
        synchronized(this) {
            adCache.forEach { (_, queue) ->
                queue.forEach { it.destroy() }
            }
            adCache.clear()
            adTimestamps.clear()
            loadingState.clear()
            lastFailureTime.clear()
        }
    }
}
