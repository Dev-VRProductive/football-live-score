package com.football.score.app.ads.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.football.score.app.ads.util.AdConfig

@Composable
fun NativeAdView(
    modifier: Modifier = Modifier,
    adUnitId: String,
    isDebug: Boolean = AdConfig.isDebug,
    onAdFailed: (() -> Unit)? = null
) {
    val finalAdUnitId = if (isDebug) "ca-app-pub-3940256099942544/2247696110" else adUnitId
    AdmobNative(
        adUnit = finalAdUnitId,
        modifier = modifier,
        onAdFailed = onAdFailed
    )
}
