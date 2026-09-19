package com.football.score.teams.ui.detail.tabItem

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import designsystem.theme.FootballTheme

@Composable
fun TeamOverviewScreen(modifier: Modifier = Modifier, teamId: Int = 0) {
    // Placeholder — coming soon
    CircularProgressIndicator()
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "TeamOverview (Light)", showBackground = true)
@Preview(
    name = "TeamOverview (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun TeamOverviewScreenPreview() {
    FootballTheme {
        Surface {
            TeamOverviewScreen(teamId = 0)
        }
    }
}