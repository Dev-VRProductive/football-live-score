package com.football.domain.domain

import com.football.common.extensions.execute
import com.football.common.result.Result
import com.football.data.repository.news.NewsRepository
import com.football.model.News
import com.football.model.NewsKeywords
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow

import javax.inject.Inject

class NewsUseCase @Inject constructor(private val newsRepository: NewsRepository) {

    fun getNewsTrendingTopics() = flow {
        emitTrendingTopics()
    }.execute()

    private suspend fun FlowCollector<Result<NewsKeywords>>.emitTrendingTopics() {

        try {
            val response = newsRepository.getNewsTrendingTopics()
            emit(response)
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    fun getNewsByTopics(topic: String) = flow {
        emitNewsByTopic(topic)
    }.execute()

    private suspend fun FlowCollector<Result<News>>.emitNewsByTopic(topic: String) {

        try {
            val response = newsRepository.getNewsByTopics(hashMap = hashMapOf("keywords" to topic))
            emit(response)
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }
}

