package com.football.score.matches.ui.detail.tabItem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.FixturePredictions
import com.football.model.PollStats
import com.football.score.database.model.MatchPoll
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.score.matches.ui.detail.tabItem.component.MatchPollCard

@Composable
fun PredictionScreen(
    fixtureId: String,
    viewModel: MatchDetailViewModel = hiltViewModel()
) {
    val matchDetailsByResult: Result<FixtureDetail.Response> by viewModel.matchDetails.collectAsStateWithLifecycle()
    val pollStats: PollStats by viewModel.pollStats.collectAsStateWithLifecycle()
    val userVote: MatchPoll? by viewModel.userVote.collectAsStateWithLifecycle()
    val predictionsByResult: Result<FixturePredictions> by viewModel.predictions.collectAsStateWithLifecycle()

    val matchDetails = (matchDetailsByResult as? Result.Success)?.data
    val predictions = (predictionsByResult as? Result.Success)?.data

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
    ) {
        item {
            matchDetails?.let { detail ->
                val fixture = detail.fixture
                val teams = detail.teams
                val percents = predictions?.response?.firstOrNull()?.predictions?.percent

                if (fixture != null) {
                    MatchPollCard(
                        fixtureInfo = fixture,
                        homeTeam = teams?.home,
                        awayTeam = teams?.away,
                        percentages = percents,
                        savedVote = userVote?.vote,
                        globalStats = pollStats,
                        onVoteClicked = { vote ->
                            viewModel.submitVote(fixtureId.toInt(), vote)
                        },
                        onVotedOrSkipped = {
                            // Already handled in MatchPollCard's state
                        }
                    )
                }
            }
        }
    }
}
