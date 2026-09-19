package com.football.score.league.detail.tabItem

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import designsystem.theme.FootballTheme

@Composable
fun TopRedCardScreen(modifier: Modifier = Modifier) {
    // Placeholder — coming soon
    CircularProgressIndicator()
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "TopRedCard (Light)", showBackground = true)
@Preview(
    name = "TopRedCard (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun TopRedCardScreenPreview() {
    FootballTheme {
        Surface {
            TopRedCardScreen()
        }
    }
}