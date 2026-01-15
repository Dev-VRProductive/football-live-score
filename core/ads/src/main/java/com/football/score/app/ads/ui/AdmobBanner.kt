package com.football.score.app.ads.ui

import android.annotation.SuppressLint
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
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.football.common.extensions.toStringOrEmpty
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.BannerView.IListener
import com.unity3d.services.banners.UnityBannerSize
import com.google.ads.mediation.admob.AdMobAdapter
import android.os.Bundle
import com.football.score.app.ads.manager.BannerAdManager
import timber.log.Timber


@Composable
@SuppressLint("UnsafeThread")
fun AdmobBanner(
    modifier: Modifier = Modifier,
    isDebug: Boolean = false,
    adUnit: String? = "",
    collapsible: Boolean = false
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = androidx.compose.ui.platform.LocalContext.current

    val adView = remember(adUnit, collapsible) {
        if (adUnit.isNullOrEmpty()) return@remember null
        
        val cachedAd = BannerAdManager.getAd(context, adUnit, collapsible)
        cachedAd ?: AdView(context).apply {
            adUnitId = if (isDebug) "ca-app-pub-3940256099942544/6300978111" else adUnit.toStringOrEmpty()
            setAdSize(AdSize.BANNER)
            val builder = AdRequest.Builder()
            if (collapsible) {
                val extras = Bundle()
                extras.putString("collapsible", "bottom")
                builder.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
            }
            loadAd(builder.build())
        }
    }

    if (adView != null) {
        androidx.compose.runtime.DisposableEffect(adView, lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> adView.resume()
                    Lifecycle.Event.ON_PAUSE -> adView.pause()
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
            factory = { adView }
        )
    }
}

@Composable
fun AdmobBannerDirect(
    modifier: Modifier = Modifier,
    adUnit: String,
    collapsible: Boolean = false
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = androidx.compose.ui.platform.LocalContext.current

    val adView = remember(adUnit, collapsible) {
        BannerAdManager.createFreshAd(context, adUnit, collapsible)
    }

    androidx.compose.runtime.DisposableEffect(adView, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adView.resume()
                Lifecycle.Event.ON_PAUSE -> adView.pause()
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
        factory = { adView }
    )
}


@Composable

fun BannerAdWithFallback(
    activity: Activity,
    unityAdUnitId: String,
    admobAdUnitId: String,
    modifier: Modifier = Modifier,
    isDebug: Boolean = false,
) {
    var isUnityAdFailed by remember { mutableStateOf(false) }
    var isAdLoaded by remember { mutableStateOf(false) }

    if (isUnityAdFailed) {
        // Show AdMob fallback
        AdmobBanner(modifier = modifier, isDebug = isDebug, adUnit = admobAdUnitId)
    } else {
        // Try to show Unity banner
        AndroidView(
            modifier =  modifier.height(if (isAdLoaded) 50.dp else 0.dp),
            factory = { context ->
                val bannerView = BannerView(activity, unityAdUnitId, UnityBannerSize(320, 50))
                bannerView.listener = object : BannerView.IListener {
                    override fun onBannerLoaded(bannerAdView: BannerView) {
                        Timber.tag("UnityAds").d("Unity banner loaded.")
                    }

                    override fun onBannerShown(bannerAdView: BannerView?) {
                        isAdLoaded=true
                    }

                    override fun onBannerClick(bannerAdView: BannerView) {}

                    override fun onBannerLeftApplication(bannerAdView: BannerView) {}

                    override fun onBannerFailedToLoad(bannerAdView: BannerView, errorInfo: BannerErrorInfo) {
                        Timber.tag("UnityAds")
                            .e("Unity banner failed to load: [%s] %s", errorInfo.errorCode, errorInfo.errorMessage)
                        isUnityAdFailed = true
                        isAdLoaded = false

                    }
                }
                bannerView.load()
                bannerView
            }
        )
    }
}


@Composable

fun UnityBannerAdView(
    activity: Activity,
    adUnitId: String,
    modifier: Modifier = Modifier,
) {
    var isAdLoaded by remember { mutableStateOf(false) }

    val bannerListener: IListener = object : IListener {
        override fun onBannerLoaded(bannerAdView: BannerView) {
            // Called when the banner is loaded.
            Timber.tag("UnityAdsExample").v("onBannerLoaded: %s", bannerAdView.getPlacementId())
            // Enable the correct button to hide the ad

        }

        override fun onBannerShown(bannerAdView: BannerView?) {
            isAdLoaded=true
        }

        override fun onBannerFailedToLoad(bannerAdView: BannerView, errorInfo: BannerErrorInfo) {
            isAdLoaded = false

            Timber.tag("UnityAdsExample")
                .e("Unity Ads failed to load banner for %s with error: [%s] %s", bannerAdView.placementId, errorInfo.errorCode, errorInfo.errorMessage)
            // Note that the BannerErrorInfo object can indicate a no fill (refer to the API documentation).
        }

        override fun onBannerClick(bannerAdView: BannerView) {
            // Called when a banner is clicked.
            Timber.tag("UnityAdsExample").v("onBannerClick: %s", bannerAdView.placementId)
        }

        override fun onBannerLeftApplication(bannerAdView: BannerView) {
            // Called when the banner links out of the application.
            Timber.tag("UnityAdsExample")
                .v("onBannerLeftApplication: %s", bannerAdView.placementId)
        }
    }


    AndroidView(
        modifier = modifier.height(if (isAdLoaded) 50.dp else 0.dp),
        factory = { context ->
            val bannerView = BannerView(activity, adUnitId, UnityBannerSize(320, 50))
            bannerView.load()
            bannerView.listener = bannerListener
            bannerView
        }
    )

}