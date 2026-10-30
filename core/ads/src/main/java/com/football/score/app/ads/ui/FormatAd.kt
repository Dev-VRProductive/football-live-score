package com.football.score.app.ads.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.football.model.AdUnit
import com.football.score.app.ads.util.AdConfig
import com.football.score.app.ads.util.MobileAdsInitialization
import timber.log.Timber

fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

@Composable
fun FormatAd(
    modifier: Modifier = Modifier,
    adUnit: AdUnit?,
    isDebug: Boolean = AdConfig.isDebug,
    onAllAdsFailed: (() -> Unit)? = null
) {
    if (adUnit == null) {
        LaunchedEffect(Unit) {
            onAllAdsFailed?.invoke()
        }
        return
    }

    val context = LocalContext.current

    // Build ad queue based on mediators priority
    val adQueue = remember(adUnit) {
        val mediators = adUnit.mediators
        if (mediators.isNotEmpty()) {
            mediators.filter {
                it.role.equals("PRIMARY", ignoreCase = true) ||
                        it.role.equals("FALLBACK", ignoreCase = true) ||
                        it.role.equals("BACKFILL", ignoreCase = true) ||
                        it.role.equals("BIDDING", ignoreCase = true)
            }
                .sortedBy { it.priority }
                .map { Pair(it.id.lowercase(), it.unitId) }
        } else if (adUnit.adUnit.isNotEmpty()) {
            listOf(Pair("admob", adUnit.adUnit))
        } else {
            emptyList()
        }
    }

    if (adQueue.isEmpty()) {
        LaunchedEffect(Unit) {
            onAllAdsFailed?.invoke()
        }
        return
    }

    // Track the currently iterating ad item in the fallback queue
    var currentIndex by remember(adUnit) { mutableIntStateOf(0) }

    if (currentIndex >= adQueue.size) {
        LaunchedEffect(currentIndex) {
            onAllAdsFailed?.invoke()
        }
    } else {
        val currentAd = adQueue[currentIndex]
        val networkId = currentAd.first
        val unitId = currentAd.second

        LaunchedEffect(currentIndex, adUnit) {
            Timber.tag("FormatAd")
                .d("Attempting to load ad ${currentIndex + 1}/${adQueue.size}: $networkId ($unitId)")
        }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            when (adUnit.adType.uppercase()) {
                "BANNER", "BOTTOM" -> {
                    if (networkId == "unity") {
                        val activity = context.findActivity()
                        val isUnityReady = MobileAdsInitialization.isUnityAdsReady()
                        if (activity != null && isUnityReady) {
                            UnityBannerAdView(
                                activity = activity,
                                adUnitId = unitId,
                                onAdFailed = { currentIndex++ }
                            )
                        } else {
                            if (!isUnityReady) {
                                Timber.tag("FormatAd")
                                    .d("Unity Ads not ready, skipping to next mediator")
                            } else {
                                Timber.e("FormatAd: Could not find activity context for UnityAds")
                            }
                            LaunchedEffect(unitId) { currentIndex++ }
                        }
                    } else { // default admob
                        AdmobBanner(
                            adUnitId = unitId,
                            isDebug = isDebug,
                            onAdFailed = { currentIndex++ }
                        )
                    }
                }

                "INLINE" -> {
                    if (networkId == "unity") {
                        // Unity Ads doesn't support true Native, so inline falls back to a Banner.
                        val activity = context.findActivity()
                        val isUnityReady = MobileAdsInitialization.isUnityAdsReady()
                        if (activity != null && isUnityReady) {
                            UnityBannerAdView(
                                activity = activity,
                                adUnitId = unitId,
                                onAdFailed = { currentIndex++ }
                            )
                        } else {
                            LaunchedEffect(unitId) { currentIndex++ }
                        }
                    } else {
                        AdmobAdaptiveInline(
                            adUnit = unitId,
                            isDebug = isDebug,
                            onAdFailed = { currentIndex++ }
                        )
                    }
                }

                "NATIVE_ADVANCED", "NATIVE" -> {
                    if (networkId == "unity") {
                        // Unity doesn't have true native ads, and NativeAdView requires
                        // specific template inflations. Since we don't have Unity native implemented,
                        // gracefully skip Unity in the Native pool and move to next priority.
                        LaunchedEffect(unitId) { currentIndex++ }
                    } else {
                        NativeAdView(
                            adUnitId = unitId,
                            isDebug = isDebug,
                            onAdFailed = { currentIndex++ }
                        )
                    }
                }

                else -> {
                    Timber.w("FormatAd: Unsupported ad type ${adUnit.adType}")
                    AdmobBanner(
                        adUnitId = unitId,
                        isDebug = isDebug,
                        onAdFailed = { currentIndex++ }
                    )
                }
            }
        }
    }
}
