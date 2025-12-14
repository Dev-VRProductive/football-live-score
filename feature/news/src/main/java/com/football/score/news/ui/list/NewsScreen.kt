package com.football.score.news.ui.list


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import designsystem.component.NiaFilterChip

@Composable
fun NewsScreen(modifier: Modifier = Modifier, navigateToNews: (String, String) -> Unit) {
    val newsViewModel: NewsViewModel = hiltViewModel()
    val newsListState by newsViewModel.emitter.collectAsStateWithLifecycle()

    LazyColumn(modifier = modifier) {
        stickyHeader(key = "dsd") {
            NewsTrendingTopics()
        }
        newsItemsList(newsListState, navigateToNews = navigateToNews)

        // Add other news items here if needed
    }
}

fun formatDisplayDate(apiDate: String?): String {
    if (apiDate == null) return "N/A"
    // Example: "2025-06-16T13:00:18+00:00" -> "Jun 16, 2025"
    // This is a very basic parsing. Use java.time.OffsetDateTime and DateTimeFormatter for robust parsing.
    return try {
        apiDate.substringBefore("T") // Basic example, improve this
    } catch (e: Exception) {
        apiDate // Fallback to original if parsing fails
    }
}

@Composable
fun NewsCard(
    newsData: News.Data, navigateToNews: (String, String) -> Unit, modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    F11Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable {
                navigateToNews.invoke(
                    context.getString(R.string.news),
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

fun LazyListScope.newsItemsList(
    data: Result<News> // Can receive ViewModel if needed, or hoist state){},
    , navigateToNews: (String, String) -> Unit
) {

    when (val result = data) {
        is Result.Loading -> {
            item { // Ensure this is within LazyListScope

            }
        }

        is Result.Success -> {
            val newsDataList = result.data.data
            if (newsDataList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp), contentAlignment = Alignment.Center
                    ) {
                        Text("No news articles found.")
                    }
                }
            } else {
                items(newsDataList) { newsItem ->
                    newsItem?.let { // Process only non-null news items
                        NewsCard(newsData = it, navigateToNews = navigateToNews)
                    }
                }
            }
        }

        is Result.Error -> {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp), contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.something_went_wrong))
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsTrendingTopics(
    modifier: Modifier = Modifier,
    newsViewModel: NewsViewModel = hiltViewModel()
) {
    val topicsState by newsViewModel.trendingNews()
        .collectAsStateWithLifecycle(initialValue = Result.Loading())

    // State to hold the currently selected keyword.
    // Use the actual type of your keyword (String or your Keyword data class)
    var selectedKeyword: Any? by remember { mutableStateOf(0) } // Any? or String? or Keyword?

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 8.dp)
    ) {
        when (val result = topicsState) {
            is Result.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            is Result.Success -> {
                val newsKeywords = result.data
                if (newsKeywords.keywords.isEmpty()) {
                    Text(
                        text = "No trending topics available.",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    )
                } else {

                    LaunchedEffect(newsKeywords.keywords) {
                        if (newsKeywords.keywords.isNotEmpty()) {
                            selectedKeyword = 0
                            newsViewModel.onKeywordSelected(newsKeywords.keywords.first())
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(newsKeywords.keywords.count()) { keyword ->
                            val chipText = newsKeywords.keywords.get(keyword).toStringOrEmpty()
                            val isSelected = selectedKeyword == keyword
                            NiaFilterChip(
                                selected = isSelected,
                                onSelectedChange = {
                                    selectedKeyword =
                                        if (isSelected) null else keyword // Toggle selection
                                    // Notify ViewModel about the selection
                                    newsViewModel.onKeywordSelected(if (isSelected) null else chipText)
                                },
                                label = { Text(chipText) })

                        }
                    }
                }
            }

            is Result.Error -> {
                Text(
                    text = "Failed to load topics: ${result.exception?.message ?: "Unknown error"}",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                )
            }
        }
    }
}