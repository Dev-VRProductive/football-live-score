package com.football.domain.domain

import com.football.common.extensions.execute
import com.football.common.result.Result
import com.football.domain.repository.NewsRepository
import com.football.model.News
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow

import javax.inject.Inject

import com.football.model.NewsQuery

class NewsUseCase @Inject constructor(private val newsRepository: NewsRepository) {


    fun getNewsAll(cursor: String? = null) = flow {
        emitNewsAll(cursor)
    }.execute()


    fun getNewsByArticleId(articleId: String) = flow {
        emit(Result.Loading())
        emit(newsRepository.getNewsByArticleId(articleId))
    }

    private suspend fun FlowCollector<Result<News>>.emitNewsAll(cursor: String?) {
        try {
            val response = newsRepository.getNewsByTopics(query = NewsQuery(cursor = cursor))
            emit(response)
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }
}

