package com.football.score.matches.ui.detail

import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.football.common.R
import com.football.common.extensions.MatchDetailRoute
import com.football.common.extensions.canShowElapsedTime
import com.football.common.extensions.formatTimeStamp
import com.football.common.extensions.getLocalizedFixtureStatus
import com.football.common.extensions.isTimestampToday
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.navigation.TeamNav
import com.football.ui.LiveStatus
import com.football.ui.KickoffTime
import com.football.ui.TimerWithFutureTimestamp
import com.football.ui.toKickoffDate
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.debounceClick
import designsystem.theme.FootballTheme

// The API fills score.halftime while the first half is still running.
private val STATUSES_AFTER_HALF_TIME = setOf("HT", "2H", "ET", "BT", "P", "FT", "AET", "PEN")

@Composable
fun MatchHeader(
    matchDetailArgs: MatchDetailRoute,
    matchDetailsResult: Result<FixtureDetail.Response>,
    isFetchingFreshData: Boolean = false,
    progress: Float = 1f,
    onFlagClick: ((TeamNav) -> Unit)?,
    onHeightMeasured: ((androidx.compose.ui.unit.Dp) -> Unit)? = null
) {
    val matchData = (matchDetailsResult as? Result.Success)?.data
    // A match opened from a link carries only its id in the route, so the teams come from the loaded match
    val homeTeam = matchData?.teams?.home
    val awayTeam = matchData?.teams?.away
    val homeTeamId = homeTeam?.id ?: matchDetailArgs.teamId1.toIntOrNull()
    val awayTeamId = awayTeam?.id ?: matchDetailArgs.teamId2.toIntOrNull()
    val homeName = homeTeam?.name?.takeIf { it.isNotBlank() } ?: matchDetailArgs.team1Name
    val awayName = awayTeam?.name?.takeIf { it.isNotBlank() } ?: matchDetailArgs.team2Name
    val homeLogo = homeTeam?.logo?.takeIf { it.isNotBlank() } ?: matchDetailArgs.team1Logo
    val awayLogo = awayTeam?.logo?.takeIf { it.isNotBlank() } ?: matchDetailArgs.team2Logo
    val density = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .statusBarsPadding()
            .onGloballyPositioned { coordinates ->
                if (progress > 0.95f && matchData != null) {
                    val measuredHeight = with(density) { coordinates.size.height.toDp() }
                    onHeightMeasured?.invoke(measuredHeight)
                }
            }
            .graphicsLayer {
                // Fades out over the first 65% of the collapse instead of the whole range, so the
                // hero is fully gone before the compact toolbar (titleAlpha in
                // FixtureDetailAppBar) finishes forming — a narrow handoff instead of both halves
                // sitting half-transparent for most of the gesture.
                alpha = ((progress - 0.35f) / 0.65f).coerceIn(0f, 1f)
                translationY = (1f - progress) * -100f
            }
    ) {
        Spacer(modifier = Modifier.height(lerp(0.dp, 56.dp, progress)))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {

            // HOME TEAM (Left)
            Column(
                Modifier
                    .weight(0.33f)
                    .padding(start = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FootImage(
                    url = homeLogo.toStringOrEmpty(),
                    contentDescription = stringResource(R.string.home),
                    modifier = Modifier
                        .size(lerp(30.dp, 60.dp, progress))
                        .debounceClick {
                            onFlagClick?.invoke(
                                TeamNav(
                                    logo = homeLogo,
                                    name = homeName,
                                    id = homeTeamId?.toString() ?: matchDetailArgs.teamId1
                                )
                            )
                        })
                Spacer(modifier = Modifier.size(lerp(0.dp, 6.dp, progress)))
                Text(
                    text = homeName.toStringOrEmpty(),
                    textAlign = TextAlign.Center,
                    fontSize = lerp(12.sp, 14.sp, progress),
                    lineHeight = 16.sp,
                    style = TextStyle(
                        color = Color.White, fontWeight = FontWeight.Bold
                    ), maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val context = LocalContext.current

            MinSpace()
            
            // CENTER (Score/Status)
            Column(
                modifier = Modifier
                    .weight(0.34f)
                    .align(Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                if (matchData != null) {
                    matchData.apply {
                        if (this.fixture?.status?.short.toStringOrEmpty() == "NS") {
                            this.fixture?.timestamp?.let {
                                if (it.isTimestampToday()) {
                                    TimerWithFutureTimestamp(
                                        modifier = Modifier.fillMaxWidth(),
                                        it,
                                        timeZone = this.fixture?.timezone.toStringOrEmpty()
                                    )
                                } else {
                                    Text(
                                        text = it.toKickoffDate(),
                                        color = Color.White.copy(alpha = 0.85f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                        fontSize = 15.sp
                                    )
                                    KickoffTime(it)
                                }
                            }
                        } else if (this.goals != null && this.goals?.home != null && this.goals?.away != null) {
                            if (this.fixture?.status?.short.toStringOrEmpty() == "LIVE") {
                                Row(
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LiveStatus(modifier = Modifier.size(4.dp))
                                    MinSpace()
                                    Text(
                                        text = stringResource(id = R.string.live),
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            // AnimatedContent keyed on the score string itself: it only replays
                            // when a goal actually changes the text, not on every recomposition
                            // (elapsed-time ticks, other field updates) — a live score that just
                            // repaints instantly on every FCM push reads as static/unresponsive
                            // next to competitors that visibly celebrate the change.
                            AnimatedContent(
                                targetState = "${this.goals?.home.toStringOrEmpty()} - ${this.goals?.away.toStringOrEmpty()}",
                                transitionSpec = {
                                    (scaleIn(initialScale = 0.6f, animationSpec = tween(280)) + fadeIn(animationSpec = tween(280)))
                                        .togetherWith(scaleOut(targetScale = 1.35f, animationSpec = tween(180)) + fadeOut(animationSpec = tween(180)))
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = "scoreChange"
                            ) { scoreText ->
                                Text(
                                    text = scoreText,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                    style = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                            if (this.fixture?.status?.short?.canShowElapsedTime() == true && this.fixture?.status?.elapsed != null) {
                                val elapsed = this.fixture?.status?.elapsed
                                val extra = this.fixture?.status?.extra
                                val extraText = if (!extra.isNullOrBlank() && extra != "0") "+$extra" else ""
                                // The minute the API sends and nothing more: the data has no seconds,
                                // so a seconds clock would only be a guess. A blinking dot to its
                                // right shows the match is live.
                                val blink = rememberInfiniteTransition(label = "liveDot")
                                val blinkPhase by blink.animateFloat(
                                    initialValue = 0f,
                                    targetValue = 1f,
                                    animationSpec = infiniteRepeatable(tween(durationMillis = 1_000, easing = LinearEasing)),
                                    label = "liveDotBlink"
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AnimatedContent(
                                        targetState = "$elapsed$extraText'",
                                        transitionSpec = { fadeIn(tween(250)).togetherWith(fadeOut(tween(200))) },
                                        label = "liveMinuteText"
                                    ) { minuteText ->
                                        Text(
                                            text = minuteText,
                                            color = Color.White,
                                            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFF3B30).copy(alpha = if (blinkPhase < 0.5f) 1f else 0.2f))
                                    )
                                }
                            }
                            Text(
                                text = context.getLocalizedFixtureStatus(this.fixture?.status?.short.toStringOrEmpty()),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                                style = TextStyle(fontWeight = FontWeight.Light),
                                fontSize = 14.sp
                            )
                        } else {
                            Text(
                                text = context.getLocalizedFixtureStatus(this.fixture?.status?.short.toStringOrEmpty()),
                                textAlign = TextAlign.Center,
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (this.score?.halftime?.home != null &&
                            this.fixture?.status?.short.toStringOrEmpty()
                                .uppercase() in STATUSES_AFTER_HALF_TIME
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(
                                    R.string.ht_score,
                                    this.score?.halftime?.home.toString(),
                                    this.score?.halftime?.away.toString()
                                ),
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    MatchHeaderCenterSkeleton()
                }
            }
            MinSpace()
            
            // AWAY TEAM (Right)
            Column(
                modifier = (Modifier
                    .weight(0.33f)
                    .padding(end = 5.dp)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FootImage(
                    url = awayLogo.toStringOrEmpty(),
                    contentDescription = stringResource(R.string.away),
                    modifier = Modifier
                        .size(lerp(30.dp, 60.dp, progress))
                        .debounceClick {
                            onFlagClick?.invoke(
                                TeamNav(
                                    logo = awayLogo,
                                    name = awayName,
                                    id = awayTeamId?.toString() ?: matchDetailArgs.teamId2
                                )
                            )
                        })
                Spacer(modifier = Modifier.size(lerp(0.dp, 6.dp, progress)))
                Text(
                    text = awayName.toStringOrEmpty(),
                    textAlign = TextAlign.Center,
                    fontSize = lerp(12.sp, 14.sp, progress),
                    lineHeight = 16.sp,
                    style = TextStyle(
                        color = Color.White, fontWeight = FontWeight.Bold,
                    ), maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }


        }

        // Scorers Section
        val goals = matchData?.events?.filter { 
            it?.type.toStringOrEmpty().lowercase().contains("goal") && 
            it?.player?.name.toStringOrEmpty().isNotEmpty() && 
            it?.player?.name.toStringOrEmpty() != "null" 
        } ?: emptyList()

        if (progress > 0.8f && goals.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Top
            ) {
                // Home Scorers
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    goals.filter { homeTeamId != null && it?.team?.id == homeTeamId }.forEach { goal ->
                        Text(
                            text = "${goal?.player?.name} ${goal?.time?.elapsed ?: ""}'${if (goal?.time?.extra != "0" && goal?.time?.extra != null) "+" + goal.time?.extra else ""}",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Icon(
                    painter = painterResource(id = R.drawable.goal_event),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier
                        .size(14.dp)
                        .padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Away Scorers
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                    goals.filter { awayTeamId != null && it?.team?.id == awayTeamId }.forEach { goal ->
                        Text(
                            text = "${goal?.time?.elapsed ?: ""}'${if (goal?.time?.extra != "0" && goal?.time?.extra != null) "+" + goal.time?.extra else ""} ${goal?.player?.name}",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Start,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Live progress strip: flush against the bottom edge of the whole header block, below the
        // scorers section when it is showing. Hidden while match data hasn't loaded yet, and also
        // hidden for matches with nothing dynamic to show (not started yet, or already finished) —
        // a permanently-empty or permanently-full bar isn't "progress", it's just a static line.
        if (matchData != null && isMatchProgressVisible(matchData.fixture)) {
            MatchProgressBar(fixture = matchData.fixture)
        }

        // Thin indeterminate bar confirming the seeded header (team names/score already painted
        // from nav args) is still waiting on the real fixtures?id= response — placed at the very
        // bottom of the header, below everything else (including MatchProgressBar), not at the
        // top. Never shown for the no-seed fallback path (matchData null), which already has its
        // own full MatchHeaderCenterSkeleton above.
        if (matchData != null && isFetchingFreshData) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = Color.White.copy(alpha = 0.85f),
                trackColor = Color.White.copy(alpha = 0.2f),
                strokeCap = StrokeCap.Square
            )
        }
    }
}

/**
 * Thin brand-green strip along the bottom of the header showing how far through the match we are.
 * `matchProgressFraction` (not `progress`) because this composable's enclosing scope already has a
 * `progress: Float` parameter driving the unrelated header-collapse/scroll animation above — reusing
 * that name here would shadow it and silently read the wrong value.
 */
@Composable
private fun MatchProgressBar(
    fixture: FixtureDetail.Response.Fixture?,
    modifier: Modifier = Modifier
) {
    val liveTimeFraction = matchProgressFraction(fixture)
    val animatedFraction by animateFloatAsState(
        targetValue = liveTimeFraction,
        label = "matchProgress"
    )
    LinearProgressIndicator(
        progress = { animatedFraction },
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp),
        // A bright lime green, not the brand green (DarkPurpleGray10 / 0xFF1DB954) the header
        // background already uses — that exact color was tried first and was invisible against
        // itself. This reads as clearly green while actually contrasting against the header.
        color = Color(0xFFB2FF59),
        // Thin (3.dp) and low-contrast (0.25 alpha) made the live fill hard to notice at a glance
        // — thicker plus a more visible track gives it real presence instead of reading as a hairline.
        trackColor = Color.White.copy(alpha = 0.4f),
        strokeCap = StrokeCap.Square
    )
}

/**
 * Whether there's anything meaningful for [MatchProgressBar] to show. A match that hasn't
 * started or has already finished renders as a permanently-empty or permanently-full static
 * line — not actual "progress" — so the bar is hidden entirely rather than showing that.
 */
private fun isMatchProgressVisible(fixture: FixtureDetail.Response.Fixture?): Boolean {
    val statusShort = fixture?.status?.short.toStringOrEmpty().lowercase()
    return statusShort !in setOf("tbd", "ns", "pst", "canc", "ft", "aet", "pen", "wo", "awd")
}

/**
 * Maps a fixture's status code + elapsed minutes to a 0f..1f completion fraction.
 */
private fun matchProgressFraction(fixture: FixtureDetail.Response.Fixture?): Float {
    val statusShort = fixture?.status?.short.toStringOrEmpty().lowercase()
    val elapsed = fixture?.status?.elapsed ?: 0
    return when (statusShort) {
        // Not started yet, or will never start/complete: nothing to show progress for.
        "tbd", "ns", "pst", "canc" -> 0f
        // Match has concluded by every route (full/extra time, penalties, walkover, admin award).
        "ft", "aet", "pen", "wo", "awd" -> 1f
        // Regulation play: 90 nominal minutes; coerced so injury time can't overflow the bar.
        "1h", "ht", "2h", "live" -> (elapsed / 90f).coerceIn(0f, 1f)
        // Extra time and its break/penalty prelude: 120 nominal minutes since ET runs past 90.
        "et", "bt", "p" -> (elapsed / 120f).coerceIn(0f, 1f)
        // Play stopped mid-match (suspended/interrupted/abandoned): freeze at wherever it stopped.
        "susp", "int", "abd" -> (elapsed / 90f).coerceIn(0f, 1f)
        // Unmapped status code: defensive default instead of crashing.
        else -> 0f
    }
}

/**
 * Pulsing placeholder shaped like the score/status block it replaces (a score-sized bar plus a
 * status-line-sized bar), so the header doesn't jump-cut from a bare spinner to full content and
 * so the loading state actually reads as "score loading" rather than a generic spinner.
 */
@Composable
private fun MatchHeaderCenterSkeleton() {
    val transition = rememberInfiniteTransition(label = "matchHeaderSkeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "matchHeaderSkeletonAlpha"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White.copy(alpha = alpha))
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .width(90.dp)
                .height(12.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = alpha * 0.7f))
        )
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "MatchHeader Loading (Light)", showBackground = true)
@Preview(name = "MatchHeader Loading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun MatchHeaderLoadingPreview() {
    FootballTheme {
        Surface {
            // Show just a loading indicator as MatchHeader needs complex args
            CircularProgressIndicator(
                modifier = androidx.compose.ui.Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(24.dp)
            )
        }
    }
}
