package com.football.score.news.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.result.Result
import com.football.domain.domain.NewsUseCase
import com.football.model.News
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface NewsDetailUiIntent {
    data object Refresh : NewsDetailUiIntent
}

@HiltViewModel
class NewsDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val newsUseCase: NewsUseCase,
    private val analyticsHelper: AnalyticsHelper,
    private val analyticsManager: com.football.analytics.AnalyticsManager = com.football.analytics.AnalyticsManager(analyticsHelper),
) : ViewModel() {

    val articleId: String = checkNotNull(savedStateHandle["articleId"])

    init {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_VIEW,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "news|$articleId"))
            )
        )
    }

    val articleDetail: StateFlow<Result<News.Data>> = newsUseCase.getNewsByArticleId(articleId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = Result.Loading()
        )

    fun logNewsArticleRead(articleTitle: String, durationSeconds: Long, scrollDepth: Float) {
        analyticsManager.trackNewsArticleRead(
            articleId = articleId,
            articleTitle = articleTitle,
            readDurationSeconds = durationSeconds,
            scrollDepth = scrollDepth
        )
    }
}
