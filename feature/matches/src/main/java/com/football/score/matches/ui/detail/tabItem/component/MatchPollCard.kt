package com.football.score.matches.ui.detail.tabItem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.model.FixtureDetail
import com.football.model.FixturePredictions
import designsystem.F11Card
import designsystem.component.SmallSpace

@Composable
fun MatchPollCard(
    fixtureInfo: FixtureDetail.Response.Fixture,
    homeTeam: FixtureDetail.Response.Teams.Away?,
    awayTeam: FixtureDetail.Response.Teams.Away?,
    percentages: FixturePredictions.Response.Predictions.Percent?,
    modifier: Modifier = Modifier,
    onVotedOrSkipped: () -> Unit
) {
    var hasVoted by rememberSaveable { mutableStateOf(false) }
    var selectedVote by rememberSaveable { mutableStateOf("") }

    val homePercent = percentages?.home?.replace("%", "")?.toFloatOrNull() ?: 33f
    val drawPercent = percentages?.draw?.replace("%", "")?.toFloatOrNull() ?: 34f
    val awayPercent = percentages?.away?.replace("%", "")?.toFloatOrNull() ?: 33f

    F11Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Who will win the match?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (!hasVoted) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PollButton(
                        text = "1\n${homeTeam?.name.toStringOrEmpty()}",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedVote = "HOME"
                        hasVoted = true
                    }
                    PollButton(
                        text = "X\nDraw",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedVote = "DRAW"
                        hasVoted = true
                    }
                    PollButton(
                        text = "2\n${awayTeam?.name.toStringOrEmpty()}",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedVote = "AWAY"
                        hasVoted = true
                        onVotedOrSkipped()
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                // Skip Button
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clickable {
                            hasVoted = true
                            selectedVote = "SKIP"
                            onVotedOrSkipped()
                        }
                        .padding(8.dp)
                )
            } else {
                // Show Results
                PollResultBar(
                    label = homeTeam?.name.toStringOrEmpty(),
                    percent = homePercent,
                    isSelected = selectedVote == "HOME"
                )
                SmallSpace()
                PollResultBar(
                    label = "Draw",
                    percent = drawPercent,
                    isSelected = selectedVote == "DRAW"
                )
                SmallSpace()
                PollResultBar(
                    label = awayTeam?.name.toStringOrEmpty(),
                    percent = awayPercent,
                    isSelected = selectedVote == "AWAY"
                )
            }
        }
    }
}

@Composable
private fun PollButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun PollResultBar(
    label: String,
    percent: Float,
    isSelected: Boolean
) {
    // A flag to trigger animation after composition
    var animationTrigger by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animationTrigger = true
    }

    val animatedPercent by animateFloatAsState(
        targetValue = if (animationTrigger) percent else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "percentAnimation"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${animatedPercent.toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedPercent / 100f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            )
        }
    }
}
