package com.football.score.app.ads.ui

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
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


    // Remember the AdView and create it only once
    val adView = remember {
        Timber.d("Creating AdView instance")
        AdView(context).apply {
            adUnitId = if (isDebug) {
                "ca-app-pub-3940256099942544/9214589741" // Test ad unit
            } else {
                adUnit ?: error("Missing ad unit in production")
            }
            setAdSize(getAdSize(context))

            Timber.d("Loading ad for unit ID: $adUnitId")
            loadAd(AdRequest.Builder().build())
        }
    }

    // Logs for when AdView is successfully loaded or failed
    adView.adListener = object : AdListener() {
        override fun onAdLoaded() {
            Timber.d("Ad loaded successfully.")
        }

        override fun onAdFailedToLoad(error: LoadAdError) {
            Timber.e("Ad failed to load: ${error.message}")
        }
    }

    // Ensure proper clean-up if necessary
    DisposableEffect(Unit) {
        onDispose {
            Timber.d("Cleaning up AdView...")
            adView.destroy() // Cleanup when Composable leaves the composition
        }
    }



    AndroidView(
        modifier = modifier
            .fillMaxWidth(),
        factory = { adView }
    )
}


private fun getAdSize(context: Context): AdSize {
    val displayMetrics = context.resources.displayMetrics
    val density = displayMetrics.density
    val adWidth = (displayMetrics.widthPixels / density).toInt()

    return AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(context, adWidth)
}
