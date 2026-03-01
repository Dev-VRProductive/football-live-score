package com.football.score.video.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.football.model.YoutubeVideo
import com.football.score.video.ui.component.YoutubePlayerComponent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoBottomSheet(
    videoId: String,
    onDismissRequest: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = Modifier.fillMaxHeight(0.6f) 
    ) {
        // Construct a placeholder YoutubeVideo with just the ID parsed from the deep link
        val placeholderVideo = YoutubeVideo(
            videoId = videoId,
            title = "Trending Highlight",
            thumbnailUrl = "https://img.youtube.com/vi/$videoId/hqdefault.jpg",
            publishedAt = "",
            channelTitle = ""
        )
        
        YoutubePlayerComponent(
            video = placeholderVideo,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
