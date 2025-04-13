package com.football.score.app.ads.ui

import android.annotation.SuppressLint
import android.content.Context
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.football.common.extensions.toStringOrEmpty
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
@SuppressLint("UnsafeOptInUsageError")
fun AdmobAdaptiveInline(
    modifier: Modifier = Modifier,
    isDebug: Boolean = true,
    adUnit: String? = ""
) {
    val context = LocalContext.current

    // Use remember to cache AdSize
    val adSize by remember {
        mutableStateOf(getAdSize(context))
    }

    // ✅ Remember the AdView itself (cached and not recreated)
    val adView = remember(adUnit) {
        AdView(context).apply {
            setAdSize(adSize)
            adUnitId = adUnit.toStringOrEmpty()
            loadAd(AdRequest.Builder().build())
        }
    }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .height(adSize.getHeightInPixels(context).dp / context.resources.displayMetrics.density),
        factory = { adView }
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
