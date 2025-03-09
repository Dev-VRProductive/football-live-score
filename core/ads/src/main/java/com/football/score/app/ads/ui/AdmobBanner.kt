package com.football.score.app.ads.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.football.common.extensions.toStringOrEmpty
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
@SuppressLint("UnsafeThread")
fun AdmobBanner(modifier: Modifier = Modifier,isDebug: Boolean=false, adUnit: String?="") {
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            // on below line specifying ad view.
            AdView(context).apply {
                adUnitId = if (isDebug) "ca-app-pub-3940256099942544/6300978111" else adUnit.toStringOrEmpty()
                setAdSize(AdSize.BANNER)
                loadAd(AdRequest.Builder().build())
            }
        },update = { adView ->
            adView.loadAd(AdRequest.Builder().build()) // Reload the ad if needed
        }
    )
}