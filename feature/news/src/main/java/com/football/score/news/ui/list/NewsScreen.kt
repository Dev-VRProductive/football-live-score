package com.football.score.news.ui.list

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.result.Result
import com.football.model.News
import designsystem.F11Card
import designsystem.component.FootImage
import designsystem.component.MyTopAppBarWithNavigation

@Composable
fun NewsRoute(modifier: Modifier = Modifier, navigateToNews: (String) -> Unit) {
    val newsViewModel: NewsViewModel = hiltViewModel()
    val newsItems by newsViewModel.newsItems.collectAsStateWithLifecycle()
    val viewState by newsViewModel.viewState.collectAsStateWithLifecycle()
    val isRefreshing by newsViewModel.isRefreshing.collectAsStateWithLifecycle()

    NewsScreen(
        modifier = modifier,
        newsItems = newsItems,
        viewState = viewState,
        isRefreshing = isRefreshing,
        onRefresh = { newsViewModel.refreshNews() },
        onLoadMore = { newsViewModel.loadNews() },
        navigateToNews = navigateToNews
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    modifier: Modifier = Modifier,
    newsItems: List<News.Data>,
    viewState: Result<*>?,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    navigateToNews: (String) -> Unit
) {
    Scaffold(
        topBar = {
            MyTopAppBarWithNavigation()
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val isLoading = viewState is Result.Loading && newsItems.isEmpty() && !isRefreshing
            val isError = viewState is Result.Error && newsItems.isEmpty()
            val isEmpty = viewState is Result.Success<*> && newsItems.isEmpty()

            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                NewsShimmerLoading()
            }

            AnimatedVisibility(
                visible = isError,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Failed to load news. Please try again.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            AnimatedVisibility(
                visible = isEmpty,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No news available at the moment.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (newsItems.isNotEmpty()) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(
                        count = newsItems.size,
                        key = { index -> "news_${newsItems[index].id ?: index}_$index" }
                    ) { index ->
                        val newsItem = newsItems[index]
                        NewsCard(newsData = newsItem, navigateToNews = navigateToNews)

                        if (index == newsItems.lastIndex) {
                            onLoadMore()
                        }
                    }
                }
            }
        }
    }
}

fun formatDisplayDate(apiDate: String?): String {
    if (apiDate == null) return "N/A"
    return try {
        val parsed = java.time.OffsetDateTime.parse(apiDate)
        val formatter = java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy")
        parsed.format(formatter)
    } catch (e: Exception) {
        apiDate.substringBefore("T")
    }
}

@Composable
fun NewsCard(
    newsData: News.Data, navigateToNews: (String) -> Unit, modifier: Modifier = Modifier
) {
    F11Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable {
                navigateToNews.invoke(newsData.id.orEmpty())
            },
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!newsData.image.isNullOrBlank()) {
                FootImage(
                    url = newsData.image!!,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .align(Alignment.CenterVertically),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = newsData.title ?: "-",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = contentColorFor(MaterialTheme.colorScheme.surfaceVariant)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = newsData.description?.let {
                        androidx.core.text.HtmlCompat.fromHtml(
                            it,
                            androidx.core.text.HtmlCompat.FROM_HTML_MODE_LEGACY
                        ).toString().trim()
                    } ?: "-",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = contentColorFor(MaterialTheme.colorScheme.surfaceVariant).copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatDisplayDate(newsData.publishedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColorFor(MaterialTheme.colorScheme.surfaceVariant).copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun NewsShimmerLoading(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer_transition")
    val translateX by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        ),
        label = "shimmer_translate"
    )

    val baseColor = MaterialTheme.colorScheme.onSurface
    val shimmerColors = listOf(
        baseColor.copy(alpha = 0.1f),
        baseColor.copy(alpha = 0.02f),
        baseColor.copy(alpha = 0.1f)
    )

    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(5) {
            NewsShimmerItem(translateX = translateX, colors = shimmerColors)
        }
    }
}

@Composable
fun NewsShimmerItem(translateX: Float, colors: List<Color>, modifier: Modifier = Modifier) {
    F11Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image Shimmer
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = colors,
                            startX = translateX,
                            endX = translateX + 500f
                        )
                    )
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Text Lines Shimmer
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = colors, startX = translateX, endX = translateX + 500f
                            )
                        )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = colors, startX = translateX, endX = translateX + 500f
                            )
                        )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = colors, startX = translateX, endX = translateX + 500f
                            )
                        )
                )
            }
        }
    }
}

// --- Previews ---

private val dummyNews = listOf(
    News.Data(
        id = "",
        title = "Incredible Last-Minute Goal Secures the Title",
        description = "A stunning strike in the dying seconds of the match sent the fans into raptures as the home team clinched the championship in dramatic fashion.",
        image = null,
        publishedAt = "2024-03-01T14:30:00Z",
        url = "",
        source = "Football Hub"
    ),
    News.Data(
        id = "",
        title = "Manager Gives Updates on Star Player's Injury",
        description = "The head coach has confirmed that the key midfielder will miss at least three weeks following an ankle knock sustained in Saturday's fixture.",
        image = null,
        publishedAt = "2024-03-02T09:15:00Z",
        url = "",
        source = "Sports Daily"
    )
)

@Preview(
    name = "Light Mode - Populated",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Dark Mode - Populated",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@PreviewFontScale
@Composable
fun NewsScreenPopulatedPreview() {
    MaterialTheme {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)) {
            NewsScreen(
                newsItems = dummyNews,
                viewState = Result.Success(dummyNews),
                isRefreshing = false,
                onRefresh = {},
                onLoadMore = {},
                navigateToNews = {}
            )
        }
    }
}

@Preview(name = "Loading State", showBackground = true)
@Composable
fun NewsScreenLoadingPreview() {
    MaterialTheme {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)) {
            NewsScreen(
                newsItems = emptyList(),
                viewState = Result.Loading<List<News.Data>>(),
                isRefreshing = false,
                onRefresh = {},
                onLoadMore = {},
                navigateToNews = {}
            )
        }
    }
}

@Preview(name = "Error State", showBackground = true)
@Composable
fun NewsScreenErrorPreview() {
    MaterialTheme {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)) {
            NewsScreen(
                newsItems = emptyList(),
                viewState = Result.Error(Exception("Network error")),
                isRefreshing = false,
                onRefresh = {},
                onLoadMore = {},
                navigateToNews = {}
            )
        }
    }
}

@Preview(name = "Empty State", showBackground = true)
@Composable
fun NewsScreenEmptyPreview() {
    MaterialTheme {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)) {
            NewsScreen(
                newsItems = emptyList(),
                viewState = Result.Success(emptyList<News.Data>()),
                isRefreshing = false,
                onRefresh = {},
                onLoadMore = {},
                navigateToNews = {}
            )
        }
    }
}