package com.football.score.league.detail.tabItem

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import designsystem.theme.FootballTheme

@Composable
fun OddsScreen(modifier: Modifier = Modifier) {
    // Placeholder — coming soon
    CircularProgressIndicator()
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Odds (Light)", showBackground = true)
@Preview(
    name = "Odds (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun OddsScreenPreview() {
    FootballTheme {
        Surface {
            OddsScreen()
        }
    }
}