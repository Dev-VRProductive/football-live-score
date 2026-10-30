package com.football.score.news.ui.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.extensions.WebRoute
import com.football.common.result.Result
import com.football.model.News
import com.football.ui.WebViewContent
import designsystem.theme.FootballTheme

@Composable
fun NewsDetailScreen(
    onBack: () -> Unit,
    viewModel: NewsDetailViewModel = hiltViewModel()
) {
    val articleResult by viewModel.articleDetail.collectAsStateWithLifecycle()
    val startTime = androidx.compose.runtime.remember { System.currentTimeMillis() }

    androidx.compose.runtime.DisposableEffect(articleResult) {
        onDispose {
            val durationSeconds = ((System.currentTimeMillis() - startTime) / 1000).coerceAtLeast(1)
            val articleTitle = (articleResult as? Result.Success)?.data?.title ?: "News Article"
            viewModel.logNewsArticleRead(
                articleTitle = articleTitle,
                durationSeconds = durationSeconds,
                scrollDepth = 1.0f
            )
        }
    }

    NewsDetailScreenContent(
        articleResult = articleResult,
        onBack = onBack
    )
}

@Composable
fun NewsDetailScreenContent(
    articleResult: Result<News.Data>,
    onBack: () -> Unit,
) {
    when (articleResult) {
        is Result.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is Result.Success -> {
            val article = articleResult.data
            WebViewContent(
                webInfo = WebRoute(
                    url = article.url.orEmpty(),
                    title = "News",
                    content = article.content,
                    imageUrl = article.image
                ),
                onBack = onBack
            )
        }

        is Result.Error -> LaunchedEffect(Unit) { onBack() }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "NewsDetail Loading (Light)", showBackground = true)
@Preview(
    name = "NewsDetail Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun NewsDetailLoadingPreview() {
    FootballTheme {
        Surface {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}
