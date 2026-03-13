package com.football.score.app.ads.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.football.model.AdUnit
import timber.log.Timber

@Composable
fun FormatAd(
    modifier: Modifier = Modifier,
    adUnit: AdUnit?,
    isDebug: Boolean = false
) {
    if (adUnit == null || adUnit.adUnit.isEmpty()) {
        return
    }

    val context = LocalContext.current

    Box(modifier = modifier
        .fillMaxWidth()
        .wrapContentHeight()) {
        when (adUnit.adType.uppercase()) {
            "BANNER" -> {
                AdmobBanner(
                    adUnitId = adUnit.adUnit,
                    isDebug = isDebug
                )
            }
            "NATIVE_ADVANCED", "NATIVE" -> {
                NativeAdView(
                    adUnitId = adUnit.adUnit,
                    isDebug = isDebug
                )
            }
            // Add Interstitial/Rewarded logic if needed (usually handled via managers, not UI)
            else -> {
                Timber.w("FormatAd: Unsupported ad type ${adUnit.adType}")
                // Fallback to banner if possible
                AdmobBanner(
                    adUnitId = adUnit.adUnit,
                    isDebug = isDebug
                )
            }
        }
    }
}
