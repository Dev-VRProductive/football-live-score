package com.football.data.repository.news

import com.football.common.result.Result
import com.football.model.News
import com.football.model.NewsKeywords

interface NewsRepository {
    suspend fun getNewsTrendingTopics(): Result<NewsKeywords>
    suspend fun getNewsByTopics(hashMap: HashMap<String, Any>): Result<News>
}