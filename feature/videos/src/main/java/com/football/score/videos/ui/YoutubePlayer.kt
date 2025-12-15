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
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import designsystem.component.ThemePreviews
import timber.log.Timber
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalDensity



@Composable
fun ReelScreen(  onBack: (() -> Unit)? = null) {
    val videoIds = listOf( "YQ6uqXs7kfc","6Lqk7dzewkw","37axzrMbYEg","8CmWHuGqOJg","Noqaz0Ic6ps","a5LfwtR1cGA","nrqrZv7GCmQ","lWv9A2J68cw" ) // Replace with actual IDs if needed

    PagerReel(
        videoIds = videoIds,
        onBack = onBack
    )
}

@Composable
fun PagerReel(
    videoIds: List<String>,  onBack: (() -> Unit)? = null, videoViewModel: VideoViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState{
        videoIds.size
    }

    VerticalPager (
        state =  pagerState,
        modifier = Modifier.fillMaxSize()
    ) { page ->
        YouTubePlayerEnhanced(
            onBack = onBack,
            videoId = videoIds[page]
        )
    }
}


@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubePlayerEnhanced(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    videoId: String? = null
) {
    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) } // Local error for WebView/Player issues
    val screenHeightPx = getScreenHeightInPx()

    Timber.tag("YouTubePlayerEnhanced: ").e(screenHeightPx.toString())
    // Or if videoId is a simple property that might change:
    // val videoIdFromViewModel = videoViewModel.videoRoute.videoId
  // Assuming VideoDetailRoute has a 'videoId' property
    Box(
        modifier = modifier
            .fillMaxSize()
    ) { // Consider MaterialTheme.colors.surface

        when {
            videoId?.isBlank() == true -> {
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
                            settings.domStorageEnabled = true
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.setSupportMultipleWindows(true)
                            settings.javaScriptCanOpenWindowsAutomatically = true



                            webChromeClient = object : WebChromeClient() {
                                override fun onShowCustomView(
                                    view: View?,
                                    callback: CustomViewCallback?
                                ) {
                                    (context as? Activity)?.apply {
                                        requestedOrientation =
                                            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
                                    }
                                    super.onShowCustomView(view, callback)
                                }

                                override fun onHideCustomView() {
                                    (context as? Activity)?.apply {
                                        requestedOrientation =
                                            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                        window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
                                    }
                                    super.onHideCustomView()
                                }
                            }

                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false
                                    Timber.e("YouTubePlayer WebView Loaded")
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    super.onReceivedError(view, request, error)
                                    Timber.e("YouTubePlayer WebView error: ${error?.errorCode} - ${error?.description}")
                                    isLoading = false
                                    hasError = true
                                }
                            }
                        }
                    },
                    update = { webView ->
                        if (videoId?.isNotBlank() == true) {
                            isLoading = true
                            hasError = false
                            webView.loadDataWithBaseURL(
                                "https://www.youtube.com",
                                generateYouTubeHtml(videoId, screenHeightPx),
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

        if (isLoading && videoId?.isNotBlank() == true) { // Show loader only if videoId is present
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

private fun generateYouTubeHtml(videoId: String, screenHeightPx: Float): String {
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
                    height: ${screenHeightPx}px;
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
                        height: '100%',
                        width: '${screenHeightPx}px',
                        videoId: '$videoId',
                        playerVars: {
                            autoplay: 1,
                            playsinline: 0,
                            modestbranding: 1,
                            rel: 0,
                            fs: 1,
                            controls: 1
                        },
                        events: {
                            'onReady': onPlayerReady,
                            'onStateChange': onPlayerStateChange,
                            'onFullscreenChange': onPlayerFullscreenChange
                        }
                    });
                }

                function onPlayerReady(event) {
                    event.target.playVideo();
                }

                function onPlayerStateChange(event) {
                    // Optional: Handle player state changes
                }

                function onPlayerFullscreenChange() {
                    if (player.isFullscreen()) {
                        Android.onFullScreenChange(true);
                    } else {
                        Android.onFullScreenChange(false);
                    }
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
fun getScreenHeightInPx(): Float {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    return remember(windowInfo, density) {
        (density.density * windowInfo.containerSize.height) / 7
    }
}

@ThemePreviews
@Composable
fun YouTubePlayerEnhancedPreview() {

    YouTubePlayerEnhanced(
        videoId = "lWv9A2J68cw"
    )
}