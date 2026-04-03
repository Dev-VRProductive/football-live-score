package com.football.score.more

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import designsystem.component.FootImage
import designsystem.theme.FootballTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.tooling.preview.Preview

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecureWebViewScreen(onBack: () -> Unit, webViewModel: WebPageViewModel = hiltViewModel()) {
    WebViewContent(
        webInfo = webViewModel.webInfo,
        onBack = onBack
    )
}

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
                            padding: 16px; 
                            color: $textColorHtml; 
                            background-color: transparent;
                        }
                        img { max-width: 100%; height: auto; border-radius: 8px; }
                        h1, h2, h3, h4, h5, h6 { color: $accentColorHtml; }
                        a { color: $accentColorHtml; }
                    </style>
                </head>
                <body>
                    $headerSpacer
                    $content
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
                    IconButton(onClick = {
                        if (canGoBack) {
                            webView.goBack()
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (hasImage) {
                        MaterialTheme.colorScheme.surface.copy(alpha = (1f - imageAlpha).coerceIn(0f, 1f))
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
                    .padding(top = if (hasImage) 0.dp else padding.calculateTopPadding())
            )
        }
    }
}


// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "WebView Loading (Light)", showBackground = true)
@Preview(name = "WebView Loading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewScreenPreview() {
    FootballTheme {
        Surface {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Article Title") },
                        navigationIcon = {
                            IconButton(onClick = {}) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                    )
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(MaterialTheme.colorScheme.surface)
                )
            }
        }
    }
}
