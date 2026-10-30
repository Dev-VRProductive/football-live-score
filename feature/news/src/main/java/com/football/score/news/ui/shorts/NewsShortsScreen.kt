package com.football.score.news.ui.shorts

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.core.content.ContextCompat
import com.football.model.NewsShortsItem
import com.football.model.NewsViewMode
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import com.football.common.result.Result
import com.football.model.AdUnit
import com.football.model.News
import com.football.score.app.ads.ui.FormatAd
import designsystem.component.FootImage
import designsystem.theme.FootballTheme
import java.time.Duration
import java.time.OffsetDateTime

@Composable
fun NewsShortsScreen(
    modifier: Modifier = Modifier,
    shortsItems: List<NewsShortsItem>,
    viewState: Result<*>?,
    onLoadMore: () -> Unit,
    navigateToNews: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) {
        val targetAdUnitId = if (com.football.score.app.ads.util.AdConfig.isDebug) {
            "ca-app-pub-3940256099942544/2247696110"
        } else {
            "ca-app-pub-1480118359142929/7931865799"
        }
        com.football.score.app.ads.manager.NativeAdManager.loadAd(context, targetAdUnitId)
    }

    val failedAdIds = remember { mutableStateListOf<String>() }
    val displayItems = remember(shortsItems, failedAdIds.toList()) {
        shortsItems.filter { item ->
            when (item) {
                is NewsShortsItem.Article -> true
                is NewsShortsItem.Ad -> !failedAdIds.contains(item.id)
            }
        }
    }

    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (displayItems.isNotEmpty()) {
            val pagerState = rememberPagerState(pageCount = { displayItems.size })

            // Auto-load more when user swipes close to the end
            LaunchedEffect(pagerState.currentPage, displayItems.size) {
                if (pagerState.currentPage >= displayItems.size - 3) {
                    onLoadMore()
                }
            }

            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
                key = { pageIndex ->
                    if (pageIndex < displayItems.size) {
                        when (val itm = displayItems[pageIndex]) {
                            is NewsShortsItem.Article -> itm.data.id ?: pageIndex.toString()
                            is NewsShortsItem.Ad -> itm.id
                        }
                    } else {
                        pageIndex.toString()
                    }
                }
            ) { index ->
                // Inshorts Card-Deck Stack & Reveal:
                // position:
                //  0.0f  = Currently active resting card
                // < 0.0f = Top card exiting upwards off-screen
                // > 0.0f = Bottom card emerging from underneath in the deck
                val position = (index - pagerState.currentPage) - pagerState.currentPageOffsetFraction

                val cardModifier = Modifier
                    .fillMaxSize()
                    .zIndex(if (position <= 0f) 1f else 0f) // Keep top card above bottom card
                    .graphicsLayer {
                        if (position < -1f || position > 1f) {
                            alpha = 0f
                        } else if (position <= 0f) {
                            // --- TOP / EXITING CARD ---
                            // Slides upwards off-screen tracking the swipe gesture naturally.
                            // Stays completely flat and crisp for 100% reading legibility.
                            translationY = 0f
                            scaleX = 1f
                            scaleY = 1f
                            alpha = 1f
                            shadowElevation = 16f * density // Tactile card shadow over the underlying card
                        } else {
                            // --- BOTTOM / INCOMING CARD ---
                            // Counteract 82% of translation so it rests stacked underneath in the deck
                            translationY = -position * size.height * 0.82f

                            // Gentle scale-up from 93% to 100% as the top card lifts away
                            val scale = (0.93f + 0.07f * (1f - position)).coerceIn(0.93f, 1f)
                            scaleX = scale
                            scaleY = scale

                            // Smooth illumination from 0.65 to 1.0 (tactile card reveal without harsh cut)
                            alpha = (0.65f + 0.35f * (1f - position)).coerceIn(0f, 1f)
                            shadowElevation = 0f
                        }
                    }

                val item = displayItems.getOrNull(index) ?: return@VerticalPager
                when (item) {
                    is NewsShortsItem.Article -> {
                        NewsShortsCard(
                            newsData = item.data,
                            onReadMore = {
                                navigateToNews(item.data.id.orEmpty())
                            },
                            modifier = cardModifier
                        )
                    }

                    is NewsShortsItem.Ad -> {
                        NewsShortsAdCard(
                            adUnit = item.adUnit,
                            modifier = cardModifier,
                            onAdFailed = {
                                coroutineScope.launch {
                                    val isCurrentlyActive = pagerState.currentPage == index
                                    if (isCurrentlyActive && index < displayItems.lastIndex) {
                                        // Smoothly scroll forward to the next article if user is currently looking at this failed ad
                                        pagerState.animateScrollToPage(index + 1)
                                        delay(300)
                                    }
                                    if (!failedAdIds.contains(item.id)) {
                                        failedAdIds.add(item.id)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        } else if (viewState is Result.Loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else if (viewState is Result.Error) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Failed to load shorts. Please try again.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun rememberAppIconPainter(context: Context): Painter? {
    return remember(context) {
        try {
            val drawable = ContextCompat.getDrawable(context, com.football.common.R.mipmap.ic_launcher)
            if (drawable != null) {
                val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: 96
                val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: 96
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                BitmapPainter(bitmap.asImageBitmap())
            } else null
        } catch (_: Exception) {
            null
        }
    }
}

/**
 * Full-screen InShorts style card.
 * - Top ~38% image with Format Trademark badge and share button
 * - Clean title, time/source attribution, and full content (scrollable if needed)
 * - Simple text "Read full story →" CTA
 */
@Composable
fun NewsShortsCard(
    newsData: News.Data,
    onReadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary

    // Extract full text cleanly from content or description
    val cleanContent = remember(newsData.description, newsData.content) {
        val desc = newsData.description?.let { HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim() } ?: ""
        val cont = newsData.content?.let { HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim() } ?: ""
        val merged = when {
            cont.isNotBlank() && desc.isNotBlank() -> {
                if (cont.contains(desc, ignoreCase = true)) cont
                else if (desc.contains(cont, ignoreCase = true)) desc
                else if (cont.length > desc.length) cont
                else "$desc\n\n$cont"
            }
            cont.isNotBlank() -> cont
            desc.isNotBlank() -> desc
            else -> ""
        }
        merged.replace(Regex("\n{3,}"), "\n\n").trim()
    }

    val relativeTime = remember(newsData.publishedAt) {
        formatShortsTime(newsData.publishedAt)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(surfaceColor)
    ) {
        // --- 1. COVER IMAGE AREA (~38% of screen) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.38f)
                .background(Color.Black)
        ) {
            if (!newsData.image.isNullOrBlank()) {
                FootImage(
                    url = newsData.image!!,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Newspaper,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(72.dp)
                    )
                }
            }

            // Dark gradient scrim overlay at the bottom of the image for seamless readability
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, surfaceColor)
                        )
                    )
            )

            // Top Format App Trademark Badge & Share action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Official Format Trademark badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.7f),
                    contentColor = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val appIcon = rememberAppIconPainter(context)
                        if (appIcon != null) {
                            Image(
                                painter = appIcon,
                                contentDescription = "Format",
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = "FORMAT",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            ),
                            color = Color.White
                        )
                    }
                }

                // Share button
                IconButton(
                    onClick = {
                        shareArticle(context, newsData.title)
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.Black.copy(alpha = 0.65f), shape = CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // --- 2. TEXT CONTENT AREA (Fixed, Non-scrolling) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.62f)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Source & Relative time row (e.g. "32m ago • Daily Mail")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = relativeTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = onSurface.copy(alpha = 0.55f),
                    fontWeight = FontWeight.Medium
                )
                if (!newsData.source.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(onSurface.copy(alpha = 0.35f))
                    )
                    Text(
                        text = newsData.source!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = onSurface.copy(alpha = 0.55f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Headline / Title (Max 3 lines)
            Text(
                text = newsData.title ?: "-",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 19.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Full story content (wraps height naturally to fill available space, no artificial line limit)
            Text(
                text = if (cleanContent.isNotBlank()) cleanContent else "Tap below to read the complete coverage of this story.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 14.5.sp,
                    lineHeight = 21.sp
                ),
                color = onSurface.copy(alpha = 0.85f),
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Simple text CTA in vibrant Format Green
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onReadMore() }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Read full story",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00B04F),
                        fontSize = 15.sp
                    )
                )
                Spacer(modifier = Modifier.width(5.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Read full story",
                    tint = Color(0xFF00B04F),
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Swipe hint footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = null,
                    tint = onSurface.copy(alpha = 0.35f),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Swipe up for next story",
                    style = MaterialTheme.typography.labelSmall,
                    color = onSurface.copy(alpha = 0.4f)
                )
            }
        }
    }
}

