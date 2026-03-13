package com.football.score.video.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.football.model.YoutubeVideo
import com.football.score.video.ui.component.YoutubePlayerComponent
import designsystem.theme.FootballTheme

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

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "VideoBottomSheet (Light)", showBackground = true)
@Preview(name = "VideoBottomSheet (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun VideoBottomSheetPreview() {
    FootballTheme {
        Surface {
            Text("YouTube video player preview (requires device)")
        }
    }
}
