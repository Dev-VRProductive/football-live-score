package com.football.score.app.ads.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.facebook.ads.AdSize
import com.facebook.ads.AdView

@Composable
fun FacebookBannerAd(
    adPlacementId: String,
    modifier: Modifier = Modifier,
    onAdLoaded: () -> Unit = {},
    onAdFailed: (String) -> Unit = {}
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            val adView = AdView(context, adPlacementId, AdSize.BANNER_HEIGHT_50)

            adView.loadAd(adView.buildLoadAdConfig()
                .withAdListener(object : com.facebook.ads.AdListener {
                    override fun onError(ad: com.facebook.ads.Ad?, error: com.facebook.ads.AdError?) {
                        onAdFailed(error?.errorMessage ?: "Unknown error")
                    }

                    override fun onAdLoaded(ad: com.facebook.ads.Ad?) {
                        onAdLoaded()
                    }

                    override fun onAdClicked(ad: com.facebook.ads.Ad?) {}
                    override fun onLoggingImpression(ad: com.facebook.ads.Ad?) {}
                })
                .build()
            )

            adView
        }
    )
}