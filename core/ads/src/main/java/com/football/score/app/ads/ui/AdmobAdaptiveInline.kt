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
fun AdmobAdaptiveInline(modifier: Modifier = Modifier,isDebug: Boolean=true,adUnit: String?="") {
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            val adSize = AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(context, 320)

            // on below line specifying ad view.
            AdView(context).apply {
                // on below line specifying ad size
                //adSize = AdSize.BANNER
                // on below line specifying ad unit id
                // currently added a test ad unit id.
                setAdSize(adSize)
                /*if (isDebug){
                    adUnitId = "ca-app-pub-3940256099942544/6300978111"
                }else{
                }*/
                adUnitId= adUnit.toStringOrEmpty()

                // calling load ad to load our ad.
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}