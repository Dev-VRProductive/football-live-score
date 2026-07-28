package com.football.score.app.ads.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.football.score.app.ads.manager.NativeAdManager
import com.football.score.app.ads.util.AdConfig
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
import timber.log.Timber

@Composable
fun NativeAdView(
    modifier: Modifier = Modifier,
    adUnitId: String,
    isDebug: Boolean = AdConfig.isDebug,
    onAdFailed: (() -> Unit)? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val finalAdUnitId = if (isDebug) "ca-app-pub-3940256099942544/2247696110" else adUnitId

    val nativeAd = remember(finalAdUnitId) {
        NativeAdManager.getAd(context, finalAdUnitId)
    }

    if (nativeAd != null) {
        AndroidView(
            modifier = modifier
                .fillMaxWidth()
                .height(300.dp), // Height depends on template, 300dp for medium
            factory = { ctx ->
                // This is a placeholder for actual Native Ad UI inflation
                // In a real app, you'd inflate a layout and populate it from nativeAd
                NativeAdView(ctx).apply {
                    registerNativeAd(nativeAd, null)
                }
            },
            update = { view ->
                view.registerNativeAd(nativeAd, null)
            }
        )
    } else {
        // Fallback or loading state
        Timber.d("NativeAdView: No ad available in pool for $finalAdUnitId")
        LaunchedEffect(finalAdUnitId) {
             onAdFailed?.invoke()
        }
    }
}
