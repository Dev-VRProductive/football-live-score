package com.football.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.extensions.DrawColor
import designsystem.component.SmallSpace
import designsystem.theme.FootballTheme

@Composable
fun ShortStatus(modifier: Modifier = Modifier, title: String) {
    if (title.lowercase() == "live") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SmallSpace()
            LiveStatus(Modifier.size(10.dp))
        }
    } else {

        Box(
            modifier = Modifier
                .defaultMinSize(30.dp, 30.dp)
                .clip(
                    CircleShape
                )
                .border(1.dp, DrawColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = title,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
            )

        }
    }
}

@Composable
fun LiveStatus(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(com.football.common.R.drawable.live_label),
        modifier = modifier,
        contentScale = ContentScale.Crop,
        contentDescription = "Live"
    )
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "ShortStatus FT (Light)", showBackground = true)
@Preview(
    name = "ShortStatus FT (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun ShortStatusFTPreview() {
    FootballTheme {
        Surface {
            ShortStatus(title = "FT")
        }
    }
}

@Preview(name = "ShortStatus Live (Light)", showBackground = true)
@Composable
fun ShortStatusLivePreview() {
    FootballTheme {
        Surface {
            ShortStatus(title = "live")
        }
    }
}

@Preview(name = "LiveStatus (Light)", showBackground = true)
@Composable
fun LiveStatusPreview() {
    FootballTheme {
        Surface {
            LiveStatus(modifier = androidx.compose.ui.Modifier.size(24.dp))
        }
    }
}