/**
 * Full-card Native Ad item matching the InShorts layout.
 */
@Composable
fun NewsShortsAdCard(
    adUnit: com.football.model.AdUnit,
    modifier: Modifier = Modifier,
    onAdFailed: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Load native ad through FormatAd (NativeAdView already provides official "AD" badge)
            FormatAd(
                adUnit = adUnit,
                modifier = Modifier.fillMaxWidth(),
                onAllAdsFailed = onAdFailed
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Swipe hint
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Swipe up to continue reading",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        }
    }
}

private fun formatShortsTime(apiDate: String?): String {
    if (apiDate == null) return "Recent"
    return try {
        val parsed = OffsetDateTime.parse(apiDate)
        val now = OffsetDateTime.now()
        val duration = Duration.between(parsed, now)
        when {
            duration.toMinutes() < 1 -> "Just now"
            duration.toMinutes() < 60 -> "${duration.toMinutes()}m ago"
            duration.toHours() < 24 -> "${duration.toHours()}h ago"
            duration.toDays() < 7 -> "${duration.toDays()}d ago"
            else -> {
                val formatter = java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy")
                parsed.format(formatter)
            }
        }
    } catch (_: Exception) {
        apiDate.substringBefore("T")
    }
}

private fun shareArticle(context: Context, title: String?) {
    val headline = title?.trim().orEmpty()
    val packageName = context.packageName
    val playStoreUrl = "https://play.google.com/store/apps/details?id=$packageName"

    val shareText = buildString {
        if (headline.isNotBlank()) {
            append("⚽ ")
            append(headline)
            append("\n\n")
        }
        append("📲 Read the full story and get instant football scores & updates on Format app!\n\n")
        append("Download Format now 👇\n")
        append(playStoreUrl)
    }

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, headline.ifBlank { "Format - Football Live Scores & News" })
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share Article"))
}

