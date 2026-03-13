package com.football.score.video.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.score.video.ui.component.YoutubePlayerComponent
import designsystem.theme.FootballTheme

@Composable
fun TrendingCarousel(
    modifier: Modifier = Modifier,
    viewModel: VideoViewModel = hiltViewModel(key = "TrendingCarousel"),
    onVideoClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Hardcoded trending topics that user can filter by
    val filters = listOf("Latest Highlights", "Premier League", "La Liga", "Champions League", "Goals of the Week")
    var selectedFilter by remember { mutableStateOf(filters[0]) }

    LaunchedEffect(selectedFilter) {
        // Query the flexible backend endpoint. The backend uses the query string to search YouTube.
        viewModel.fetchVideos("trending", selectedFilter.replace(" ", "_"), query = selectedFilter)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Trending Videos",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp).padding(top = 16.dp, bottom = 8.dp)
        )
        
        // Horizontal scrollable tabs/chips for filters
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            items(filters) { filter ->
                val isSelected = filter == selectedFilter
                Box(
                    modifier = Modifier
                        .clickable { selectedFilter = filter }
                        .background(
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = filter,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        if (uiState is VideoUiState.Success) {
            val videos = (uiState as VideoUiState.Success).videos
            if (videos.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(videos) { video ->
                        YoutubePlayerComponent(
                            video = video,
                            modifier = Modifier.width(300.dp),
                            onVideoClick = onVideoClick
                        )
                    }
                }
            } else {
                Text("No videos found", modifier = Modifier.padding(16.dp))
            }
        } else if (uiState is VideoUiState.Loading) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun MatchHighlightsCarousel(
    query: String,
    modifier: Modifier = Modifier,
    viewModel: VideoViewModel = hiltViewModel(key = "MatchHighlights_${query}"),
    onVideoClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(query) {
        viewModel.fetchVideos("search", "highlights_${query.replace(" ", "_")}", query = "$query highlights")
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Match Highlights",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp)
        )

        if (uiState is VideoUiState.Success) {
            val videos = (uiState as VideoUiState.Success).videos
            if (videos.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(videos) { video ->
                        YoutubePlayerComponent(
                            video = video,
                            modifier = Modifier.width(280.dp),
                            onVideoClick = onVideoClick
                        )
                    }
                }
            } else {
                Text("No highlights found yet", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        } else if (uiState is VideoUiState.Loading) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun VideoTimelineItem(
    type: String,
    id: String,
    modifier: Modifier = Modifier,
    viewModel: VideoViewModel = hiltViewModel(key = "VideoTimeline_${id}"),
    onVideoClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(type, id) {
        viewModel.fetchVideos(type, id)
    }

    if (uiState is VideoUiState.Success) {
        val videos = (uiState as VideoUiState.Success).videos
        if (videos.isNotEmpty()) {
            val video = videos.first() // For timeline, grab the most relevant one
            Column(modifier = modifier.fillMaxWidth()) {
                Text(
                    text = "Match Highlight",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                YoutubePlayerComponent(
                    video = video,
                    modifier = Modifier.fillMaxWidth(),
                    onVideoClick = onVideoClick
                )
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "TrendingCarousel Loading (Light)", showBackground = true)
@Preview(name = "TrendingCarousel Loading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun TrendingCarouselLoadingPreview() {
    FootballTheme {
        androidx.compose.material3.Surface {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Trending Videos",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp).padding(top = 16.dp, bottom = 8.dp)
                )
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Preview(name = "MatchHighlights Loading (Light)", showBackground = true)
@Composable
fun MatchHighlightsCarouselLoadingPreview() {
    FootballTheme {
        androidx.compose.material3.Surface {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Match Highlights",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp)
                )
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}
