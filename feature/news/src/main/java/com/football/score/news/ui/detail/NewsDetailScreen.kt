package com.football.score.news.ui.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.extensions.WebRoute
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.score.more.WebViewContent

@Composable
fun NewsDetailScreen(
    onBack: () -> Unit,
    viewModel: NewsDetailViewModel = hiltViewModel()
) {
    val articleResult by viewModel.articleDetail.collectAsStateWithLifecycle()

    when (val result = articleResult) {
        is Result.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is Result.Success -> {
            val data = result.data
            WebViewContent(
                webInfo = WebRoute(
                    url = data.url.toStringOrEmpty(),
                    title = "News", // Static title instead of article title
                    content = data.content,
                    imageUrl = data.image
                ),
                onBack = onBack
            )
        }
        is Result.Error -> {
            onBack()
        }
    }
}
