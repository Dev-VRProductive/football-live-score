package com.football.data.repository.league

import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.LeagueRepository
import com.football.model.AdUnit
import com.football.model.Injuries
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.score.database.FootKickDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import com.football.score.database.model.AdUnit as DbAdUnit

class LeagueRepositoryImp @Inject constructor(
    private val retrofitNiaNetworkApi: NiaNetworkDataSource,
    private val api: RetrofitNiaNetwork,
    private val footKickDatabase: FootKickDatabase
) : LeagueRepository {
    override suspend fun getLeagues(query: com.football.model.LeagueQuery) = api.getLeagues(query)
    override suspend fun getLeagueById(query: com.football.model.LeagueQuery) =
        api.getLeagues(query)

    override suspend fun getInjuries(query: com.football.model.FixtureQuery): Injuries =
        api.getInjuries(query)

    override suspend fun getListingUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.LEAGUES_LISTING_AD_UNIT)
            .map { it?.toDomain() }
    }

    override suspend fun getDetailAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.LEAGUE_DETAIL_AD_UNIT)
            .map { it?.toDomain() }
    }
}

private fun DbAdUnit.toDomain() = AdUnit(
    adUnit = adUnit,
    key = key,
    secondaryValue = secondaryValue
)