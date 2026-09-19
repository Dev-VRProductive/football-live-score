package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.model.FixtureDetail
import designsystem.component.FootImage

@Composable
fun PlayerStatsScreen(
    players: List<FixtureDetail.Response.MatchPlayer?>?,
    team1Id: Int,
    team2Id: Int
) {
    if (players.isNullOrEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp), contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.no_stats_found),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        return
    }

    var selectedTeamId by remember { mutableIntStateOf(team1Id) }

    // Find the selected team's player list
    val currentTeamPlayers = players.find { it?.team?.id == selectedTeamId }
    val homeTeam = players.find { it?.team?.id == team1Id }?.team
    val awayTeam = players.find { it?.team?.id == team2Id }?.team

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Team Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            TeamToggleOption(
                name = homeTeam?.name.toStringOrEmpty(),
                logo = homeTeam?.logo.toStringOrEmpty(),
                isSelected = selectedTeamId == team1Id,
                onClick = { selectedTeamId = team1Id },
                modifier = Modifier.weight(1f)
            )
            TeamToggleOption(
                name = awayTeam?.name.toStringOrEmpty(),
                logo = awayTeam?.logo.toStringOrEmpty(),
                isSelected = selectedTeamId == team2Id,
                onClick = { selectedTeamId = team2Id },
                modifier = Modifier.weight(1f)
            )
        }

        // Table Header
        PlayerStatsHeader()

        // Player List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(items = currentTeamPlayers?.players ?: emptyList()) { playerItem ->
                if (playerItem != null) {
                    PlayerStatRow(playerItem)
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        thickness = 0.5.dp
                    )
                }
            }
        }
    }
}

@Composable
fun TeamToggleOption(
    name: String,
    logo: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val contentColor =
        if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (logo.isNotEmpty()) {
            FootImage(
                url = logo,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = name,
            color = contentColor,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PlayerStatsHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Player",
            modifier = Modifier
                .weight(3.2f)
                .padding(start = 8.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary
        )
        // Columns: Rat, Min, G, A, Sh, P, T, Drb
        StatHeaderCell("Rat", 0.7f)
        StatHeaderCell("Min", 0.6f)
        StatHeaderCell("G", 0.5f)
        StatHeaderCell("A", 0.5f)
        StatHeaderCell("Sh", 0.5f)
        StatHeaderCell("P", 0.5f)
        StatHeaderCell("T", 0.5f)
        StatHeaderCell("Drb", 0.5f)
        StatHeaderCell("Dl", 0.5f)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
fun RowScope.StatHeaderCell(text: String, weight: Float) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.secondary
    )
}

@Composable
fun PlayerStatRow(item: FixtureDetail.Response.MatchPlayer.PlayerItem) {
    val stats = item.statistics?.firstOrNull()
    val rating = stats?.games?.rating ?: "-"

    // Rating Color Logic
    val ratingColor = try {
        val r = rating.toFloat()
        when {
            r >= 8.0f -> Color(0xFF3B82F6) // Blue
            r >= 7.0f -> Color(0xFF22C55E) // Green
            r >= 6.0f -> Color(0xFFEAB308) // Yellow
            else -> Color(0xFFEF4444)      // Red
        }
    } catch (e: Exception) {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Player Info
        Row(
            modifier = Modifier
                .weight(3.2f)
                .padding(start = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FootImage(
                url = item.player?.photo.toStringOrEmpty(),
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = item.player?.name.toStringOrEmpty(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stats?.games?.position.toStringOrEmpty(),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // Stats
        Text(
            text = if (rating == "N/A" || rating == "") "-" else rating,
            modifier = Modifier
                .weight(0.7f)
                .background(ratingColor.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                .padding(vertical = 2.dp),
            textAlign = TextAlign.Center,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = ratingColor
        )
        StatCell((stats?.games?.minutes ?: 0).toString(), 0.6f)
        StatCell((stats?.goals?.total ?: 0).toString(), 0.5f) // Goals
        StatCell((stats?.goals?.assists ?: 0).toString(), 0.5f) // Assists
        StatCell((stats?.shots?.total ?: 0).toString(), 0.5f) // Shots
        StatCell((stats?.passes?.total ?: 0).toString(), 0.5f) // Passes
        StatCell((stats?.tackles?.total ?: 0).toString(), 0.5f) // Tackles
        StatCell((stats?.dribbles?.success ?: 0).toString(), 0.5f) // Dribbles
        StatCell((stats?.duels?.won ?: 0).toString(), 0.5f) // Duels Won
    }
}

@Composable
fun RowScope.StatCell(text: String, weight: Float) {
    Text(
        text = if (text == "0") "-" else text,
        modifier = Modifier.weight(weight),
        fontSize = 11.sp,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// Preview removed due to import issues
