package com.football.ui

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import designsystem.component.CircleIconButtonDefaults
import designsystem.component.FootImage

/**
 * Shared in core:ui (not :feature:more) because :feature:news also renders a WebView content
 * screen (for article bodies) and previously had to depend on the more feature module directly
 * just to reuse this one composable. The ViewModel-coupled wrapper (SecureWebViewScreen) stays
 * in :feature:more since that one is genuinely feature-specific.
 */
@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewContent(
    webInfo: com.football.common.extensions.WebRoute,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val hasImage = !webInfo.imageUrl.isNullOrBlank()
    val hasContent = !webInfo.content.isNullOrBlank()

    var scrollY by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }

    val imageAlpha by remember(hasImage) {
        derivedStateOf {
            if (!hasImage) 0f
            else (1f - (scrollY.toFloat() / 600f)).coerceIn(0f, 1f)
        }
    }

    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary

    fun Color.toHex(): String = String.format("#%06X", 0xFFFFFF and (this.value shr 32).toInt())

    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

            setOnScrollChangeListener { _, _, y, _, _ ->
                scrollY = y
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val allowedHost = "format11.com"
                    return request?.url?.host?.contains(allowedHost) != true
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    canGoBack = view?.canGoBack() ?: false
                }
            }

            setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
    }

    LaunchedEffect(webInfo, surfaceColor, onSurfaceColor) {
        val content = webInfo.content
        if (!content.isNullOrBlank()) {
            val headerSpacer = if (hasImage) "<div style='height: 250px;'></div>" else ""
            val textColorHtml = onSurfaceColor.toHex()
            val accentColorHtml = primaryColor.toHex()

            val styledContent = """
                <html>
                <head>
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <style>
                        body { 
                            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; 
                            line-height: 1.6; 
                            padding: 16px 16px 80px 16px; 
                            color: $textColorHtml; 
                            background-color: transparent;
                        }
                        img { max-width: 100%; height: auto; border-radius: 8px; }
                        ${if (hasImage) "figure, picture, .lead-image, img:first-of-type { display: none !important; }" else ""}
                        .key-takeaways {
                            background: rgba(128, 128, 128, 0.08);
                            border-left: 3px solid $accentColorHtml;
                            border-radius: 8px;
                            padding: 12px 16px;
                            margin: 12px 0 18px 0;
                        }
                        .key-takeaways h4 {
                            margin: 0 0 8px 0;
                            font-size: 13px;
                            font-weight: 700;
                            text-transform: uppercase;
                            letter-spacing: 0.5px;
                            color: $accentColorHtml;
                        }
                        .key-takeaways ul {
                            margin: 0;
                            padding-left: 18px;
                        }
                        .key-takeaways li {
                            margin-bottom: 6px;
                            font-size: 14px;
                            line-height: 1.45;
                        }
                        h1, h2, h3, h4, h5, h6 { color: $accentColorHtml; }
                        a { color: $accentColorHtml; }
                    </style>
                </head>
                <body>
                    $headerSpacer
                    $content
                    <div style='height: 80px; clear: both;'></div>
                </body>
                </html>
            """.trimIndent()
            webView.loadDataWithBaseURL(webInfo.url, styledContent, "text/html", "UTF-8", null)
        } else {
            webView.loadUrl(webInfo.url)
        }
    }

    BackHandler(enabled = canGoBack) {
        webView.goBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val titleAlpha = if (hasImage) (1f - imageAlpha).coerceIn(0f, 1f) else 1f
                    Text(
                        text = webInfo.title,
                        modifier = Modifier.graphicsLayer { alpha = titleAlpha }
                    )
                },
                navigationIcon = {
                    // Over the article image the default dark tint keeps the white arrow
                    // legible; on the plain bar a faint dark tint wouldn't, so blend to a
                    // light circle with a dark arrow as the image scrolls away.
                    designsystem.component.BackItem(
                        onBack = {
                            if (canGoBack) {
                                webView.goBack()
                            } else {
                                onBack()
                            }
                        },
                        containerColor = lerp(
                            onSurfaceColor.copy(alpha = 0.08f),
                            CircleIconButtonDefaults.ContainerColor,
                            imageAlpha
                        ),
                        contentColor = lerp(
                            onSurfaceColor,
                            CircleIconButtonDefaults.ContentColor,
                            imageAlpha
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (hasImage) {
                        MaterialTheme.colorScheme.surface.copy(
                            alpha = (1f - imageAlpha).coerceIn(
                                0f,
                                1f
                            )
                        )
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            if (hasImage) {
                FootImage(
                    url = webInfo.imageUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .graphicsLayer {
                            alpha = imageAlpha
                            translationY = -scrollY.toFloat() * 0.4f
                        },
                    contentScale = ContentScale.Crop
                )
            }

            AndroidView(
                factory = { webView },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = if (hasImage) 0.dp else padding.calculateTopPadding(),
                        bottom = padding.calculateBottomPadding()
                    )
            )
        }
    }
}
