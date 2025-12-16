package com.football.data.repository.news

import com.football.common.result.Result
import com.football.model.News
import com.football.model.NewsKeywords
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import javax.inject.Inject

class NewsRepositoryImp @Inject constructor(
    private val networkApi: RetrofitNiaNetwork,
) : NewsRepository {
    override suspend fun getNewsTrendingTopics(): Result<NewsKeywords> =
        networkApi.getTrendingNewsKeywords()

    override suspend fun getNewsByTopics(hashMap: HashMap<String, Any>): Result<News> =
        networkApi.getNewsByTopic(hashMap)
}