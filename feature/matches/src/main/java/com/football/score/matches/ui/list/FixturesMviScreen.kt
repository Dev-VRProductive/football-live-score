package com.football.score.matches.ui.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.football.model.Fixtures
import com.football.ui.MatchItem
import com.football.ui.stability.StableMatchUiModel
import com.football.ui.toUiModel
import designsystem.F11Card
import designsystem.component.CommonPullToRefresh

/**
 * Top-level Route composable for Fixtures MVI screen.
 *
 * Adheres to Google's Modern Android Development standards:
 * - Injects ViewModel ONLY at the top-level route
 * - Collects StateFlow safely via [collectAsStateWithLifecycle]
 * - Never passes ViewModel down into child composables
 */
@Composable
fun FixturesMviRoute(
    modifier: Modifier = Modifier,
    viewModel: FixturesMviViewModel = hiltViewModel(),
    onNavigateToDetails: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FixturesMviScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onFixtureClick = onNavigateToDetails,
        modifier = modifier
    )
}

/**
 * Pure, stateless screen composable.
 *
 * Adheres to:
 * - Purely driven by [FixturesUiState]
 * - Actions dispatched through [FixturesUiIntent]
 * - Fully previewable and testable in isolation
 */
@Composable
fun FixturesMviScreen(
    uiState: FixturesUiState,
    onIntent: (FixturesUiIntent) -> Unit,
    onFixtureClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            is FixturesUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            is FixturesUiState.Error -> {
                Text(
                    text = uiState.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                )
            }

            is FixturesUiState.Success -> {
                val lazyPagingItems = uiState.pagingData.collectAsLazyPagingItems()

                LaunchedEffect(uiState.userMessage) {
                    uiState.userMessage?.let { message ->
                        snackbarHostState.showSnackbar(message)
                        onIntent(FixturesUiIntent.MessageShown)
                    }
                }

                CommonPullToRefresh(
                    isRefreshing = false,
                    onRefresh = { onIntent(FixturesUiIntent.Refresh) }
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp)
                    ) {
                        items(
                            count = lazyPagingItems.itemCount,
                            key = { index ->
                                val item = lazyPagingItems[index]
                                (item as? Fixtures.Response)?.fixture?.id ?: index
                            },
                            contentType = { "fixture_card" }
                        ) { index ->
                            val item = lazyPagingItems[index]
                            if (item is Fixtures.Response) {
                                F11Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    MatchItem(
                                        fixtureItem = StableMatchUiModel(item.toUiModel()),
                                        onFixtureClick = { fixture ->
                                            fixture.fixture?.id?.let { id -> onFixtureClick(id.toString()) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
