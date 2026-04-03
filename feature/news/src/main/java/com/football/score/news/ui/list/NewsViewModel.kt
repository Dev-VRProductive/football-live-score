package com.football.score.news.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.common.result.Result
import com.football.domain.domain.NewsUseCase
import com.football.model.News
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsViewModel @Inject constructor(
    private val newsUseCase: NewsUseCase,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {

    private val _newsItems = MutableStateFlow<List<News.Data>>(emptyList())
    val newsItems = _newsItems.asStateFlow()

    private val _viewState = MutableStateFlow<Result<Unit>>(Result.Loading()) // Use Unit for general state
    val viewState = _viewState.asStateFlow()
    
    // Store cursor to pagination
    private var lastCursor: String? = null
    private var isLastPage: Boolean = false
    private var isLoading: Boolean = false

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    init {
        loadNews()
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_TAB,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "news"))
            )
        )
    }
    
    fun refreshNews() {
        if (isLoading) return
        viewModelScope.launch {
            _isRefreshing.value = true
            lastCursor = null
            isLastPage = false
            isLoading = false // Reset loading state just in case
            loadNews(isRefresh = true)
        }
    }
    
    fun loadNews(isRefresh: Boolean = false) {
        if (isLoading || (isLastPage && !isRefresh)) return
        
        isLoading = true
        // If it's the first page (cursor null) and NOT a refresh (initial load), set loading state
        if (lastCursor == null && !isRefresh) {
            _viewState.value = Result.Loading()
        }

        viewModelScope.launch {
            newsUseCase.getNewsAll(cursor = lastCursor).collectLatest { result ->
                when (result) {
                    is Result.Success -> {
                        val newItems = result.data.data.filterNotNull()
                        if (lastCursor == null) {
                             // Initial load or Refresh: Replace list
                             _newsItems.value = newItems
                        } else {
                             // Pagination: Append
                             _newsItems.value += newItems
                        }
                        
                        if (newItems.isNotEmpty()) {
                            lastCursor = newItems.lastOrNull()?.publishedAt
                        } else {
                            isLastPage = true
                        }
                        _viewState.value = Result.Success(Unit)
                    }
                    is Result.Error -> {
                         // Only show error if we have no items at all
                        if (_newsItems.value.isEmpty()) {
                            _viewState.value = Result.Error(result.exception)
                        } else {
                            // Optionally handle pagination error (e.g. snackbar)
                             _viewState.value = Result.Success(Unit) // Reset to success to hide general error
                        }
                    }
                    is Result.Loading -> {
                        // Handled by local isLoading flag for pagination
                    }
                }
                isLoading = false
                _isRefreshing.value = false
            }
        }
    }
}