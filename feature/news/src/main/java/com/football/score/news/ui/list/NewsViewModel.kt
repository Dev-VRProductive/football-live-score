package com.football.score.news.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.common.result.Result
import com.football.domain.domain.NewsUseCase
import com.football.model.News
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsViewModel @Inject constructor(private val newsUseCase: NewsUseCase) : ViewModel() {

    private var _emitter: MutableStateFlow<Result<News>> =
        MutableStateFlow(Result.Loading<News>())
    val emitter = _emitter.asStateFlow()
    fun trendingNews() = newsUseCase.getNewsTrendingTopics()
    private fun getNewaByTopic(topic: String) = newsUseCase.getNewsByTopics(topic)
    fun onKeywordSelected(i: String?) {
        i?.let {
            viewModelScope.launch {
                _emitter.emit(Result.Loading())
                getNewaByTopic(i).collectLatest {
                    _emitter.emit(it)
                }
            }
        }
    }
}