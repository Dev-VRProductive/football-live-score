package com.football.score.matches.ui.detail.tabItem.component

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.football.model.FixturePredictions
import com.football.ui.rememberLogoColor
import com.football.ui.visibleOn
import designsystem.F11Card
import designsystem.component.FootImage

private data class ComparisonMetric(
    val title: String,
    val homeValue: String,
    val awayValue: String,
    val homeProgress: Float,
    val awayProgress: Float
)

@Composable
fun TeamComparisonCard(
    comparison: FixturePredictions.Response.Comparison,
    homeTeamName: String,
    homeTeamLogo: String?,
    awayTeamName: String,
    awayTeamLogo: String?,
    modifier: Modifier = Modifier
) {
    val defaultHomeColor = Color(0xFFE53935)
    val defaultAwayColor = Color(0xFF1E88E5)
    // Crest colours can match the card itself (black on dark), so they're lifted until they show
    val surface = MaterialTheme.colorScheme.surface
    val homeColor by animateColorAsState(
        rememberLogoColor(homeTeamLogo, defaultHomeColor).visibleOn(surface),
        label = "comparisonHomeColor"
    )
    val awayColor by animateColorAsState(
        rememberLogoColor(awayTeamLogo, defaultAwayColor).visibleOn(surface),
        label = "comparisonAwayColor"
    )

    fun parseMetric(title: String, home: String?, away: String?): ComparisonMetric? {
        if (home.isNullOrBlank() && away.isNullOrBlank()) return null
        val homeDisplay = home?.takeIf { it.isNotBlank() } ?: "0%"
        val awayDisplay = away?.takeIf { it.isNotBlank() } ?: "0%"
        val homeVal = homeDisplay.replace("%", "").trim().toFloatOrNull() ?: 0f
        val awayVal = awayDisplay.replace("%", "").trim().toFloatOrNull() ?: 0f
        val total = homeVal + awayVal
        val (homeProgress, awayProgress) = if (total > 0f) {
            (homeVal / 100f) to (awayVal / 100f)
        } else {
            0.5f to 0.5f
        }
        return ComparisonMetric(
            title = title,
            homeValue = if (homeDisplay.endsWith("%")) homeDisplay else "$homeDisplay%",
            awayValue = if (awayDisplay.endsWith("%")) awayDisplay else "$awayDisplay%",
            homeProgress = homeProgress,
            awayProgress = awayProgress
        )
    }

    val metrics = buildList {
        parseMetric(stringResource(R.string.overall), comparison.total?.home, comparison.total?.away)?.let { add(it) }
        parseMetric(stringResource(R.string.form), comparison.form?.home, comparison.form?.away)?.let { add(it) }
        parseMetric(stringResource(R.string.attack), comparison.att?.home, comparison.att?.away)?.let { add(it) }
        parseMetric(stringResource(R.string.defense), comparison.def?.home, comparison.def?.away)?.let { add(it) }
        parseMetric(stringResource(R.string.h2h), comparison.h2h?.home, comparison.h2h?.away)?.let { add(it) }
        parseMetric(stringResource(R.string.goals), comparison.goals?.home, comparison.goals?.away)?.let { add(it) }
        parseMetric("Poisson", comparison.poissonDistribution?.home, comparison.poissonDistribution?.away)?.let { add(it) }
    }

    if (metrics.isEmpty()) return

    F11Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            // Header: Title + Tag
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.team_comparison),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "H2H STATS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Teams Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home Team
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    FootImage(
                        url = homeTeamLogo,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = homeTeamName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(1.5.dp))
                                .background(homeColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // VS Badge
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Away Team
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Column(
                        modifier = Modifier.weight(1f, fill = false),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = awayTeamName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(1.5.dp))
                                .background(awayColor)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    FootImage(
                        url = awayTeamLogo,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                thickness = 0.8.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
            )
            Spacer(modifier = Modifier.height(4.dp))

            // Stat comparison rows
            metrics.forEach { metric ->
                StatComparisonRow(
                    title = metric.title,
                    homeValue = metric.homeValue,
                    awayValue = metric.awayValue,
                    homeProgress = metric.homeProgress,
                    awayProgress = metric.awayProgress,
                    homeColor = homeColor,
                    awayColor = awayColor
                )
            }
        }
    }
}
