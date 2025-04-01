package com.football.score.app.ads.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.football.common.extensions.toStringOrEmpty
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
@SuppressLint("UnsafeThread")
fun AdmobBanner(modifier: Modifier = Modifier, isDebug: Boolean = false, adUnit: String? = "") {
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDebug =false
    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            // Use exact banner height
        ,
        factory = { context ->
            // on below line specifying ad view.
            AdView(context).apply {
                adUnitId =
                    if (isDebug) "ca-app-pub-3940256099942544/6300978111" else adUnit.toStringOrEmpty()
                setAdSize(AdSize.BANNER)
                lifecycleOwner.lifecycle.addObserver(object : LifecycleEventObserver {
                    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> resume()
                            Lifecycle.Event.ON_PAUSE -> pause()
                            Lifecycle.Event.ON_DESTROY -> destroy()
                            else -> {}
                        }
                    }
                })
                loadAd(AdRequest.Builder().build())
            }
        }, update = { adView ->
            adView.loadAd(AdRequest.Builder().build()) // Reload the ad if needed
        }
    )
}