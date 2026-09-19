package com.football.score.matches.ui.detail.tabItem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.extensions.toStringOrEmpty
import com.football.model.FixtureDetail
import designsystem.F11Card
import designsystem.component.FootPlayerImage

@Composable
fun TopPlayersCard(
    matchPlayers: List<FixtureDetail.Response.MatchPlayer?>?,
    modifier: Modifier = Modifier
) {
    if (matchPlayers.isNullOrEmpty()) return

    val team1 = matchPlayers.getOrNull(0)
    val team2 = matchPlayers.getOrNull(1)

    val topPlayersTeam1 = team1?.players
        ?.filterNotNull()
        ?.filter { it.statistics?.firstOrNull()?.games?.rating != null && it.statistics?.firstOrNull()?.games?.rating != "null" }
        ?.sortedByDescending {
            it.statistics?.firstOrNull()?.games?.rating?.toDoubleOrNull() ?: 0.0
        }
        ?.take(2) ?: emptyList()

    val topPlayersTeam2 = team2?.players
        ?.filterNotNull()
        ?.filter { it.statistics?.firstOrNull()?.games?.rating != null && it.statistics?.firstOrNull()?.games?.rating != "null" }
        ?.sortedByDescending {
            it.statistics?.firstOrNull()?.games?.rating?.toDoubleOrNull() ?: 0.0
        }
        ?.take(2) ?: emptyList()

    if (topPlayersTeam1.isEmpty() && topPlayersTeam2.isEmpty()) return

    F11Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "TOP PERFORMERS",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Team 1 Top Players
                Column(modifier = Modifier.weight(1f)) {
                    topPlayersTeam1.forEach { player ->
                        TopPlayerItem(player, isRightAligned = false)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // Modern Vertical Divider
                Box(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .width(1.dp)
                        .height(80.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Team 2 Top Players
                Column(modifier = Modifier.weight(1f)) {
                    topPlayersTeam2.forEach { player ->
                        TopPlayerItem(player, isRightAligned = true)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TopPlayerItem(
    player: FixtureDetail.Response.MatchPlayer.PlayerItem,
    isRightAligned: Boolean
) {
    val stats = player.statistics?.firstOrNull()
    val rating = stats?.games?.rating ?: "-"

    val ratingColor = try {
        val r = rating.toDouble()
        when {
            r >= 8.0 -> Color(0xFF3B82F6) // Blue
            r >= 7.0 -> Color(0xFF22C55E) // Green
            r >= 6.0 -> Color(0xFFEAB308) // Yellow
            else -> Color(0xFFEF4444)      // Red
        }
    } catch (e: Exception) {
        MaterialTheme.colorScheme.secondary
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isRightAligned) Arrangement.End else Arrangement.Start
    ) {
        if (!isRightAligned) {
            RatingBadge(rating, ratingColor)
            Spacer(modifier = Modifier.width(8.dp))
            FootPlayerImage(
                url = player.player?.photo.toStringOrEmpty(),
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = player.player?.name.toStringOrEmpty(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        } else {
            Text(
                text = player.player?.name.toStringOrEmpty(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FootPlayerImage(
                url = player.player?.photo.toStringOrEmpty(),
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            RatingBadge(rating, ratingColor)
        }
    }
}

@Composable
private fun RatingBadge(rating: String, color: Color) {
    Box(
        modifier = Modifier
            .size(width = 32.dp, height = 20.dp)
            .background(color, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (rating.length > 3) rating.substring(0, 3) else rating,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black
        )
    }
}
