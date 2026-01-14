package com.football.score.app.ads.ui

import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.football.score.app.ads.R
import com.football.score.app.ads.manager.NativeAdManager
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.nativead.NativeAdView
import timber.log.Timber

@Composable
fun AdmobNative(
    adUnit: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var nativeAd by remember(adUnit) { mutableStateOf(NativeAdManager.getAd(context, adUnit)) }

    if (nativeAd == null) {
        LaunchedEffect(adUnit) {
            val loader = AdLoader.Builder(context, adUnit)
                .forNativeAd { ad ->
                    nativeAd = ad
                }
                .withAdListener(object : com.google.android.gms.ads.AdListener() {
                    override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
                        Timber.e("Native ad failed to load in UI: ${error.message}")
                    }
                })
                .build()
            loader.loadAd(AdRequest.Builder().build())
        }
    }

    if (nativeAd != null) {
        AndroidView(
            factory = { ctx ->
                @Suppress("InflateParams")
                val adView = LayoutInflater.from(ctx).inflate(R.layout.ad_native, null) as NativeAdView
                populateNativeAdView(nativeAd!!, adView)
                adView
            },
            modifier = modifier
        )

        DisposableEffect(nativeAd) {
            onDispose {
                nativeAd?.destroy()
            }
        }
    }
}

private fun populateNativeAdView(nativeAd: com.google.android.gms.ads.nativead.NativeAd, adView: NativeAdView) {
    adView.headlineView = adView.findViewById(R.id.ad_headline)
    adView.bodyView = adView.findViewById(R.id.ad_body)
    adView.iconView = adView.findViewById(R.id.ad_app_icon)
    adView.mediaView = adView.findViewById(R.id.ad_media)
    adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)

    (adView.headlineView as TextView).text = nativeAd.headline
    (adView.bodyView as TextView).text = nativeAd.body
    
    if (nativeAd.callToAction != null) {
        (adView.callToActionView as Button).text = nativeAd.callToAction
        (adView.callToActionView as Button).visibility = android.view.View.VISIBLE
    } else {
        (adView.callToActionView as Button).visibility = android.view.View.INVISIBLE
    }

    if (nativeAd.icon != null) {
        (adView.iconView as ImageView).setImageDrawable(nativeAd.icon?.drawable)
        (adView.iconView as ImageView).visibility = android.view.View.VISIBLE
    } else {
        (adView.iconView as ImageView).visibility = android.view.View.GONE
    }

    adView.setNativeAd(nativeAd)
}
