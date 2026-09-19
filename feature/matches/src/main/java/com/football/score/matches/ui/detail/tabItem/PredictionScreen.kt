package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.PollStats
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.score.matches.ui.detail.tabItem.component.MatchPollCard
import com.football.score.matches.ui.detail.tabItem.component.StatComparisonRow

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

    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? android.app.Activity

    LaunchedEffect(Unit) {
        viewModel.logPollView()
    }

    LaunchedEffect(isUnlocked) {
        if (!isUnlocked) {
            viewModel.loadRewardedAd(context)
        }
    }

    val matchDetails = (matchDetailsByResult as? Result.Success)?.data
    val predictions = (predictionsByResult as? Result.Success)?.data
    val h2h = (h2hByResult as? Result.Success)?.data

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

                if (fixture != null) {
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
                        }
                    )
                }
            }
        }

        // Team Comparison Section
        predictions?.response?.firstOrNull()?.comparison?.let { comp ->
            item {
                Text(
                    text = "Team Comparison",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                )
            }

            item {
                val homeColor = MaterialTheme.colorScheme.primary
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = if (!isUnlocked) Modifier.graphicsLayer(alpha = 0.5f) else Modifier
                    ) {
                        comp.form?.let {
                            StatComparisonRow(
                                title = "Form",
                                homeValue = it.home ?: "0%",
                                awayValue = it.away ?: "0%",
                                homeProgress = (it.home?.replace("%", "")?.toFloatOrNull()
                                    ?: 0f) / 100f,
                                awayProgress = (it.away?.replace("%", "")?.toFloatOrNull()
                                    ?: 0f) / 100f,
                                homeColor = homeColor
                            )
                        }
                        comp.att?.let {
                            StatComparisonRow(
                                title = "Attack",
                                homeValue = it.home ?: "0%",
                                awayValue = it.away ?: "0%",
                                homeProgress = (it.home?.replace("%", "")?.toFloatOrNull()
                                    ?: 0f) / 100f,
                                awayProgress = (it.away?.replace("%", "")?.toFloatOrNull()
                                    ?: 0f) / 100f,
                                homeColor = homeColor
                            )
                        }
                        comp.def?.let {
                            StatComparisonRow(
                                title = "Defense",
                                homeValue = it.home ?: "0%",
                                awayValue = it.away ?: "0%",
                                homeProgress = (it.home?.replace("%", "")?.toFloatOrNull()
                                    ?: 0f) / 100f,
                                awayProgress = (it.away?.replace("%", "")?.toFloatOrNull()
                                    ?: 0f) / 100f,
                                homeColor = homeColor
                            )
                        }
                    }

                    if (!isUnlocked) {
                        Surface(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable {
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
                            color = Color.Transparent
                        ) {}
                    }
                }
            }
        }
    }
}
