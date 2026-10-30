package com.football.domain.domain

import com.football.common.extensions.execute
import com.football.common.result.Result
import com.football.domain.repository.NewsRepository
import com.football.model.AdUnit
import com.football.model.News
import com.football.model.NewsQuery
import com.football.model.NewsShortsItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class NewsUseCase @Inject constructor(private val newsRepository: NewsRepository) {

    fun getNewsAll(cursor: String? = null) = flow {
        emitNewsAll(cursor)
    }.execute()

    fun getNewsByArticleId(articleId: String) = flow {
        emit(Result.Loading())
        emit(newsRepository.getNewsByArticleId(articleId))
    }

    fun getNewsAdUnit(): Flow<AdUnit?> =
        newsRepository.getNewsAdUnit()

    fun interlaceNewsWithAds(news: List<News.Data>, adUnit: AdUnit?): List<NewsShortsItem> {
        val items = mutableListOf<NewsShortsItem>()
        news.forEachIndexed { index, article ->
            items.add(NewsShortsItem.Article(article))
            // Insert ad every 5th item
            if (adUnit != null && (index + 1) % 5 == 0 && index != news.lastIndex) {
                items.add(NewsShortsItem.Ad(adUnit, id = "news_ad_$index"))
            }
        }
        return items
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
