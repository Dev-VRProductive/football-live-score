package com.football.score.news.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.common.result.Result
import com.football.datastore.keys.PreferencesKeys
import com.football.domain.domain.NewsUseCase
import com.football.model.AdMediator
import com.football.model.AdUnit
import com.football.model.News
import com.football.model.NewsShortsItem
import com.football.model.NewsViewMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface NewsUiIntent {
    data class SetViewMode(val mode: NewsViewMode) : NewsUiIntent
    data object ToggleViewMode : NewsUiIntent
    data object RefreshNews : NewsUiIntent
    data object LoadNextPage : NewsUiIntent
}

@HiltViewModel
class NewsViewModel @Inject constructor(
    private val newsUseCase: NewsUseCase,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "NewsViewModel unhandled coroutine exception")
        _viewState.value = Result.Error(throwable)
        _isRefreshing.value = false
        isLoading = false
    }

    private val _viewMode = MutableStateFlow(NewsViewMode.SHORTS)
    val viewMode: StateFlow<NewsViewMode> = _viewMode.asStateFlow()

    private val _adUnit = MutableStateFlow<AdUnit?>(DEFAULT_NEWS_AD_UNIT)

    private val _newsItems = MutableStateFlow<List<News.Data>>(emptyList())
    val newsItems: StateFlow<List<News.Data>> = _newsItems.asStateFlow()

    val shortsItems: StateFlow<List<NewsShortsItem>> = combine(_newsItems, _adUnit) { news, adUnit ->
        newsUseCase.interlaceNewsWithAds(news, adUnit)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _viewState = MutableStateFlow<Result<Unit>>(Result.Loading())
    val viewState: StateFlow<Result<Unit>> = _viewState.asStateFlow()

    private var lastCursor: String? = null
    private var isLastPage: Boolean = false
    private var isLoading: Boolean = false

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadNews()
        fetchAdUnit()
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.SCREEN_TAB,
                listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "news"))
            )
        )
    }

    fun dispatch(intent: NewsUiIntent) {
        when (intent) {
            is NewsUiIntent.SetViewMode -> setViewMode(intent.mode)
            is NewsUiIntent.ToggleViewMode -> toggleViewMode()
            is NewsUiIntent.RefreshNews -> refreshNews()
            is NewsUiIntent.LoadNextPage -> loadNews(isRefresh = false)
        }
    }

    private fun fetchAdUnit() {
        viewModelScope.launch(exceptionHandler) {
            try {
                newsUseCase.getNewsAdUnit().collect { adUnit ->
                    _adUnit.value = adUnit ?: DEFAULT_NEWS_AD_UNIT
                }
            } catch (_: Exception) {
                _adUnit.value = DEFAULT_NEWS_AD_UNIT
            }
        }
    }

    fun setViewMode(mode: NewsViewMode) {
        _viewMode.value = mode
    }

    fun toggleViewMode() {
        setViewMode(if (_viewMode.value == NewsViewMode.FEED) NewsViewMode.SHORTS else NewsViewMode.FEED)
    }

    fun refreshNews() {
        if (isLoading) return
        viewModelScope.launch(exceptionHandler) {
            _isRefreshing.value = true
            lastCursor = null
            isLastPage = false
            isLoading = false
            loadNews(isRefresh = true)
        }
    }

    fun loadNews(isRefresh: Boolean = false) {
        if (isLoading || (isLastPage && !isRefresh)) return

        isLoading = true
        if (lastCursor == null && !isRefresh) {
            _viewState.value = Result.Loading()
        }

        viewModelScope.launch(exceptionHandler) {
            newsUseCase.getNewsAll(cursor = lastCursor).collectLatest { result ->
                when (result) {
                    is Result.Success -> {
                        val newItems = result.data.data.filterNotNull()
                        if (lastCursor == null) {
                            _newsItems.value = newItems
                        } else {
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
                        if (_newsItems.value.isEmpty()) {
                            _viewState.value = Result.Error(result.exception)
                        } else {
                            _viewState.value = Result.Success(Unit)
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

    companion object {
        val DEFAULT_NEWS_AD_UNIT = AdUnit(
            adUnit = "ca-app-pub-1480118359142929/7931865799",
            key = PreferencesKeys.NEWS_LISTING_AD_UNIT,
            adType = "NATIVE",
            mediators = listOf(
                AdMediator(
                    id = "admob",
                    unitId = "ca-app-pub-1480118359142929/7931865799",
                    role = "PRIMARY",
                    priority = 1,
                    isBidding = false
                )
            )
        )
    }
}