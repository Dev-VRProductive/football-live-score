package com.football.score.matches.ui.detail.tabItem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Shortcut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.R
import com.football.model.FixtureDetail
import com.football.model.FixturePredictions
import com.football.model.PollStats
import com.football.ui.rememberLogoColor
import designsystem.F11Card
import designsystem.component.FootImage
import java.text.NumberFormat
import kotlin.math.roundToInt

private const val HOME = "HOME"
private const val DRAW = "DRAW"
private const val AWAY = "AWAY"
private const val SKIP = "SKIP"
private val VOTE_OPTIONS = listOf(HOME, DRAW, AWAY)

// Decided, or never going to be played: there is nothing left to predict
private val POLL_CLOSED_STATUSES = setOf("FT", "AET", "PEN", "AWD", "WO", "ABD", "CANC")

/** Whether the "Who will win?" poll and prediction still make sense for a match with this status. */
fun isPollOpen(statusShort: String?): Boolean = statusShort != null && statusShort !in POLL_CLOSED_STATUSES

@Composable
fun MatchPollCard(
    fixtureInfo: FixtureDetail.Response.Fixture,
    homeTeam: FixtureDetail.Response.Teams.Away?,
    awayTeam: FixtureDetail.Response.Teams.Away?,
    percentages: FixturePredictions.Response.Predictions.Percent?,
    advice: String? = null,
    savedVote: String? = null,
    globalStats: PollStats? = null,
    modifier: Modifier = Modifier,
    onVoteClicked: (String) -> Unit,
    onVotedOrSkipped: () -> Unit,
    isLocked: Boolean = false,
    onUnlockClicked: () -> Unit = {},
    onShareClicked: (String) -> Unit = {}
) {
    var hasVoted by remember(savedVote) { mutableStateOf(savedVote != null) }
    var selectedVote by remember(savedVote) { mutableStateOf(savedVote ?: "") }
    val totalVotes = globalStats?.total ?: 0
    val results = globalStats?.takeIf { hasVoted && it.total > 0 }?.let { stats ->
        listOf(stats.home, stats.draw, stats.away).map { it * 100f / stats.total }
    }

    val neutral = MaterialTheme.colorScheme.outlineVariant
    val homeColor by animateColorAsState(
        rememberLogoColor(homeTeam?.logo, neutral),
        label = "homeColor"
    )
    val awayColor by animateColorAsState(
        rememberLogoColor(awayTeam?.logo, neutral),
        label = "awayColor"
    )

    val vote: (String) -> Unit = { option ->
        selectedVote = option
        hasVoted = true
        onVoteClicked(option)
        onVotedOrSkipped()
    }

    F11Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.who_will_win).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.weight(1f)
                )
                if (totalVotes > 0) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.poll_votes,
                            totalVotes,
                            NumberFormat.getIntegerInstance().format(totalVotes)
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            VotePill(
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                outlineColors = listOf(homeColor, neutral, awayColor),
                results = results,
                selectedVote = selectedVote,
                onVote = if (hasVoted) null else vote
            )
            if (hasVoted && selectedVote.isNotBlank() && selectedVote != SKIP) {
                Spacer(modifier = Modifier.height(12.dp))
                val context = androidx.compose.ui.platform.LocalContext.current
                val shareTitle = stringResource(R.string.share_prediction_title)
                val drawText = stringResource(R.string.draw)
                val homeName = homeTeam?.name ?: stringResource(R.string.home)
                val awayName = awayTeam?.name ?: stringResource(R.string.away)
                val predictedName = when (selectedVote) {
                    HOME -> homeName
                    AWAY -> awayName
                    else -> drawText
                }
                val matchId = fixtureInfo.id
                val shareLink = "https://format11.com/match/$matchId"
                val shareText = stringResource(
                    R.string.share_prediction_text,
                    predictedName,
                    homeName,
                    awayName,
                    shareLink
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                        .clickable {
                            onShareClicked(selectedVote)
                            val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(android.content.Intent.createChooser(sendIntent, shareTitle))
                        }
                        .padding(vertical = 10.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Shortcut,
                        contentDescription = stringResource(R.string.share_prediction),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.share_my_prediction),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (!hasVoted) {
                Text(
                    text = stringResource(R.string.skip),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 4.dp)
                        .clickable { vote(SKIP) }
                        .padding(8.dp)
                )
            }
        }
        if (hasVoted) {
            PredictionSection(
                isLocked = isLocked,
                percentages = percentages,
                advice = advice,
                homeLogo = homeTeam?.logo,
                awayLogo = awayTeam?.logo,
                onUnlockClicked = onUnlockClicked
            )
        }
    }
}

/** One pill split into home, draw and away, each third outlined in that side's colour. */
@Composable
private fun VotePill(
    homeTeam: FixtureDetail.Response.Teams.Away?,
    awayTeam: FixtureDetail.Response.Teams.Away?,
    outlineColors: List<Color>,
    results: List<Float>?,
    selectedVote: String,
    onVote: ((String) -> Unit)?,
) {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .drawWithContent {
                drawContent()
                val stroke = 2.dp.toPx()
                val third = size.width / 3
                val outline = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = Rect(Offset.Zero, size).deflate(stroke / 2),
                            cornerRadius = CornerRadius(size.height / 2)
                        )
                    )
                }
                outlineColors.forEachIndexed { index, color ->
                    clipRect(left = third * index, right = third * (index + 1)) {
                        drawPath(outline, color, style = Stroke(stroke))
                    }
                }
                for (index in 1..2) {
                    drawLine(
                        color = dividerColor,
                        start = Offset(third * index, stroke),
                        end = Offset(third * index, size.height - stroke),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
    ) {
        VOTE_OPTIONS.forEachIndexed { index, option ->
            val isSelected = option == selectedVote
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        if (isSelected) outlineColors[index].copy(alpha = 0.18f) else Color.Transparent
                    )
                    .then(if (onVote != null) Modifier.clickable { onVote(option) } else Modifier)
                    .semantics { selected = isSelected },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (option == DRAW) {
                    Text(
                        text = stringResource(R.string.draw),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    val team = if (option == HOME) homeTeam else awayTeam
                    FootImage(
                        url = team?.logo,
                        contentDescription = team?.name,
                        modifier = Modifier.size(28.dp)
                    )
                }
                results?.let {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${it[index].roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PredictionSection(
    isLocked: Boolean,
    percentages: FixturePredictions.Response.Predictions.Percent?,
    advice: String?,
    homeLogo: String?,
    awayLogo: String?,
    onUnlockClicked: () -> Unit,
) {
    if (!isLocked && percentages == null) return
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = stringResource(R.string.format_match_prediction).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.height(12.dp))
        if (isLocked) {
            LockedPrediction(onUnlockClicked)
        } else if (percentages != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PredictionChip(value = percentages.home, modifier = Modifier.weight(1f)) {
                    FootImage(url = homeLogo, modifier = Modifier.size(20.dp))
                }
                PredictionChip(value = percentages.draw, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "X",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                PredictionChip(value = percentages.away, modifier = Modifier.weight(1f)) {
                    FootImage(url = awayLogo, modifier = Modifier.size(20.dp))
                }
            }
            advice?.let { text ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.expert_advice),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PredictionChip(
    value: String?,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .height(40.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading()
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value ?: "0%",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun LockedPrediction(onUnlockClicked: () -> Unit) {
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
                text = stringResource(R.string.prediction_locked),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.watch_ad_unlock_desc),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            designsystem.component.SplitHubButton(
                onClick = onUnlockClicked,
                text = {
                    Text(
                        text = stringResource(R.string.watch_ad_to_unlock),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            )
        }
    }
}
