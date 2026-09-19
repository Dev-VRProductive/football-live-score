---
name: footkick-gma-next-gen
description: Guides the usage, preloading, and lifecycle management of the Google Mobile Ads (GMA) Next-Gen SDK inside the FootKick Android app.
---

# Google Mobile Ads (GMA) Next-Gen SDK Integration Guide

This skill documents the conventions, preloading, and pooling architecture of the GMA Next-Gen SDK
(`com.google.android.libraries.ads.mobile.sdk:ads-mobile-sdk`) implemented in FootKick.

---

## 1. SDK Initialization

Initialize `MobileAds` inside a background coroutine scope using `InitializationConfig`:

```kotlin
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.common.RequestConfiguration

val requestConfiguration = RequestConfiguration.Builder().build()
val initConfig = InitializationConfig.Builder("ca-app-pub-3940256099942544~3347511713")
    .setRequestConfiguration(requestConfiguration)
    .build()

MobileAds.initialize(context, initConfig) {
    Timber.d("MobileAds Next-Gen SDK initialized successfully")
}
```

---

## 2. Adaptive Banners & Pooling (`BannerAdManager`)

Banners are preloaded and held in an `AdView` pool to eliminate loading latency during scroll/tab
transitions.

### 2.1 Preloading a Banner

```kotlin
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback

val adView = AdView(context)
val request = BannerAdRequest.Builder(adUnitId, adSize).build()

adView.loadAd(request, object : AdLoadCallback<BannerAd> {
    override fun onAdLoaded(ad: BannerAd) {
        // Cache adView in BannerAdManager queue
    }
    override fun onAdFailedToLoad(error: LoadAdError) {
        // Handle failure, trigger backoff
    }
})
```

---

## 3. Interstitial Ads (`InterstitialAdManager`)

### 3.1 Loading

```kotlin
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd

val request = AdRequest.Builder(adUnitId).build()
InterstitialAd.load(request, object : AdLoadCallback<InterstitialAd> {
    override fun onAdLoaded(ad: InterstitialAd) {
        interstitialAd = ad
    }
    override fun onAdFailedToLoad(error: LoadAdError) {
        interstitialAd = null
    }
})
```

### 3.2 Displaying

Show the ad and configure callback listeners:

```kotlin
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback

interstitialAd?.adEventCallback = object : InterstitialAdEventCallback {
    override fun onAdDismissedFullScreenContent() {
        interstitialAd = null
        // Reload ad
    }
    override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
        interstitialAd = null
    }
}
interstitialAd?.show(activity)
```

---

## 4. Rewarded Ads (`RewardedAdManager`)

### 4.1 Loading & Showing

```kotlin
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.OnUserEarnedRewardListener

RewardedAd.load(adRequest, object : AdLoadCallback<RewardedAd> {
    override fun onAdLoaded(ad: RewardedAd) {
        rewardedAd = ad
    }
})

// Showing the ad
rewardedAd?.adEventCallback = object : RewardedAdEventCallback {
    override fun onAdDismissedFullScreenContent() {
        rewardedAd = null
    }
}
rewardedAd?.show(activity) { reward ->
    // User earned reward
}
```
