package com.football.score.videos.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import designsystem.component.ThemePreviews
import timber.log.Timber

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubePlayerEnhanced(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    videoViewModel: VideoViewModel = hiltViewModel()
) {
    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) } // Local error for WebView/Player issues
    val currentVideoRoute by videoViewModel.videoRoute.collectAsStateWithLifecycle()
    val screenHeightPx = getScreenHeightInPx()

    Log.e("YouTubePlayerEnhanced: ",screenHeightPx.toString() )
    // Or if videoId is a simple property that might change:
    // val videoIdFromViewModel = videoViewModel.videoRoute.videoId
    val videoIdFromViewModel = currentVideoRoute.videoId // Assuming VideoDetailRoute has a 'videoId' property
    Box(
        modifier = modifier
            .fillMaxSize()
    ) { // Consider MaterialTheme.colors.surface

        when {
            videoIdFromViewModel.isBlank() -> {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Video not available.", color = Color.White) // Use stringResource
                }
            }

            hasError -> {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Error", // Example
                        color = Color.White // Consider MaterialTheme.colors.onError
                    )
                    Button(onClick = {
                        hasError = false
                        isLoading = true // Trigger reload via update block
                    }) {
                        Text("Retry") // Example
                    }
                }
            }

            else -> {
                AndroidView(
                    factory = { context ->
                        WebView(context).apply {
                            settings.javaScriptEnabled = true
                            settings.pluginState = WebSettings.PluginState.ON
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true

                            // Important for background color consistency before HTML loads
                            webChromeClient = object : WebChromeClient() {
                                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                    (context as? Activity)?.apply {
                                        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
                                    }
                                    super.onShowCustomView(view, callback)
                                }

                                override fun onHideCustomView() {
                                    (context as? Activity)?.apply {
                                        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                        window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
                                    }
                                    super.onHideCustomView()
                                }
                            }

                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    // Consider JS interface to confirm player readiness
                                    isLoading = false
                                    Timber.e(
                                        "YouTubePlayer WebView Loaded: "
                                    )
                                }


                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    super.onReceivedError(view, request, error)
                                    Timber.e(
                                        "YouTubePlayer WebView error: ${error?.errorCode} - ${error?.description}"
                                    )
                                    isLoading = false
                                    hasError = true
                                }
                            }
                        }
                    },
                    update = { webView ->
                        // This will be called when videoIdFromViewModel changes if it's a state
                        // or if the Composable recomposes with a new value.
                        if (videoIdFromViewModel.isNotBlank()) {
                            isLoading = true // Show loader for new video
                            hasError = false // Reset error state for new attempt
                            Timber.e(
                                "YouTubePlayer WebView loadDataWithBaseURL: "
                            )
                            webView.loadDataWithBaseURL(
                                "https://www.youtube.com",// Base URL is important for iframe API
                                generateYouTubeHtml(videoIdFromViewModel,screenHeightPx),
                                "text/html",
                                "utf-8",
                                null
                            )
                        }
                    },
                    onRelease = { webView ->
                        webView.stopLoading()
                        webView.destroy()
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (isLoading && videoIdFromViewModel.isNotBlank()) { // Show loader only if videoId is present
            CircularProgressIndicator(
                color = Color.White, // Consider MaterialTheme.colors.primary
                modifier = Modifier.align(Alignment.Center)
            )
        }


        IconButton(
            onClick = {
                onBack?.invoke()
            },
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.TopStart)
                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "", // Example
                tint = Color.White
            )
        }

    }
}

private fun generateYouTubeHtml(videoId: String, screenHeightPx: Int): String {
    return """
   <!DOCTYPE html>
<html style="margin:0;padding:0; height:100%; width:100%;background:black;">
<head>
<meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <style>
    html, body {
      margin: 0;
      padding: 0;
      background-color: black;
    }

    #player {
      height: 100%; /* or use 100% for full screen */
      width: 100%;
      background-color: black;
    }
  </style>
  <script>
    var tag = document.createElement('script');
    tag.src = "https://www.youtube.com/iframe_api";
    var firstScriptTag = document.getElementsByTagName('script')[0];
    firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

    var player;
    function onYouTubeIframeAPIReady() {
      player = new YT.Player('player', {
        height: '${screenHeightPx}',
        width: '100%',
        videoId: '$videoId', // Replace with your variable dynamically in Kotlin
        playerVars: {
          autoplay: 1,
          playsinline: 1,
          modestbranding: 1,
          rel: 0,
          fs: 1,
          controls: 1
        }
      });
    }
  </script>
</head>
<body>
  <div id="player"></div>
</body>
</html>

    """.trimIndent()
}

@Composable
fun getScreenHeightInPx(): Int {
    val context = LocalContext.current
    return remember {
        context.resources.displayMetrics.heightPixels
    }
}
@ThemePreviews
@Composable
fun YouTubePlayerEnhancedPreview() {
    val videoViewModel = VideoViewModel(
        savedStateHandle = SavedStateHandle(mapOf("videoId" to "dQw4w9WgXcQ")) // Example videoId
    )
    YouTubePlayerEnhanced(
        videoViewModel = videoViewModel
    )
}