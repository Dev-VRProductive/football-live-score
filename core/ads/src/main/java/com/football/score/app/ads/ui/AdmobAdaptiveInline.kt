package com.football.score.app.ads.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.football.score.app.ads.manager.BannerAdManager
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import timber.log.Timber

@Composable
@SuppressLint("SetTextI18n")
fun AdmobAdaptiveInline(
    modifier: Modifier = Modifier,
    isDebug: Boolean = true,
    adUnit: String? = null
) {
    val context = LocalContext.current

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        val adWidth = maxWidth.value.toInt()

        // Ensure valid width
        if (adWidth <= 0) return@BoxWithConstraints

        // Remember the AdView and create it only once per configuration (unit + width)
        val adView = remember(adUnit, adWidth) {
            val unitId = if (isDebug) {
                "ca-app-pub-3940256099942544/9214589741" // Test ad unit
            } else {
                adUnit ?: return@remember null
            }

            val lastFail = BannerAdManager.lastFailureTime[unitId] ?: 0L
            if ((System.currentTimeMillis() - lastFail) < BannerAdManager.RETRY_DELAY_MS) {
                Timber.d("AdmobAdaptiveInline: Skipping load for $unitId due to backoff")
                return@remember null
            }

            Timber.d("Creating AdView instance for $unitId")
            val adSize = AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(context, adWidth)

            AdView(context).apply {
                this.adUnitId = unitId
                setAdSize(adSize)
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        Timber.d("Ad loaded successfully: $unitId")
                        BannerAdManager.lastFailureTime.remove(unitId)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Timber.e("Ad failed to load: ${error.message} for $unitId")
                        BannerAdManager.lastFailureTime[unitId] = System.currentTimeMillis()
                    }
                }

                Timber.d("Loading ad for unit ID: $adUnitId with size: $adSize")
                loadAd(AdRequest.Builder().build())
            }
        }

        // Ensure proper clean-up
        DisposableEffect(adView) {
            onDispose {
                Timber.d("Cleaning up AdView...")
                adView?.destroy()
            }
        }

        if (adView != null) {
            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { adView }
            )
        }
    }
}
