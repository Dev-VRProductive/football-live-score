package com.football.data.repository.news

import com.football.common.result.Result
import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.NewsRepository
import com.football.model.AdMediator
import com.football.model.AdUnit
import com.football.model.News
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.score.database.FootKickDatabase
import com.football.score.database.model.AdUnit as DbAdUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NewsRepositoryImp @Inject constructor(
    private val networkApi: RetrofitNiaNetwork,
    private val footKickDatabase: FootKickDatabase,
) : NewsRepository {

    override suspend fun getNewsByTopics(query: com.football.model.NewsQuery): Result<News> =
        networkApi.getNewsByTopic(query)

    override suspend fun getNewsByArticleId(articleId: String): Result<News.Data> =
        networkApi.getNewsByArticleId(articleId)

    override fun getNewsAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.NEWS_LISTING_AD_UNIT)
            .map { it?.toDomain() ?: DEFAULT_NEWS_AD_UNIT }
            .flowOn(Dispatchers.IO)
    }

    companion object {
        val DEFAULT_NEWS_AD_UNIT = AdUnit(
            adUnit = "ca-app-pub-1480118359142929/7931865799",
            key = PreferencesKeys.NEWS_LISTING_AD_UNIT,
            adType = "NATIVE",
            mediators = listOf(
                AdMediator(
                    id = "admob",
                    unitId = "ca-app-pub-1480118359142929/7931865799",
                    role = "PRIMARY",
                    priority = 1,
                    isBidding = false
                )
            )
        )
    }
}

private fun DbAdUnit.toDomain() = AdUnit(
    adUnit = adUnit,
    key = key,
    adType = adType,
    refreshRate = refreshRate,
    secondaryValue = secondaryValue,
    mediators = mediators?.map { m ->
        AdMediator(
            id = m.id ?: "",
            unitId = m.unit_id,
            role = m.role,
            priority = m.priority,
            isBidding = m.is_bidding
        )
    } ?: emptyList()
)