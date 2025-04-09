package com.football.score.app.ads.ui

import android.annotation.SuppressLint
import android.content.Context
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.football.common.extensions.toStringOrEmpty
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
@SuppressLint("UnsafeThread")
fun AdmobAdaptiveInline(
    modifier: Modifier = Modifier,
    isDebug: Boolean = true,
    adUnit: String? = ""
) {
    val context = LocalContext.current

    val adSize = getAdSize(context)

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(adSize)
                adUnitId = adUnit.toStringOrEmpty()
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}

private fun getAdSize(context: Context): AdSize {
    val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    val displayMetrics = DisplayMetrics()
    windowManager.defaultDisplay.getMetrics(displayMetrics)

    val density = displayMetrics.density
    val adWidthPixels = displayMetrics.widthPixels
    val adWidth = (adWidthPixels / density).toInt()

    return AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(context, adWidth)
}
