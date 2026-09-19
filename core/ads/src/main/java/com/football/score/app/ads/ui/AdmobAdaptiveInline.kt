package com.football.score.app.ads.ui

import android.annotation.SuppressLint
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.football.score.app.ads.manager.BannerAdManager
import com.football.score.app.ads.util.AdConfig
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import designsystem.component.SmallSpace
import timber.log.Timber

@Composable
@SuppressLint("SetTextI18n")
fun AdmobAdaptiveInline(
    modifier: Modifier = Modifier,
    isDebug: Boolean = AdConfig.isDebug,
    adUnit: String? = null,
    onAdFailed: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var isAdLoaded by remember { mutableStateOf(false) }
    var isAdFailed by remember { mutableStateOf(false) }

    if (isAdFailed) return

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        val adWidth = maxWidth.value.toInt()

        // Ensure valid width
        if (adWidth <= 0) return@BoxWithConstraints

        // Remember the AdView and create it only once per configuration (unit + width)
        val adView = remember(adUnit, adWidth) {
            val unitId = if (isDebug) {
                "ca-app-pub-3940256099942544/9214589741" // Test ad unit
            } else {
                adUnit ?: run {
                    onAdFailed?.invoke()
                    return@remember null
                }
            }

            val lastFail = BannerAdManager.lastFailureTime[unitId] ?: 0L
            if ((System.currentTimeMillis() - lastFail) < BannerAdManager.RETRY_DELAY_MS) {
                Timber.d("AdmobAdaptiveInline: Skipping load for $unitId due to backoff")
                onAdFailed?.invoke()
                return@remember null
            }

            Timber.d("Creating AdView instance for $unitId")
            val adSize = AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(context, adWidth)
            val adViewInstance = AdView(context)
            val request = BannerAdRequest.Builder(unitId, adSize).build()

            adViewInstance.loadAd(request, object : AdLoadCallback<BannerAd> {
                override fun onAdLoaded(ad: BannerAd) {
                    Timber.d("Ad loaded successfully: $unitId")
                    BannerAdManager.lastFailureTime.remove(unitId)
                    isAdLoaded = true
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Timber.e("Ad failed to load: ${adError.message} for $unitId")
                    BannerAdManager.lastFailureTime[unitId] = System.currentTimeMillis()
                    isAdFailed = true
                    onAdFailed?.invoke()
                }
            })

            adViewInstance
        }

        // Ensure proper clean-up
        DisposableEffect(adView) {
            onDispose {
                Timber.d("Cleaning up AdView...")
                adView?.destroy()
            }
        }

        // Use Crossfade for a premium transition between shimmer and loaded ad
        Crossfade(
            targetState = isAdLoaded,
            animationSpec = tween(durationMillis = 500),
            label = "AdTransition"
        ) { loaded ->
            if (loaded && adView != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxWidth(),
                        factory = {
                            // Ensure it's removed from any previous parent if re-used
                            (adView.parent as? android.view.ViewGroup)?.removeView(adView)
                            adView
                        }
                    )
                }
            } else if (!isAdFailed) {
            }
        }
    }
}

@Composable
fun InlineAdShimmer() {
    val transition = rememberInfiniteTransition(label = "AdShimmer")
    val translateX by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing)
        ),
        label = "TranslateX"
    )
    val colors = listOf(
        Color(0xFF333333).copy(alpha = 0.6f),
        Color(0xFF444444).copy(alpha = 0.3f),
        Color(0xFF333333).copy(alpha = 0.6f)
    )
    val brush = Brush.horizontalGradient(
        colors = colors, startX = translateX, endX = translateX + 500f
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFFFFCC00), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "SPONSORED",
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        SmallSpace()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(brush)
        )
    }
}
