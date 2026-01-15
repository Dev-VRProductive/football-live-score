package com.football.domain.repository

import com.football.common.result.Result
import com.football.model.News

interface NewsRepository {
    suspend fun getNewsByTopics(query: com.football.model.NewsQuery): Result<News>
    suspend fun getNewsByArticleId(articleId: String): Result<News.Data>
}
