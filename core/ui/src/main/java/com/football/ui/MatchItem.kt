package com.football.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.FixtureType
import com.football.common.extensions.DrawColor
import com.football.common.extensions.GreenColor
import com.football.common.extensions.RedColor
import com.football.common.extensions.toDayDateFormatYear
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toStringOrEmpty
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.MatchUiModel
import com.football.ui.stability.StableMatchUiModel
import designsystem.component.SmallTeamIcon
import designsystem.component.debounceClick

/**
 * Shared in core:ui (not :feature:matches) because :feature:league and :feature:teams also
 * render match rows in their own tabs and previously had to depend on the matches feature
 * module directly just to reuse this one composable.
 *
 * Takes the @Immutable [StableMatchUiModel] wrapper rather than the plain [MatchUiModel] so
 * this per-row composable can still skip recomposition — :core:model has no Compose
 * dependency, so MatchUiModel itself can't carry that annotation.
 */
@Composable
fun MatchItem(
    fixtureItem: StableMatchUiModel,
    onFixtureClick: (Fixtures.Response) -> Unit,
    teamId: String? = null,
    fixtureType: FixtureType = FixtureType.LISTING
) {
    fixtureItem.value.apply {
        val homeColor = getTeamColor(homeTeamName)
        val awayColor = getTeamColor(awayTeamName)
        val startColor =
            if (homeColor != Color.Transparent) homeColor.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(
                alpha = 0.04f
            )
        val endColor =
            if (awayColor != Color.Transparent) awayColor.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(
                alpha = 0.04f
            )
        val cardBrush = Brush.horizontalGradient(listOf(startColor, endColor))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .background(
                    brush = cardBrush,
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            if (homeColor != Color.Transparent) homeColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface.copy(
                                alpha = 0.06f
                            ),
                            if (awayColor != Color.Transparent) awayColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface.copy(
                                alpha = 0.06f
                            )
                        )
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                .clip(RoundedCornerShape(12.dp))
                .debounceClick {
                    onFixtureClick.invoke(fixtureItem.value.originalData)
                }
        ) {
            if (fixtureType != FixtureType.LISTING) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = date.toDayDateFormatYear().toStringOrEmpty(),
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.Gray
                        )
                    )

                    if (fixtureType != FixtureType.H2H) {
                        Text(
                            text = leagueName.uppercase(),
                            modifier = Modifier
                                .background(Color(0xFF2C2C2C), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            style = TextStyle(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.LightGray
                            )
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color(0xFF2C2C2C), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            SmallTeamIcon(
                                url = leagueLogo,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = leagueName.uppercase(),
                                style = TextStyle(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.LightGray
                                )
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Status Badge (Fixed Width)
                if (fixtureType != FixtureType.TEAMS) {
                    Box(
                        modifier = Modifier.width(40.dp), // Slightly wider to ensure alignment
                        contentAlignment = Alignment.CenterStart
                    ) {
                        val displayStatus = when (statusShort.uppercase()) {
                            "PST" -> "PP"
                            "CANC" -> "CAN"
                            "NS", "TBD" -> ""
                            else -> statusShort.uppercase()
                        }

                        if (displayStatus.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = displayStatus,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Teams and Score/Time Content
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Home Team Name
                    Text(
                        text = homeTeamName,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 16.sp,
                        autoSize = FitLongestWord,
                        style = TextStyle(
                            fontWeight = if (homeWinner) FontWeight.Bold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Home Team Logo & Red Card
                    Box(contentAlignment = Alignment.TopEnd) {
                        SmallTeamIcon(
                            url = homeTeamLogo,
                            modifier = Modifier.size(24.dp)
                        )
                        if (homeRedCards > 0) {
                            Box(
                                modifier = Modifier
                                    .size(width = 6.dp, height = 8.dp)
                                    .offset(x = 4.dp, y = (-4).dp)
                                    .background(Color.Red, RoundedCornerShape(1.dp))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Score or Time
                    Box(
                        modifier = Modifier.width(62.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val isPostponedOrCancelled =
                            statusShort.uppercase() in listOf("PST", "CANC", "ABD")
                        val isNotStarted = statusShort.uppercase() in listOf("NS", "TBD")
                        val shouldShowScore =
                            homeTeamScore.isNotEmpty() && awayTeamScore.isNotEmpty() && !isPostponedOrCancelled && !isNotStarted

                        if (shouldShowScore) {
                            val backgroundColor = if (teamId != null) {
                                if (awayTeamScore == homeTeamScore) DrawColor
                                else if ((teamId.toIntOrDefault() == awayTeamId && awayWinner) || (teamId.toIntOrDefault() == homeTeamId && homeWinner)) GreenColor
                                else RedColor
                            } else Color.Transparent

                            Text(
                                text = "${homeTeamScore} - ${awayTeamScore}",
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (teamId != null) Color.White else MaterialTheme.colorScheme.primary,
                                modifier = if (teamId != null) Modifier
                                    .background(backgroundColor, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp) else Modifier
                            )
                        } else {
                            Text(
                                text = if (time.isNotEmpty()) time else statusShort,
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                style = TextStyle(
                                    textDecoration = if (isPostponedOrCancelled) TextDecoration.LineThrough else TextDecoration.None
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Away Team Logo & Red Card
                    Box(contentAlignment = Alignment.TopStart) {
                        SmallTeamIcon(
                            url = awayTeamLogo,
                            modifier = Modifier.size(24.dp)
                        )
                        if (awayRedCards > 0) {
                            Box(
                                modifier = Modifier
                                    .size(width = 6.dp, height = 8.dp)
                                    .offset(x = (-4).dp, y = (-4).dp)
                                    .background(Color.Red, RoundedCornerShape(1.dp))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Away Team Name
                    Text(
                        text = awayTeamName,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Start,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 16.sp,
                        autoSize = FitLongestWord,
                        style = TextStyle(
                            fontWeight = if (awayWinner) FontWeight.Bold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        }
    }
}

// Shrinks a team name only until its longest word fits on one line, so names wrap at
// spaces ("Manchester / City") instead of mid-word ("Bournemo / uth").
private data object FitLongestWord : TextAutoSize {
    private const val MAX_SP = 14f
    private const val MIN_SP = 11f

    override fun TextAutoSizeLayoutScope.getFontSize(
        constraints: Constraints,
        text: AnnotatedString,
    ): TextUnit {
        val words = text.text.split(' ').filter { it.isNotEmpty() }.map { AnnotatedString(it) }
        var size = MAX_SP
        while (size > MIN_SP &&
            words.any { performLayout(Constraints(), it, size.sp).size.width > constraints.maxWidth }
        ) {
            size -= 1f
        }
        return size.sp
    }
}

private fun getTeamColor(teamName: String): Color {
    val name = teamName.lowercase()
    return when {
        name.contains("real madrid") -> Color(0xFF00529F)
        name.contains("barcelona") -> Color(0xFF004D98)
        name.contains("manchester united") -> Color(0xFFDA291C)
        name.contains("manchester city") -> Color(0xFF6CABDD)
        name.contains("arsenal") -> Color(0xFFEF0107)
        name.contains("chelsea") -> Color(0xFF034694)
        name.contains("liverpool") -> Color(0xFFC8102E)
        name.contains("bayern") -> Color(0xFFDC052D)
        name.contains("dortmund") -> Color(0xFFFDE100)
        name.contains("psg") -> Color(0xFF004170)
        name.contains("juventus") -> Color(0xFF101010)
        name.contains("ac milan") -> Color(0xFFE31B23)
        name.contains("inter") -> Color(0xFF0066B2)
        name.contains("atletico") || name.contains("madrid") -> Color(0xFFE01E22)
        else -> Color.Transparent
    }
}

@Preview
@Composable
fun MatchItemPreview() {
    MatchItem(
        fixtureItem = StableMatchUiModel(
            MatchUiModel(
                id = 1,
                date = "2023-10-21T15:00:00+00:00",
                status = "Match Finished",
                statusShort = "FT",
                time = "2023-10-21T15:00:00+00:00",
                homeTeamName = "Home Team",
                homeTeamLogo = "",
                homeTeamScore = "2",
                homeTeamId = 10,
                homeWinner = true,
                awayTeamName = "Away Team",
                awayTeamLogo = "",
                awayTeamScore = "1",
                awayTeamId = 11,
                awayWinner = false,
                homeRedCards = 0,
                awayRedCards = 0,
                leagueName = "Premier League",
                leagueLogo = "",
                originalData = Fixtures.Response(
                    fixture = Fixtures.Response.Fixture(
                        date = "2023-10-21T15:00:00+00:00",
                        id = 1,
                        periods = null,
                        status = null,
                        timestamp = 1666364400,
                        timezone = "UTC",
                        venue = null
                    ),
                    goals = Fixtures.Response.Goals(home = 2, away = 1),
                    league = League(name = "Premier League"),
                    score = null,
                    teams = Fixtures.Response.Teams()
                )
            )
        ),
        onFixtureClick = {}
    )
}
