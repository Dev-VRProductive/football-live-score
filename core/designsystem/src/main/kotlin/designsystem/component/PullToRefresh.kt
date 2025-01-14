package designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import designsystem.theme.FootballTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommonPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    content: @Composable () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val refreshAction: () -> Unit = {
        coroutineScope.launch { onRefresh() }
    }

    FootballTheme {
        Surface {
            PullToRefreshBox(
                modifier = Modifier.background(MaterialTheme.colorScheme.surface),
                state = rememberPullToRefreshState(),
                isRefreshing = isRefreshing,
                onRefresh = refreshAction,
            ) {
                Box(
                    Modifier
                        .fillMaxSize(), contentAlignment = Alignment.Center
                ) {
                    content()

                }
            }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaseLayout(

    content: @Composable () -> Unit
) {
    FootballTheme {
        Surface {

            Box(
                Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                content()

            }

        }
    }

}