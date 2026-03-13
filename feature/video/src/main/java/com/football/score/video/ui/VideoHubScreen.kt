package com.football.score.video.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.MutableState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.football.common.R
import com.football.model.YoutubeVideo
import com.football.score.video.ui.component.YoutubePlayerComponent
import kotlinx.coroutines.launch
import android.annotation.SuppressLint
import android.content.res.Configuration
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

@Composable
fun VideoHubScreen(
    videoViewModel: VideoViewModel = hiltViewModel(key = "VideoHubViewModel"),
    onVideoClick: (String) -> Unit
) {
    val shortsUiState by videoViewModel.shortsUiState.collectAsStateWithLifecycle()
    val hubUiState by videoViewModel.hubUiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        videoViewModel.fetchShorts("trending", "global", query = "football shorts")
        videoViewModel.fetchVideoHub()
    }

    VideoHubScreenContent(
        shortsUiState = shortsUiState,
        hubUiState = hubUiState,
        onVideoClick = onVideoClick
    )
}

@Composable
fun VideoHubScreenContent(
    shortsUiState: VideoUiState,
    hubUiState: HubUiState,
    onVideoClick: (String) -> Unit
) {
    val tabs = listOf(stringResource(R.string.video), stringResource(R.string.shorts))
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 0
        ) { index ->
            when (index) {
                0 -> {
                    // Video Tab: Categorized Feed
                    VideoHubContent(
                        uiState = hubUiState,
                        onVideoClick = onVideoClick
                    )
                }
                1 -> {
                    // Shorts Tab: Vertical feed of shorts
                    ShortsFeed(
                        uiState = shortsUiState,
                        onVideoClick = onVideoClick,
                        isTabActive = pagerState.currentPage == 1
                    )
                }
            }
        }

        // Overlay Tabs centered at the top
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, title ->
                val isSelected = pagerState.currentPage == index
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                    modifier = Modifier
                        .clickable {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun VideoHubContent(
    uiState: HubUiState,
    onVideoClick: (String) -> Unit
) {
    val listState = rememberLazyListState()
    rememberCoroutineScope()

    AnimatedContent(
        targetState = uiState,
        label = "HubStateAnimation",
        modifier = Modifier.fillMaxSize()
    ) { state ->
        when (state) {
            is HubUiState.Loading -> {
                VideoHubLoadingSkeleton()
            }
            is HubUiState.Success -> {
                val categories = state.categories.filter { it.value.isNotEmpty() }.keys.toList()
                if (categories.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "No videos available at the moment.", color = Color.White)
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(top = 110.dp) // Space for top tabs
                    ) {
                        // Category Sections
                        itemsIndexed(
                            items = categories,
                            key = { _, category -> category } // Use category name as key
                        ) { _, category ->
                            val videos = state.categories[category] ?: emptyList()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 24.dp)
                            ) {
                                Text(
                                    text = category.uppercase(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                                )
                                
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(
                                        items = videos,
                                        key = { it.videoId } // Use videoId as key for efficient recomposition
                                    ) { video ->
                                        YoutubePlayerComponent(
                                            video = video,
                                            modifier = Modifier.width(260.dp),
                                            onVideoClick = onVideoClick
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            is HubUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = state.message, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun VideoHubLoadingSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(top = 110.dp)
    ) {
        repeat(5) { // Show 3 fake category rows
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                // Fake Header
                Box(
                    modifier = Modifier
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                        .height(20.dp)
                        .width(150.dp)
                        .background(Color.DarkGray.copy(alpha = 0.5f), shape = MaterialTheme.shapes.small)
                )
                
                // Fake Horizontal List
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    repeat(2) { // 2 items visible on screen usually
                        Box(
                            modifier = Modifier
                                .width(260.dp)
                                .aspectRatio(16f / 9f)
                                .background(Color.DarkGray.copy(alpha = 0.5f), shape = MaterialTheme.shapes.medium)
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun ShortsFeed(
    uiState: VideoUiState,
    onVideoClick: (String) -> Unit,
    isTabActive: Boolean
) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (uiState is VideoUiState.Success) {
            val videos = uiState.videos
            if (videos.isNotEmpty()) {
                val pagerState = rememberPagerState(pageCount = { videos.size })
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    beyondViewportPageCount = 1
                ) { index ->
                    val video = videos[index]
                    val isSelected = pagerState.currentPage == index
                    
                    ShortPlayerItem(
                        videoId = video.videoId,
                        thumbnailUrl = video.thumbnailUrl,
                        title = video.title,
                        isSelected = isSelected,
                        isTabActive = isTabActive,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Text(
                    text = "No shorts found",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )
            }
        } else if (uiState is VideoUiState.Loading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color.White
            )
        } else if (uiState is VideoUiState.Error) {
            Text(
                text = "Error loading Shorts",
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ShortPlayerItem(
    videoId: String,
    thumbnailUrl: String?,
    title: String,
    isSelected: Boolean,
    isTabActive: Boolean,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Reference to the WebView to control it from Lifecycle events
    val playerWebView = remember { mutableStateOf<WebView?>(null) }

    // Aggressive playback control
    LaunchedEffect(isSelected, isTabActive) {
        val web = playerWebView.value
        if (!isSelected || !isTabActive) {
            web?.evaluateJavascript("if(window.player && typeof window.player.pauseVideo === 'function') { window.player.pauseVideo(); }", null)
        } else {
            web?.evaluateJavascript("if(window.player && typeof window.player.playVideo === 'function') { window.player.playVideo(); }", null)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val web = playerWebView.value
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    web?.evaluateJavascript("if(window.player && typeof window.player.pauseVideo === 'function') { window.player.pauseVideo(); }", null)
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (isSelected && isTabActive) {
                        web?.evaluateJavascript("if(window.player && typeof window.player.playVideo === 'function') { window.player.playVideo(); }", null)
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            playerWebView.value?.evaluateJavascript("if(window.player && typeof window.player.pauseVideo === 'function') { window.player.pauseVideo(); }", null)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (isSelected && isTabActive) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            mediaPlaybackRequiresUserGesture = false
                        }
                        webChromeClient = object : WebChromeClient() {}
                        webViewClient = WebViewClient()
                        playerWebView.value = this
                    }
                },
                update = { view ->
                    val webView = view as? WebView
                    playerWebView.value = webView
                    val currentVideoId = webView?.getTag(com.football.score.video.R.id.video_id_tag) as? String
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
                                    window.player = event.target;
                                    event.target.playVideo(); 
                                },
                                'onStateChange': function(event) {
                                  // Sync window.player on any state change just in case
                                  window.player = event.target;
                                }
                              }
                            });
                          }
                          </script>
                        </body>
                        </html>
                    """.trimIndent()
                        webView?.setTag(com.football.score.video.R.id.video_id_tag, videoId)
                        webView?.loadDataWithBaseURL(
                            "https://com.football.score.app",
                            htmlData,
                            "text/html",
                            "utf-8",
                            null
                        )
                    }

                    // Playback is primarily handled by the LaunchedEffect/DisposableEffect
                    // but we keep this as a secondary sync point
                    if (isTabActive && isSelected) {
                        (view as? WebView)?.evaluateJavascript("if(window.player && typeof window.player.playVideo === 'function') { window.player.playVideo(); }", null)
                    } else {
                        (view as? WebView)?.evaluateJavascript("if(window.player && typeof window.player.pauseVideo === 'function') { window.player.pauseVideo(); }", null)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(thumbnailUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VideoHubScreenPreview() {
    MaterialTheme {
        VideoHubScreenContent(
            shortsUiState = VideoUiState.Loading,
            hubUiState = HubUiState.Loading,
            onVideoClick = {}
        )
    }
}

// --- Comprehensive Previews for VideoHubContent ---

private val sampleCategories = mapOf(
    "Latest Highlights" to listOf(
        YoutubeVideo("1", "Amazing Goal", "https://example.com/thumb1.jpg", "2024-03-01", "Highlight 1"),
        YoutubeVideo("2", "Great Save", "https://i.ytimg.com/vi/i4bRKhYCB2k/hqdefault.jpg", "2024-03-01", "Highlight 2")
    ),
    "Premier League" to listOf(
        YoutubeVideo("3", "Match Recap", "https://i.ytimg.com/vi/i4bRKhYCB2k/hqdefault.jpg", "2024-03-01", "PL 1")
    )
)

@Preview(name = "Light Mode - Success", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode - Success", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun VideoHubContentSuccessPreview() {
    MaterialTheme {
        VideoHubContent(
            uiState = HubUiState.Success(sampleCategories),
            onVideoClick = {}
        )
    }
}

@Preview(name = "Light Mode - Loading", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode - Loading", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun VideoHubContentLoadingPreview() {
    MaterialTheme {
        VideoHubContent(
            uiState = HubUiState.Loading,
            onVideoClick = {}
        )
    }
}

@Preview(name = "Light Mode - Error", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode - Error", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun VideoHubContentErrorPreview() {
    MaterialTheme {
        VideoHubContent(
            uiState = HubUiState.Error("Network calculation failed."),
            onVideoClick = {}
        )
    }
}

@Preview(name = "Light Mode - Empty", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode - Empty", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun VideoHubContentEmptyPreview() {
    MaterialTheme {
        VideoHubContent(
            uiState = HubUiState.Success(
                mapOf("Empty League" to emptyList()) 
            ),
            onVideoClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ShortsFeedSuccessPreview() {
    MaterialTheme {
        ShortsFeed(
            uiState = VideoUiState.Success(
                listOf(
                    YoutubeVideo("1", "Short 1", "https://example.com/thumb1.jpg", "2024-03-01", "Channel 1"),
                    YoutubeVideo("2", "Short 2", "https://example.com/thumb2.jpg", "2024-03-01", "Channel 2")
                )
            ),
            onVideoClick = {},
            isTabActive = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ShortsFeedLoadingPreview() {
    MaterialTheme {
        ShortsFeed(
            uiState = VideoUiState.Loading,
            onVideoClick = {},
            isTabActive = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ShortsFeedErrorPreview() {
    MaterialTheme {
        ShortsFeed(
            uiState = VideoUiState.Error("Failed to fetch Shorts"),
            onVideoClick = {},
            isTabActive = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ShortPlayerItemPreview() {
    MaterialTheme {
        ShortPlayerItem(
            videoId = "dQw4w9WgXcQ",
            thumbnailUrl = "https://img.youtube.com/vi/dQw4w9WgXcQ/0.jpg",
            title = "Preview Short",
            isSelected = false,
            isTabActive = true
        )
    }
}
