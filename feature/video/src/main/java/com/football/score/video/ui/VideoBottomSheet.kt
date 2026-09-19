package com.football.score.video.ui

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.LocalAnalyticsHelper
import com.football.score.video.ui.component.YoutubePlayerView
import designsystem.theme.FootballTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoBottomSheet(
    videoId: String,
    onDismissRequest: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val analyticsHelper = LocalAnalyticsHelper.current

    LaunchedEffect(videoId) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "video_bottom_sheet|$videoId"))
            )
        )
    }

    // Track playback events via JS bridge
    val logPlayback = { action: String ->
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.VIDEO_ACTION,
                listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ACTION, action),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.VIDEO_ID, videoId),
                )
            )
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = Modifier.fillMaxHeight(0.6f)
    ) {
        YoutubePlayerView(
            videoId = videoId,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            onPlayerStateChange = { state ->
                when (state) {
                    1 -> logPlayback(AnalyticsEvent.Action.VIDEO_PLAY)
                    2 -> logPlayback(AnalyticsEvent.Action.VIDEO_PAUSE)
                    0 -> logPlayback(AnalyticsEvent.Action.VIDEO_COMPLETE)
                }
            },
            onPlayerError = { _ ->
                logPlayback(AnalyticsEvent.Action.VIDEO_ERROR)
            }
        )
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "VideoBottomSheet (Light)", showBackground = true)
@Preview(
    name = "VideoBottomSheet (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun VideoBottomSheetPreview() {
    FootballTheme {
        Surface {
            Text("YouTube video player preview (requires device)")
        }
    }
}
