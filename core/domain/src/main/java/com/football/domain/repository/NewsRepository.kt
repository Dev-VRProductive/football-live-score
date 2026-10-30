package com.football.domain.repository

import com.football.common.result.Result
import com.football.model.News

import com.football.model.AdUnit
import kotlinx.coroutines.flow.Flow

interface NewsRepository {
    suspend fun getNewsByTopics(query: com.football.model.NewsQuery): Result<News>
    suspend fun getNewsByArticleId(articleId: String): Result<News.Data>
    fun getNewsAdUnit(): Flow<AdUnit?>
}
