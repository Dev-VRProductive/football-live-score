package com.football.score.app.ads.ui

import android.app.Activity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.football.score.app.ads.manager.BannerAdManager
import com.football.score.app.ads.util.AdConfig
import com.football.score.app.ads.util.MobileAdsInitialization
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.BannerView.IListener
import com.unity3d.services.banners.UnityBannerSize
import timber.log.Timber

@Composable
fun AdmobBanner(
    modifier: Modifier = Modifier,
    isDebug: Boolean = AdConfig.isDebug,
    adUnitId: String? = "",
    collapsible: Boolean = false,
    adaptive: Boolean = false,
    onAdFailed: (() -> Unit)? = null
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = androidx.compose.ui.platform.LocalContext.current

    var adFailed by remember { mutableStateOf(false) }

    val adView = remember(adUnitId, collapsible, adaptive) {
        if (adUnitId.isNullOrEmpty()) {
            onAdFailed?.invoke()
            return@remember null
        }

        // Try to get from cache first for maximum performance
        val cachedAd = BannerAdManager.getAd(context, adUnitId, collapsible)
        if (cachedAd != null) {
            return@remember cachedAd
        }

        val effectiveUnitId = if (isDebug) "ca-app-pub-3940256099942544/6300978111" else adUnitId
        val adSize = if (adaptive) BannerAdManager.getAdaptiveSize(context) else AdSize.BANNER

        BannerAdManager.createFreshAd(
            context,
            effectiveUnitId,
            collapsible,
            object : AdLoadCallback<BannerAd> {
                override fun onAdLoaded(ad: BannerAd) {}
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Timber.e("AdmobBanner failed: ${adError.message}")
                    adFailed = true
                    onAdFailed?.invoke()
                }
            })
    }

    if (adView != null && !adFailed) {
        androidx.compose.runtime.DisposableEffect(adView, lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_DESTROY -> adView.destroy()
                    else -> {}
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        AndroidView(
            modifier = modifier.fillMaxWidth(),
            factory = { adView },
            onRelease = { it.destroy() }
        )
    }
}

@Composable
fun UnityBannerAdView(
    activity: Activity,
    adUnitId: String,
    modifier: Modifier = Modifier,
    onAdFailed: (() -> Unit)? = null
) {
    var isAdLoaded by remember { mutableStateOf(false) }
    var isFailed by remember { mutableStateOf(false) }
    var isReady by remember { mutableStateOf(MobileAdsInitialization.isUnityAdsReady()) }

    if (!isReady) {
        androidx.compose.runtime.LaunchedEffect(Unit) {
            repeat(20) {
                if (MobileAdsInitialization.isUnityAdsReady()) {
                    isReady = true
                    return@LaunchedEffect
                }
                kotlinx.coroutines.delay(500)
            }
            if (!isReady) {
                Timber.tag("UnityAds").e("Unity Ads not initialized after timeout")
                isFailed = true
                onAdFailed?.invoke()
            }
        }
    }

    val bannerListener: IListener = object : IListener {
        override fun onBannerLoaded(bannerAdView: BannerView) {
            Timber.tag("UnityAdsExample").v("onBannerLoaded: %s", bannerAdView.placementId)
            isAdLoaded = true
        }

        override fun onBannerShown(bannerAdView: BannerView?) {
            isAdLoaded = true
        }

        override fun onBannerFailedToLoad(bannerAdView: BannerView, errorInfo: BannerErrorInfo) {
            isAdLoaded = false
            isFailed = true
            Timber.tag("UnityAdsExample")
                .e(
                    "Unity Ads failed to load banner for %s with error: [%s] %s",
                    bannerAdView.placementId, errorInfo.errorCode, errorInfo.errorMessage
                )
            onAdFailed?.invoke()
        }

        override fun onBannerClick(bannerAdView: BannerView) {
            Timber.tag("UnityAdsExample").v("onBannerClick: %s", bannerAdView.placementId)
        }

        override fun onBannerLeftApplication(bannerAdView: BannerView) {
            Timber.tag("UnityAdsExample").v("onBannerLeftApplication: %s", bannerAdView.placementId)
        }
    }

    if (isReady && !isFailed) {
        AndroidView(
            modifier = modifier.height(if (isAdLoaded) 50.dp else 0.dp),
            factory = { context ->
                val bannerView = BannerView(activity, adUnitId, UnityBannerSize(320, 50))
                bannerView.listener = bannerListener
                bannerView.load()
                bannerView
            },
            onRelease = { view ->
                view.destroy()
            }
        )
    }
}