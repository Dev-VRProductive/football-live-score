package com.football.score.matches.ui.detail.tabItem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    advice: String? = null,
    savedVote: String? = null,
    globalStats: com.football.model.PollStats? = null,
    modifier: Modifier = Modifier,
    onVoteClicked: (String) -> Unit,
    onVotedOrSkipped: () -> Unit,
    isLocked: Boolean = false,
    onUnlockClicked: () -> Unit = {}
) {
    var hasVoted by remember(savedVote) { mutableStateOf(savedVote != null) }
    var selectedVote by remember(savedVote) { mutableStateOf(savedVote ?: "") }

    val homePercent = if (globalStats != null && globalStats.total > 0) {
        (globalStats.home.toFloat() / globalStats.total * 100).coerceIn(0f, 100f)
    } else {
        0f
    }

    val drawPercent = if (globalStats != null && globalStats.total > 0) {
        (globalStats.draw.toFloat() / globalStats.total * 100).coerceIn(0f, 100f)
    } else {
        0f
    }

    val awayPercent = if (globalStats != null && globalStats.total > 0) {
        (globalStats.away.toFloat() / globalStats.total * 100).coerceIn(0f, 100f)
    } else {
        0f
    }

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
                        onVoteClicked("HOME")
                        onVotedOrSkipped()
                    }
                    PollButton(
                        text = "X\nDraw",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedVote = "DRAW"
                        hasVoted = true
                        onVoteClicked("DRAW")
                        onVotedOrSkipped()
                    }
                    PollButton(
                        text = "2\n${awayTeam?.name.toStringOrEmpty()}",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedVote = "AWAY"
                        hasVoted = true
                        onVoteClicked("AWAY")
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
                            onVoteClicked("SKIP")
                            onVotedOrSkipped()
                        }
                        .padding(8.dp)
                )
            } else {
                // Show Results
                if (globalStats != null && globalStats.total > 0) {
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
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No votes yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Match Prediction (AI Insight)
                if (isLocked) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
                            .clickable { onUnlockClicked() }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Prediction Locked",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Watch a quick ad to unlock expert advice",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            designsystem.component.SplitHubButton(
                                onClick = onUnlockClicked,
                                text = {
                                    Text(
                                        text = "Watch Ad to Unlock",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            )
                        }
                    }
                } else {
                    percentages?.let { pred ->
                        Spacer(modifier = Modifier.height(24.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
                                .padding(16.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Format Match Prediction",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    PredictionStat(label = "Home", value = pred.home ?: "0%")
                                    PredictionStat(label = "Draw", value = pred.draw ?: "0%")
                                    PredictionStat(label = "Away", value = pred.away ?: "0%")
                                }

                                // Prediction Advice
                                advice?.let { text ->
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Expert Advice",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PredictionStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
        )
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Your Vote",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = "${animatedPercent.toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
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
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(
                            alpha = 0.5f
                        )
                    )
            )
        }
    }
}
