package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.PollStats
import com.football.model.navigation.PlayerNav
import com.football.score.matches.ui.detail.MatchDetailUiIntent
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.score.matches.ui.detail.tabItem.component.BettingOddsCard
import com.football.score.matches.ui.detail.tabItem.component.MOTMCard
import com.football.score.matches.ui.detail.tabItem.component.MatchInfoCard
import com.football.score.matches.ui.detail.tabItem.component.MatchPollCard
import com.football.score.matches.ui.detail.tabItem.component.isPollOpen
import com.football.score.matches.ui.detail.tabItem.component.TeamComparisonCard
import com.football.score.matches.ui.detail.tabItem.component.TopPlayersCard

@Composable
fun InsightsScreen(
    fixtureId: String,
    onPlayerClick: (PlayerNav) -> Unit = {},
    onVideoClick: (String) -> Unit = {},
    matchHighlightsSlot: (@Composable (homeTeam: String, awayTeam: String) -> Unit)? = null,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    val matchDetailsByResult: Result<FixtureDetail.Response> by matchDetailViewModel.matchDetails.collectAsStateWithLifecycle()
    val pollStats: PollStats by matchDetailViewModel.pollStats.collectAsStateWithLifecycle()
    val userVote: String? by matchDetailViewModel.userVote.collectAsStateWithLifecycle()
    val predictionsByResult: Result<FixturePredictions> by matchDetailViewModel.predictions.collectAsStateWithLifecycle()
    val h2hByResult: Result<FixtureH2H> by matchDetailViewModel.h2h.collectAsStateWithLifecycle()
    val isUnlocked by matchDetailViewModel.isPredictionUnlocked.collectAsStateWithLifecycle()
    val rewardedAdUnit by matchDetailViewModel.rewardedAdUnit.collectAsStateWithLifecycle()
    val oddsResult by matchDetailViewModel.odds.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val activity = context as? android.app.Activity

    val matchDetails = (matchDetailsByResult as? Result.Success)?.data
    val predictions = (predictionsByResult as? Result.Success)?.data
    // Once the match is over the poll is gone, so neither it nor its unlock ad is logged or loaded
    val pollOpen = isPollOpen(matchDetails?.fixture?.status?.short)

    LaunchedEffect(Unit) {
        matchDetailViewModel.logEvent(com.football.analytics.AnalyticsEvent.TabName.INSIGHTS)
    }

    LaunchedEffect(pollOpen) {
        if (!pollOpen) return@LaunchedEffect
        matchDetailViewModel.logPollView()
        matchDetailViewModel.onIntent(
            MatchDetailUiIntent.LogPollViewed(
                pollId = fixtureId,
                pollQuestion = "Match Prediction Poll",
                fixtureId = fixtureId
            )
        )
    }

    LaunchedEffect(pollOpen, isUnlocked, rewardedAdUnit) {
        if (pollOpen && !isUnlocked && rewardedAdUnit != null) {
            com.football.score.app.ads.manager.RewardedAdManager.loadAd(
                context,
                adUnit = rewardedAdUnit
            )
        }
    }

    val isMatchFinished = remember(matchDetails) {
        matchDetails?.fixture?.status?.short?.let {
            it == "FT" || it == "AET" || it == "PEN"
        } ?: false
    }

    val motmId = remember(matchDetails) {
        matchDetails?.let { matchDetailViewModel.getMotmPlayerId(it) }
    }

    val motmPlayer = remember(matchDetails, motmId) {
        matchDetails?.players?.flatMap { it?.players ?: emptyList() }
            ?.find { it?.player?.id == motmId }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Match Poll Card (Prediction & Expert Advice)
        item {
            matchDetails?.let { detail ->
                val fixture = detail.fixture
                val teams = detail.teams
                val predictionsResponse = predictions?.response?.firstOrNull()
                val percents = predictionsResponse?.predictions?.percent
                val advice = predictionsResponse?.predictions?.advice

                if (fixture != null && pollOpen) {
                    MatchPollCard(
                        fixtureInfo = fixture,
                        homeTeam = teams?.home,
                        awayTeam = teams?.away,
                        percentages = percents,
                        advice = advice,
                        savedVote = userVote,
                        globalStats = pollStats,
                        onVoteClicked = { vote ->
                            if (vote == "SKIP") {
                                matchDetailViewModel.logPollSkip()
                            } else {
                                matchDetailViewModel.logPollVote(vote)
                                matchDetailViewModel.onIntent(
                                    MatchDetailUiIntent.LogPollOptionVoted(
                                        pollId = fixtureId,
                                        fixtureId = fixtureId,
                                        selectedOptionId = vote
                                    )
                                )
                            }
                            matchDetailViewModel.submitVote(fixtureId.toInt(), vote)
                        },
                        onVotedOrSkipped = {},
                        isLocked = !isUnlocked,
                        onUnlockClicked = {
                            matchDetailViewModel.logPollUnlockClicked()
                            activity?.let {
                                com.football.score.app.ads.manager.RewardedAdManager.showAd(
                                    activity = it,
                                    onRewardEarned = {
                                        matchDetailViewModel.handleRewardEarned()
                                    },
                                    onAdClosed = {}
                                )
                            }
                        },
                        onShareClicked = { option ->
                            matchDetailViewModel.logPollShare(option)
                        }
                    )
                }
            }
        } // 7. Match Info Card (Venue, Referee, Kickoff Info)
        matchDetails?.fixture?.let { fixture ->
            item {
                MatchInfoCard(fixtureInfo = fixture)
            }
        }
        // 2. Team Comparison Section
        predictions?.response?.firstOrNull()?.comparison?.let { comp ->
            item {
                val predTeams = predictions.response?.firstOrNull()?.teams
                val homeName = matchDetails?.teams?.home?.name
                    ?: predTeams?.home?.name.orEmpty()
                val homeLogo = matchDetails?.teams?.home?.logo
                    ?: predTeams?.home?.logo
                val awayName = matchDetails?.teams?.away?.name
                    ?: predTeams?.away?.name.orEmpty()
                val awayLogo = matchDetails?.teams?.away?.logo
                    ?: predTeams?.away?.logo

                TeamComparisonCard(
                    comparison = comp,
                    homeTeamName = homeName,
                    homeTeamLogo = homeLogo,
                    awayTeamName = awayName,
                    awayTeamLogo = awayLogo
                )
            }
        }

        // 3. Man of the Match (if finished)
        if (isMatchFinished && motmPlayer != null) {
            item {
                val teamLogo = matchDetails?.players?.find { team ->
                    team?.players?.any { it?.player?.id == motmId } == true
                }?.team?.logo
                MOTMCard(player = motmPlayer, teamLogo = teamLogo)
            }
        }

        // 4. Top Rated Players
        if (!matchDetails?.players.isNullOrEmpty()) {
            item {
                TopPlayersCard(matchPlayers = matchDetails.players)
            }
        }

        // 5. Betting Odds Card
        if (oddsResult is Result.Success) {
            item {
                val odds = (oddsResult as Result.Success).data
                BettingOddsCard(odds = odds)
            }
        }

        // 6. Match Highlights (if finished)
        if (isMatchFinished && matchDetails?.fixture?.id != null) {
            item {
                val homeTeam = matchDetails.teams?.home?.name.orEmpty()
                val awayTeam = matchDetails.teams?.away?.name.orEmpty()
                if (homeTeam.isNotEmpty() && awayTeam.isNotEmpty()) {
                    matchHighlightsSlot?.invoke(homeTeam, awayTeam)
                }
            }
        }


    }
}
