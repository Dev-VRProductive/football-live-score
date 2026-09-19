package com.football.score.video.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.LocalAnalyticsHelper

@Composable
fun VideoDetailScreen(
    videoId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val analyticsHelper = LocalAnalyticsHelper.current

    LaunchedEffect(videoId) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "video|$videoId"))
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        com.football.score.video.ui.component.YoutubePlayerView(
            videoId = videoId,
            modifier = Modifier.fillMaxSize(),
            onPlayerStateChange = { state ->
                when (state) {
                    1 -> logPlayback(AnalyticsEvent.Action.VIDEO_PLAY) // YT.PlayerState.PLAYING
                    2 -> logPlayback(AnalyticsEvent.Action.VIDEO_PAUSE) // YT.PlayerState.PAUSED
                    0 -> logPlayback(AnalyticsEvent.Action.VIDEO_COMPLETE) // YT.PlayerState.ENDED
                }
            },
            onPlayerError = { error ->
                logPlayback(AnalyticsEvent.Action.VIDEO_ERROR)
            }
        )
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Video Detail (Light Mode)", showBackground = true)
@Preview(
    name = "Video Detail (Dark Mode)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun VideoDetailScreenPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.background) {
            VideoDetailScreen(
                videoId = "dQw4w9WgXcQ", // Dummy YouTube ID
                onBack = {},
            )
        }
    }
}
