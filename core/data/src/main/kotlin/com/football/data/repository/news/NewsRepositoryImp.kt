package com.football.data.repository.news

import com.football.common.result.Result
import com.football.model.News
import com.football.domain.repository.NewsRepository
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import javax.inject.Inject

class NewsRepositoryImp @Inject constructor(
    private val networkApi: RetrofitNiaNetwork,
) : NewsRepository {


    override suspend fun getNewsByTopics(query: com.football.model.NewsQuery): Result<News> =
        networkApi.getNewsByTopic(query)

    override suspend fun getNewsByArticleId(articleId: String): Result<News.Data> =
        networkApi.getNewsByArticleId(articleId)
}