// ==========================================
// Previews
// ==========================================

private val dummyShortsArticles = listOf(
    News.Data(
        id = "1",
        title = "Incredible Last-Minute Goal Secures the Title in Dramatic Fashion",
        description = "A stunning strike in the dying seconds of extra time sent the stadium into raptures as the home side clinched the championship after a breathtaking 90 minutes of end-to-end football.",
        content = "A stunning strike in the dying seconds of extra time sent the stadium into raptures as the home side clinched the championship after a breathtaking 90 minutes of end-to-end football.",
        image = "https://images.unsplash.com/photo-1508098682722-e99c43a406b2",
        publishedAt = "2024-03-01T14:30:00Z",
        url = "https://example.com/news/1",
        source = "Sky Sports",
        author = "Sky Sports News"
    ),
    News.Data(
        id = "2",
        title = "Manager Gives Crucial Injury Update on Key Midfielder Ahead of Derby",
        description = "The head coach confirmed in today's press conference that the star playmaker is back in full first-team training and could feature in the weekend's high-stakes local derby.",
        content = "The head coach confirmed in today's press conference that the star playmaker is back in full first-team training and could feature in the weekend's high-stakes local derby.",
        image = null,
        publishedAt = "2024-03-02T09:15:00Z",
        url = "https://example.com/news/2",
        source = "BBC Sport",
        author = "BBC Sport"
    ),
    News.Data(
        id = "3",
        title = "Record-Breaking Transfer Agreed in Principle for European Wonderkid",
        description = "Agreement has been reached on personal terms for the teenage sensation following weeks of intense negotiations between both European giants.",
        content = "Agreement has been reached on personal terms for the teenage sensation following weeks of intense negotiations between both European giants.",
        image = "https://images.unsplash.com/photo-1522778119026-d647f0596c20",
        publishedAt = "2024-03-02T11:00:00Z",
        url = "https://example.com/news/3",
        source = "The Athletic",
        author = "David Ornstein"
    )
)

private val dummyShortsItems: List<NewsShortsItem> = listOf(
    NewsShortsItem.Article(dummyShortsArticles[0]),
    NewsShortsItem.Article(dummyShortsArticles[1]),
    NewsShortsItem.Ad(AdUnit(adUnit = "ca-app-pub-1480118359142929/7931865799", adType = "NATIVE")),
    NewsShortsItem.Article(dummyShortsArticles[2])
)

@Preview(name = "Shorts Card - With Image (Light)", showBackground = true)
@Preview(
    name = "Shorts Card - With Image (Dark)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun NewsShortsCardPreview() {
    FootballTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            NewsShortsCard(
                newsData = dummyShortsArticles[0],
                onReadMore = {},
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Preview(name = "Shorts Card - Fallback Image (Light)", showBackground = true)
@Preview(
    name = "Shorts Card - Fallback Image (Dark)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun NewsShortsCardFallbackPreview() {
    FootballTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            NewsShortsCard(
                newsData = dummyShortsArticles[1],
                onReadMore = {},
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Preview(name = "Shorts Ad Card (Light)", showBackground = true)
@Preview(
    name = "Shorts Ad Card (Dark)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun NewsShortsAdCardPreview() {
    FootballTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            NewsShortsAdCard(
                adUnit = AdUnit(adUnit = "ca-app-pub-1480118359142929/7931865799", adType = "NATIVE"),
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Preview(name = "Shorts Screen - Populated (Light)", showBackground = true)
@Preview(
    name = "Shorts Screen - Populated (Dark)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun NewsShortsScreenPopulatedPreview() {
    FootballTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            NewsShortsScreen(
                shortsItems = dummyShortsItems,
                viewState = Result.Success(dummyShortsArticles),
                onLoadMore = {},
                navigateToNews = {}
            )
        }
    }
}

@Preview(name = "Shorts Screen - Loading (Light)", showBackground = true)
@Preview(
    name = "Shorts Screen - Loading (Dark)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun NewsShortsScreenLoadingPreview() {
    FootballTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            NewsShortsScreen(
                shortsItems = emptyList(),
                viewState = Result.Loading<List<News.Data>>(),
                onLoadMore = {},
                navigateToNews = {}
            )
        }
    }
}

@Preview(name = "Shorts Screen - Error (Light)", showBackground = true)
@Preview(
    name = "Shorts Screen - Error (Dark)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun NewsShortsScreenErrorPreview() {
    FootballTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            NewsShortsScreen(
                shortsItems = emptyList(),
                viewState = Result.Error(Exception("Network error")),
                onLoadMore = {},
                navigateToNews = {}
            )
        }
    }
}
