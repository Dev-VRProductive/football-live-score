package com.football.score.app.ads.manager

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import com.football.common.extensions.toStringOrEmpty
import com.football.score.app.ads.util.AdConfig
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import timber.log.Timber
import java.util.concurrent.TimeUnit

object InterstitialAdManager {
    private var interstitialAd: InterstitialAd? = null
    private var adUnit: String? = null
    private var isDebug = AdConfig.isDebug
    private var pacing = InterstitialPacing.DEFAULT
    private var navigationsSinceLastAd = 0
    private var lastShownAtElapsedMs = 0L
    private var installTimeMs: Long? = null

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

    fun configurePacing(secondaryValue: String?) {
        pacing = InterstitialPacing.parse(secondaryValue)
    }

    fun onForwardNavigation(activity: Activity, isAdSlot: Boolean) {
        navigationsSinceLastAd++
        if (!isAdSlot || interstitialAd == null) return
        if (navigationsSinceLastAd < pacing.navigationsBetweenAds) return
        val now = SystemClock.elapsedRealtime()
        if (lastShownAtElapsedMs != 0L && now - lastShownAtElapsedMs < pacing.minIntervalMs) return
        val installedAt =
            installTimeMs ?: activity.firstInstallTimeMillis().also { installTimeMs = it }
        if (System.currentTimeMillis() - installedAt < pacing.newUserGraceMs) return

        navigationsSinceLastAd = 0
        lastShownAtElapsedMs = now
        showAd(activity) {}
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

// The interstitial unit's secondary_value, e.g. "grace_hours=24,interval_min=5,every=4".
// Named keys so a value written for some other purpose falls back to defaults, not misread.
internal data class InterstitialPacing(
    val newUserGraceMs: Long,
    val minIntervalMs: Long,
    val navigationsBetweenAds: Int,
) {
    companion object {
        val DEFAULT = InterstitialPacing(
            newUserGraceMs = TimeUnit.HOURS.toMillis(24),
            minIntervalMs = TimeUnit.MINUTES.toMillis(5),
            navigationsBetweenAds = 4,
        )

        fun parse(value: String?): InterstitialPacing {
            val config = value.orEmpty().split(",").mapNotNull { pair ->
                val parts = pair.split("=", limit = 2)
                if (parts.size != 2) return@mapNotNull null
                parts[1].trim().toIntOrNull()?.let { parts[0].trim() to it.coerceAtLeast(0) }
            }.toMap()
            return InterstitialPacing(
                newUserGraceMs = config["grace_hours"]
                    ?.let { TimeUnit.HOURS.toMillis(it.toLong()) }
                    ?: DEFAULT.newUserGraceMs,
                minIntervalMs = config["interval_min"]
                    ?.let { TimeUnit.MINUTES.toMillis(it.toLong()) }
                    ?: DEFAULT.minIntervalMs,
                navigationsBetweenAds = config["every"]?.coerceAtLeast(1)
                    ?: DEFAULT.navigationsBetweenAds,
            )
        }
    }
}

@Suppress("DEPRECATION")
private fun Context.firstInstallTimeMillis(): Long = runCatching {
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        packageManager.getPackageInfo(packageName, 0)
    }
    info.firstInstallTime
}.getOrDefault(0L)

