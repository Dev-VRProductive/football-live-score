package com.football.data.repository.news

import com.football.common.result.Result
import com.football.model.News
import com.football.domain.repository.NewsRepository
import com.football.model.NewsKeywords
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import javax.inject.Inject

class NewsRepositoryImp @Inject constructor(
    private val networkApi: RetrofitNiaNetwork,
) : NewsRepository {
    override suspend fun getNewsTrendingTopics(): Result<NewsKeywords> =
        networkApi.getTrendingNewsKeywords()

    override suspend fun getNewsByTopics(query: com.football.model.NewsQuery): Result<News> =
        networkApi.getNewsByTopic(query)
}