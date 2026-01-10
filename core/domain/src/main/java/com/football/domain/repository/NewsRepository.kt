package com.football.domain.repository

import com.football.common.result.Result
import com.football.model.News
import com.football.model.NewsKeywords

interface NewsRepository {
    suspend fun getNewsTrendingTopics(): Result<NewsKeywords>
    suspend fun getNewsByTopics(query: com.football.model.NewsQuery): Result<News>
}
