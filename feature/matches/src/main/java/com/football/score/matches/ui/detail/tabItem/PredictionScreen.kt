package com.football.score.matches.ui.detail.tabItem

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.common.result.Result
import com.football.model.FixturePredictions
import com.football.score.matches.ui.detail.MatchDetailViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.component.CommonPullToRefresh
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun PredictionScreen(
    modifier: Modifier = Modifier,
    fixtureId: Int,
    matchDetailViewModel: MatchDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }

    var fixturePredictionsResult by remember { mutableStateOf<Result<FixturePredictions>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            matchDetailViewModel.getPredictions(fixtureId).collectLatest {
                fixturePredictionsResult = it
                delay(1000)
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(Unit) {
        matchDetailViewModel.getPredictions(fixtureId).collectLatest {
            fixturePredictionsResult = it
        }

    }
    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (fixturePredictionsResult) {
            is Result.Error -> {
                Error(errorType= ErrorType.PREDICTION,)

            }

            is Result.Success -> {
                val schedule = (fixturePredictionsResult as Result.Success).data.response
                if (schedule?.isEmpty() == true) {
                    Error(errorType= ErrorType.PREDICTION,)
                } else {
                    PredictionListing(predictions = (fixturePredictionsResult as Result.Success).data.response)
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun PredictionListing(modifier: Modifier = Modifier,predictions:List<FixturePredictions.Response?>?) {

}