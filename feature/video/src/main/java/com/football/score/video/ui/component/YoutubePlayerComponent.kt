package com.football.score.video.ui.component

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.football.model.YoutubeVideo

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YoutubePlayerComponent(
    video: YoutubeVideo,
    modifier: Modifier = Modifier,
    onVideoClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val interactionSource =
        remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 150),
        label = "ThumbnailPressScale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(Color.Black, shape = MaterialTheme.shapes.medium)
            .clip(MaterialTheme.shapes.medium)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .animateContentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = MaterialTheme.colorScheme.primary),
                onClick = { onVideoClick(video.videoId) }
            ),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(video.thumbnailUrl)
                .crossfade(true)
                .build(),
            contentDescription = video.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Play Button Overlay
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(Color.Black.copy(alpha = 0.5f), shape = CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }

        // Title Overlay at the Bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.8f)
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// --- Previews ---

@androidx.compose.ui.tooling.preview.Preview(
    name = "Light Mode - Standard",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@androidx.compose.ui.tooling.preview.Preview(
    name = "Dark Mode - Standard",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@androidx.compose.ui.tooling.preview.PreviewFontScale
@Composable
fun YoutubePlayerComponentPreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface {
            YoutubePlayerComponent(
                video = YoutubeVideo(
                    videoId = "123",
                    title = "Amazing Champions League Goal by Messi vs Bayern Munich 2015",
                    thumbnailUrl = "https://i.ytimg.com/vi/i4bRKhYCB2k/hqdefault.jpg",
                    publishedAt = "2024-03-01",
                    channelTitle = "Sports Highlight"
                ),
                modifier = Modifier
                    .width(300.dp)
                    .padding(16.dp)
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Short Title", showBackground = true)
@Composable
fun YoutubePlayerComponentShortTitlePreview() {
    designsystem.theme.FootballTheme {
        androidx.compose.material3.Surface {
            YoutubePlayerComponent(
                video = YoutubeVideo(
                    videoId = "123",
                    title = "Short Title",
                    thumbnailUrl = "https://i.ytimg.com/vi/i4bRKhYCB2k/hqdefault.jpg",
                    publishedAt = "2024-03-01",
                    channelTitle = "Sports"
                ),
                modifier = Modifier
                    .width(260.dp)
                    .padding(16.dp)
            )
        }
    }
}
