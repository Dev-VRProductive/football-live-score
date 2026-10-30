package com.football.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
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
import com.football.common.extensions.liveMatchesShortTags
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
    fixtureType: FixtureType = FixtureType.LISTING,
    showLeagueHeader: Boolean = false,
    onLeagueClick: ((League) -> Unit)? = null
) {
    fixtureItem.value.apply {
        // Same neutral card for every match (no per-club colours)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.04f),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                    shape = RoundedCornerShape(12.dp)
                )
                .clip(RoundedCornerShape(12.dp))
                .debounceClick {
                    onFixtureClick.invoke(fixtureItem.value.originalData)
                }
                // Found by the baseline profile generator (:benchmark), whatever teams are playing
                .testTag("match_row")
        ) {
            if (fixtureType != FixtureType.LISTING || showLeagueHeader) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val roundOrDate = originalData.league?.round?.takeIf { it.isNotBlank() }
                        ?: date.toDayDateFormatYear().toStringOrEmpty()
                    Text(
                        text = if (showLeagueHeader) roundOrDate else date.toDayDateFormatYear().toStringOrEmpty(),
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.Gray
                        )
                    )

                    if (fixtureType != FixtureType.H2H && !showLeagueHeader) {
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
                        val currentLeague = originalData.league
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color(0xFF2C2C2C), RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (onLeagueClick != null && currentLeague != null) {
                                        Modifier.clickable { onLeagueClick(currentLeague) }
                                    } else Modifier
                                )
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

            val isInProgress = statusShort.uppercase() in liveMatchesShortTags()
            val hasLatestEvent = isInProgress && !latestEventText.isNullOrBlank()
            val currentElapsed = elapsed

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = if (showLeagueHeader) 6.dp else 12.dp,
                        bottom = if (hasLatestEvent) 6.dp else 12.dp
                    )
            ) {
                // Status Badge (Fixed Width)
                if (fixtureType != FixtureType.TEAMS) {
                    Box(
                        modifier = Modifier.width(42.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        val displayStatus = when {
                            statusShort.uppercase() == "PST" -> "PP"
                            statusShort.uppercase() == "CANC" -> "CAN"
                            statusShort.uppercase() in listOf("NS", "TBD") -> ""
                            isInProgress && statusShort.uppercase() != "HT" && currentElapsed != null && currentElapsed > 0 -> "${currentElapsed}'"
                            else -> statusShort.uppercase()
                        }

                        if (displayStatus.isNotEmpty()) {
                            val badgeBg = if (isInProgress) GreenColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant
                            val badgeTextColor = if (isInProgress) GreenColor else MaterialTheme.colorScheme.onSurfaceVariant

                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 28.dp, minHeight = 28.dp)
                                    .background(
                                        badgeBg,
                                        CircleShape
                                    )
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = displayStatus,
                                    color = badgeTextColor,
                                    fontSize = if (displayStatus.length > 3) 9.sp else 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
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

            if (hasLatestEvent) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(GreenColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = latestEventText.orEmpty(),
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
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

@Preview
@Composable
fun MatchItemLivePreview() {
    MatchItem(
        fixtureItem = StableMatchUiModel(
            MatchUiModel(
                id = 2,
                date = "2023-10-21T15:00:00+00:00",
                status = "Second Half",
                statusShort = "2H",
                elapsed = 74,
                latestEventText = "⚽ 74' B. Fernandes",
                latestEventType = "Goal",
                time = "2023-10-21T15:00:00+00:00",
                homeTeamName = "Man United",
                homeTeamLogo = "",
                homeTeamScore = "2",
                homeTeamId = 33,
                homeWinner = true,
                awayTeamName = "Liverpool",
                awayTeamLogo = "",
                awayTeamScore = "1",
                awayTeamId = 40,
                awayWinner = false,
                homeRedCards = 0,
                awayRedCards = 1,
                leagueName = "Premier League",
                leagueLogo = "",
                originalData = Fixtures.Response(
                    fixture = Fixtures.Response.Fixture(
                        date = "2023-10-21T15:00:00+00:00",
                        id = 2,
                        periods = null,
                        status = Fixtures.Response.Fixture.Status(
                            short = "2H",
                            long = "Second Half",
                            elapsed = 74
                        ),
                        timestamp = 1666364400,
                        timezone = "UTC",
                        venue = null
                    ),
                    goals = Fixtures.Response.Goals(home = 2, away = 1),
                    league = League(name = "Premier League"),
                    score = null,
                    teams = Fixtures.Response.Teams(),
                    events = emptyList()
                )
            )
        ),
        onFixtureClick = {}
    )
}

