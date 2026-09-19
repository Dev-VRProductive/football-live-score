package com.football.score.player.ui.detail.tabItem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Trophies
import com.football.score.player.ui.detail.PlayerDetailViewModel
import com.football.ui.ItemError
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh
import designsystem.component.Space
import designsystem.theme.FootballTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun PlayerTrophiesScreen(
    modifier: Modifier = Modifier,
    viewModel: PlayerDetailViewModel = hiltViewModel()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var trophiesResult by remember {
        mutableStateOf<Result<Trophies>>(
            Result.Loading()
        )
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            trophiesResult = Result.Loading()
            viewModel.getTrophies(viewModel.playerId.toStringOrEmpty()).collectLatest {
                trophiesResult = it
            }
            delay(1000)
            isRefreshing = false
        }
    }
    LaunchedEffect(Unit) {
        onRefresh()
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (trophiesResult) {
            is Result.Error -> {
                TrophiesError(
                    throwable = (trophiesResult as Result.Error).exception,
                    onRefresh = onRefresh
                )
            }

            is Result.Success -> {
                val data = (trophiesResult as Result.Success).data
                if (data.response.isNullOrEmpty()) {
                    TrophiesError(onRefresh = onRefresh)
                } else {
                    TrophiesListScreen(
                        trophies = data,
                    )
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun TrophiesError(throwable: Throwable? = Exception(), onRefresh: () -> Unit) {
    ItemError(
        type = stringResource(R.string.player),
        item = stringResource(R.string.trophies),
        onRetry = onRefresh,
        throwable = throwable
    )
}

@Composable
fun TrophiesListScreen(
    trophies: Trophies,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
    ) {

        trophies.response?.filterNotNull()?.forEach { trophy ->
            item {
                F11Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    Column(Modifier
                        .fillMaxWidth()
                        .padding(10.dp)) {
                        Text(
                            text = "${trophy.league ?: ""} - ${trophy.season ?: ""}",
                            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        )
                        Space()
                        Text(
                            text = "Place: ${trophy.place ?: ""}",
                            style = TextStyle(fontSize = 14.sp)
                        )
                        Text(
                            text = "Country: ${trophy.country ?: ""}",
                            style = TextStyle(fontSize = 14.sp)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "PlayerTrophies Loading (Light)", showBackground = true)
@Preview(
    name = "PlayerTrophies Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun PlayerTrophiesLoadingPreview() {
    FootballTheme {
        Surface {
            designsystem.component.CommonPullToRefresh(isRefreshing = false, onRefresh = {}) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        }
    }
}

