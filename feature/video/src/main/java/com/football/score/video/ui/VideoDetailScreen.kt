package com.football.score.video.ui

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.LaunchedEffect
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.LocalAnalyticsHelper

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VideoDetailScreen(
    videoId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val analyticsHelper = LocalAnalyticsHelper.current
    
    LaunchedEffect(videoId) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "video|$videoId"))
            )
        )
    }

    BackHandler {
        onBack()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    setBackgroundColor(android.graphics.Color.BLACK)
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                            Log.d("YoutubePlayerWeb", consoleMessage?.message() ?: "Empty console message")
                            return true
                        }
                    }
                    webViewClient = WebViewClient()
                }
            },
            update = { webView ->
                val currentVideoId = webView.getTag(com.football.score.video.R.id.video_id_tag) as? String
                if (currentVideoId != videoId) {
                    val htmlData = """
                        <!DOCTYPE html>
                        <html>
                        <head>
                          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                          <meta name="referrer" content="strict-origin-when-cross-origin">
                          <style type="text/css">
                            html, body {
                                height: 100%;
                                width: 100%;
                                margin: 0;
                                padding: 0;
                                background-color: #000000;
                                overflow: hidden;
                                position: fixed;
                            }
                          </style>
                          <script defer src="https://www.youtube.com/iframe_api"></script>
                        </head>
                        <body>
                          <div id="player"></div>
                          
                          <script type="text/javascript">
                          var player;
                          function onYouTubeIframeAPIReady() {
                            console.log("IFrame API Ready fired!");
                            player = new YT.Player('player', {
                              height: '100%',
                              width: '100%',
                              videoId: '$videoId',
                              playerVars: {
                                'playsinline': ${if (isLandscape) 0 else 1},
                                'autoplay': 1,
                                'controls': 1,
                                'rel': 0,
                                'modestbranding': 1,
                                'enablejsapi': 1,
                                'origin': 'https://com.football.score.app',
                                'widget_referrer': 'https://com.football.score.app'
                              },
                              events: {
                                'onReady': function(event) { 
                                    console.log("Player ON READY fired - attempting to auto-play.");
                                    event.target.playVideo(); 
                                },
                                'onError': function(event) {
                                    console.log("Player error Code: " + event.data);
                                },
                                'onStateChange': function(event) {
                                    console.log("Player State Change: " + event.data);
                                }
                              }
                            });
                          }
                          </script>
                        </body>
                        </html>
                    """.trimIndent()
                    Log.d("YoutubePlayerContent", htmlData)
                    webView.setTag(com.football.score.video.R.id.video_id_tag, videoId)
                    webView.loadDataWithBaseURL(
                        "https://com.football.score.app",
                        htmlData,
                        "text/html",
                        "utf-8",
                        null
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Video Detail (Light Mode)", showBackground = true)
@Preview(name = "Video Detail (Dark Mode)", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun VideoDetailScreenPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.background) {
            VideoDetailScreen(
                videoId = "dQw4w9WgXcQ", // Dummy YouTube ID
                onBack = {},
            )
        }
    }
}
