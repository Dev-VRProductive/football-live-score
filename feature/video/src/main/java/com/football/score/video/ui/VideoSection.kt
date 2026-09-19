package com.football.score.video.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.R
import com.football.score.video.ui.component.YoutubePlayerComponent

@Composable
fun MatchHighlightsCarousel(
    query: String,
    modifier: Modifier = Modifier,
    onVideoClick: (String) -> Unit = {},
    videoViewModel: VideoViewModel = hiltViewModel()
) {
    val uiState by videoViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(query) {
        videoViewModel.fetchVideos(type = "match", id = "highlights", query = query)
    }

    when (val state = uiState) {
        is VideoUiState.Success -> {
            val videos = state.items.filterIsInstance<ShortsItem.Video>()
            if (videos.isNotEmpty()) {
                Column(modifier = modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.match_highlights),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(videos) { item ->
                            YoutubePlayerComponent(
                                video = item.video,
                                modifier = Modifier.width(280.dp),
                                onVideoClick = onVideoClick
                            )
                        }
                    }
                }
            }
        }

        is VideoUiState.Loading -> {
            // loading state handled by VideoHubLoadingSkeleton or similar if needed
        }

        else -> {
            // Error or empty states can be silent for the carousel
        }
    }
}
