package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.PollStats
import com.football.score.matches.ui.detail.MatchDetailUiIntent
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.score.matches.ui.detail.tabItem.component.MatchPollCard
import com.football.score.matches.ui.detail.tabItem.component.isPollOpen
import com.football.score.matches.ui.detail.tabItem.component.TeamComparisonCard

@Composable
fun PredictionScreen(
    fixtureId: String,
    viewModel: MatchDetailViewModel = hiltViewModel()
) {
    val matchDetailsByResult: Result<FixtureDetail.Response> by viewModel.matchDetails.collectAsStateWithLifecycle()
    val pollStats: PollStats by viewModel.pollStats.collectAsStateWithLifecycle()
    val userVote: String? by viewModel.userVote.collectAsStateWithLifecycle()
    val predictionsByResult: Result<FixturePredictions> by viewModel.predictions.collectAsStateWithLifecycle()
    val h2hByResult: Result<FixtureH2H> by viewModel.h2h.collectAsStateWithLifecycle()
    val isUnlocked by viewModel.isPredictionUnlocked.collectAsStateWithLifecycle()
    val rewardedAdUnit by viewModel.rewardedAdUnit.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? android.app.Activity

    val matchDetails = (matchDetailsByResult as? Result.Success)?.data
    val predictions = (predictionsByResult as? Result.Success)?.data
    val h2h = (h2hByResult as? Result.Success)?.data
    // A cancelled, abandoned or awarded match lands here too; its poll is gone, so nothing is logged or loaded
    val pollOpen = isPollOpen(matchDetails?.fixture?.status?.short)

    LaunchedEffect(pollOpen) {
        if (!pollOpen) return@LaunchedEffect
        viewModel.logPollView()
        viewModel.onIntent(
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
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
                                viewModel.logPollSkip()
                            } else {
                                viewModel.logPollVote(vote)
                                viewModel.onIntent(
                                    MatchDetailUiIntent.LogPollOptionVoted(
                                        pollId = fixtureId,
                                        fixtureId = fixtureId,
                                        selectedOptionId = vote
                                    )
                                )
                            }
                            viewModel.submitVote(fixtureId.toInt(), vote)
                        },
                        onVotedOrSkipped = {},
                        isLocked = !isUnlocked,
                        onUnlockClicked = {
                            viewModel.logPollUnlockClicked()
                            activity?.let {
                                com.football.score.app.ads.manager.RewardedAdManager.showAd(
                                    activity = it,
                                    onRewardEarned = {
                                        viewModel.handleRewardEarned()
                                    },
                                    onAdClosed = {}
                                )
                            }
                        },
                        onShareClicked = { option ->
                            viewModel.logPollShare(option)
                        }
                    )
                }
            }
        }

        // Team Comparison Section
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
    }
}
