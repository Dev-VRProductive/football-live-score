package com.football.score.app.ads.ui

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.football.score.app.ads.manager.NativeAdManager
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.nativead.MediaView
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import timber.log.Timber

@Composable
fun AdmobNative(
    adUnit: String,
    modifier: Modifier = Modifier,
    onAdFailed: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var nativeAd by remember(adUnit) { mutableStateOf(NativeAdManager.getAd(context, adUnit)) }

    if (nativeAd == null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(8.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            NativeAdShimmer()
        }

        LaunchedEffect(adUnit) {
            try {
                val request =
                    NativeAdRequest.Builder(adUnit, listOf(NativeAd.NativeAdType.NATIVE)).build()
                NativeAdLoader.load(request, object : NativeAdLoaderCallback {
                    override fun onNativeAdLoaded(loadedNativeAd: NativeAd) {
                        nativeAd = loadedNativeAd
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        Timber.e("Native ad failed to load in UI: ${adError.message}")
                        onAdFailed?.invoke()
                    }
                })
            } catch (e: Exception) {
                Timber.e(e, "Exception loading native ad: ${e.message}")
                onAdFailed?.invoke()
            }
        }
    } else {
        NativeAdViewWrapper(
            nativeAd = nativeAd!!,
            modifier = modifier
        )

        DisposableEffect(nativeAd) {
            onDispose {
                nativeAd?.destroy()
            }
        }
    }
}

/**
 * A Jetpack Compose wrapper for NativeAdView that follows Google's best practices.
 * It uses a single AndroidView to host the NativeAdView and populates it with Compose content.
 */
@Composable
private fun NativeAdViewWrapper(
    nativeAd: NativeAd,
    modifier: Modifier = Modifier
) {
    var boundMediaView by remember { mutableStateOf<MediaView?>(null) }
    var currentAdView by remember { mutableStateOf<NativeAdView?>(null) }

    LaunchedEffect(currentAdView, nativeAd, boundMediaView) {
        currentAdView?.let { adView ->
            adView.registerNativeAd(nativeAd, boundMediaView)
        }
    }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        factory = { context ->
            val adView = NativeAdView(context)
            currentAdView = adView
            val composeView = androidx.compose.ui.platform.ComposeView(context).apply {
                setContent {
                    ExcellentNativeAdContent(
                        nativeAd = nativeAd,
                        adView = adView,
                        onMediaViewCreated = { mediaView ->
                            boundMediaView = mediaView
                        }
                    )
                }
            }
            adView.addView(composeView)
            adView
        },
        update = { adView ->
            currentAdView = adView
            adView.registerNativeAd(nativeAd, boundMediaView)
        }
    )
}

@Composable
private fun ExcellentNativeAdContent(
    nativeAd: NativeAd,
    adView: NativeAdView,
    onMediaViewCreated: ((MediaView) -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // Source/Label Row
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
                    text = "AD",
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            nativeAd.store?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontSize = 11.sp
                )
            }
        }

        SmallSpace()

        // Header: Icon + Headline + Body
        Row(verticalAlignment = Alignment.CenterVertically) {
            nativeAd.icon?.let { icon ->
                Box(modifier = Modifier.size(44.dp)) {
                    AndroidView(
                        factory = { context ->
                            val imageView = android.widget.ImageView(context)
                            adView.iconView = imageView
                            imageView
                        },
                        update = { imageView ->
                            imageView.setImageDrawable(icon.drawable)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }

            MinSpace()

            Column(modifier = Modifier.weight(1f)) {
                val headlineColor = MaterialTheme.colorScheme.onSurface.toArgb()
                AndroidView(
                    factory = { context ->
                        val textView = android.widget.TextView(context)
                        adView.headlineView = textView
                        textView.setTextColor(headlineColor)
                        textView.textSize = 16f
                        textView.setTypeface(null, android.graphics.Typeface.BOLD)
                        textView.maxLines = 1
                        textView.ellipsize = android.text.TextUtils.TruncateAt.END
                        textView
                    },
                    update = { textView ->
                        textView.text = nativeAd.headline
                        textView.setTextColor(headlineColor)
                    }
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val secondaryTextColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
                    nativeAd.advertiser?.let { advertiser ->
                        AndroidView(
                            factory = { context ->
                                val textView = android.widget.TextView(context)
                                adView.advertiserView = textView
                                textView.setTextColor(secondaryTextColor)
                                textView.textSize = 12f
                                textView.maxLines = 1
                                textView
                            },
                            update = { textView ->
                                textView.text = advertiser
                                textView.setTextColor(secondaryTextColor)
                            }
                        )
                    }

                    nativeAd.starRating?.let { rating ->
                        MinSpace()
                        Text(
                            text = "⭐ $rating",
                            color = Color(0xFFFFCC00),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                nativeAd.body?.let { body ->
                    val bodyTextColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
                    AndroidView(
                        factory = { context ->
                            val textView = android.widget.TextView(context)
                            adView.bodyView = textView
                            textView.setTextColor(bodyTextColor)
                            textView.textSize = 13f
                            textView.maxLines = 2
                            textView.ellipsize = android.text.TextUtils.TruncateAt.END
                            textView
                        },
                        update = { textView ->
                            textView.text = body
                            textView.setTextColor(bodyTextColor)
                        }
                    )
                }
            }
        }

        SmallSpace()

        // Media Content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
            AndroidView(
                factory = { context ->
                    MediaView(context).apply {
                        onMediaViewCreated?.invoke(this)
                    }
                },
                modifier = Modifier.fillMaxSize(),
                update = { mediaView ->
                    onMediaViewCreated?.invoke(mediaView)
                }
            )
        }

        SmallSpace()

        // CTA Button
        nativeAd.callToAction?.let { cta ->
            AndroidView(
                factory = { context ->
                    val button = android.widget.Button(context)
                    adView.callToActionView = button
                    button.setBackgroundResource(com.football.score.app.ads.R.drawable.bg_cta_button)
                    button.setTextColor(android.graphics.Color.BLACK)
                    button.textSize = 14f
                    button.setTypeface(null, android.graphics.Typeface.BOLD)
                    button.isAllCaps = true
                    button
                },
                update = { button ->
                    button.text = cta
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            )
        }
    }
}

@Composable
fun NativeAdShimmer() {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = 0f, targetValue = 1000f, animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        )
    )
    val shimmerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    val shimmerHighlight = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)

    val colors = listOf(
        shimmerColor,
        shimmerHighlight,
        shimmerColor
    )
    val brush = Brush.horizontalGradient(
        colors = colors, startX = translateX, endX = translateX + 500f
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .width(30.dp)
                .height(12.dp)
                .background(brush, RoundedCornerShape(2.dp))
        )
        SmallSpace()

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Icon shimmer
            Box(modifier = Modifier
                .size(44.dp)
                .background(brush, RoundedCornerShape(8.dp)))
            MinSpace()
            Column {
                // Headline shimmer
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(16.dp)
                        .background(brush, RoundedCornerShape(4.dp))
                )
                MinSpace()
                // Body shimmer
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(12.dp)
                        .background(brush, RoundedCornerShape(4.dp))
                )
            }
        }
        SmallSpace()
        // Media shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(brush, RoundedCornerShape(8.dp))
        )
        SmallSpace()
        // CTA shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(brush, RoundedCornerShape(12.dp))
        )
    }
}
