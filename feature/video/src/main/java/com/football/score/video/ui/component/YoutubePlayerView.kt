package com.football.score.video.ui.component

import android.annotation.SuppressLint
import android.util.Log
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YoutubePlayerView(
    videoId: String,
    modifier: Modifier = Modifier,
    onPlayerStateChange: (Int) -> Unit = {},
    onPlayerError: (Int) -> Unit = {}
) {
    val configuration = LocalConfiguration.current
    val isLandscape =
        configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val playerWebView = remember { mutableStateOf<WebView?>(null) }

    class VideoAnalyticsBridge {
        @android.webkit.JavascriptInterface
        fun onPlayerStateChange(state: Int) {
            onPlayerStateChange(state)
        }

        @android.webkit.JavascriptInterface
        fun onPlayerError(error: Int) {
            onPlayerError(error)
        }
    }

    val bridge = remember { VideoAnalyticsBridge() }

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(android.graphics.Color.BLACK)
                addJavascriptInterface(bridge, "AndroidBridge")
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                        Log.d(
                            "YoutubePlayerWeb",
                            consoleMessage?.message() ?: "Empty console message"
                        )
                        return true
                    }
                }
                webViewClient = WebViewClient()
                playerWebView.value = this
            }
        },
        update = { webView ->
            val currentVideoId =
                webView.getTag(com.football.score.video.R.id.video_id_tag) as? String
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
                                event.target.playVideo(); 
                            },
                            'onError': function(event) {
                                if(window.AndroidBridge) window.AndroidBridge.onPlayerError(event.data);
                            },
                            'onStateChange': function(event) {
                                if(window.AndroidBridge) window.AndroidBridge.onPlayerStateChange(event.data);
                            }
                          }
                        });
                      }
                      </script>
                    </body>
                    </html>
                """.trimIndent()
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
        modifier = modifier.fillMaxSize()
    )

    DisposableEffect(Unit) {
        onDispose {
            playerWebView.value?.let { web ->
                web.stopLoading()
                web.loadUrl("about:blank")
                web.removeAllViews()
                web.clearHistory()
                web.destroy()
            }
            playerWebView.value = null
        }
    }
}
