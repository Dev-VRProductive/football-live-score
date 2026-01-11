package com.football.score.news.ui.list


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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.News
import designsystem.F11Card
import designsystem.component.FootImage


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(modifier: Modifier = Modifier, navigateToNews: (String, String) -> Unit) {
    val newsViewModel: NewsViewModel = hiltViewModel()
    val newsItems by newsViewModel.newsItems.collectAsStateWithLifecycle()
    val viewState by newsViewModel.viewState.collectAsStateWithLifecycle()
    val isRefreshing by newsViewModel.isRefreshing.collectAsStateWithLifecycle()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { newsViewModel.refreshNews() },
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(newsItems.count()) { index ->
                val newsItem = newsItems[index]
                NewsCard(newsData = newsItem, navigateToNews = navigateToNews)

                // Trigger load more when reaching the end
                if (index == newsItems.lastIndex) {
                    newsViewModel.loadNews()
                }
            }
        }
    }

    // Initial Loading / Error Handling
    if (!isRefreshing) {
        when (val state = viewState) {
            is Result.Loading<*> -> {
                if (newsItems.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }

            is Result.Error -> {
                if (newsItems.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Error: ${state.exception.message}",
                        )
                    }
                }
            }

            is Result.Success<*> -> {
                if (newsItems.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No news available.",
                        )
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
    newsData: News.Data, navigateToNews: (String, String) -> Unit, modifier: Modifier = Modifier
) {
    val newsString = stringResource(R.string.news)
    F11Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable {
                navigateToNews.invoke(
                    newsString,
                    newsData.url.toStringOrEmpty()
                )
            }, // Padding around each card
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(
            modifier = Modifier.padding(8.dp), // Padding inside the card
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image
            if (!newsData.image.isNullOrBlank()) {
                FootImage(
                    url = newsData.image,
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.CenterVertically),
                    contentScale = ContentScale.Crop
                )

            } else {
                // Placeholder if no image URL
                Box(
                    modifier = Modifier
                        .size(100.dp, 100.dp)
                        .background(MaterialTheme.colorScheme.surfaceDim)
                )
            }


            Spacer(modifier = Modifier.width(12.dp))

            // Title, Description, Date Column
            Column(modifier = Modifier.weight(1f)) { // weight(1f) to take remaining space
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
                    text = newsData.description ?: "-",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3, // Limit description lines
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