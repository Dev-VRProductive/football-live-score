package com.football.data.repository.league

import com.football.datastore.keys.PreferencesKeys
import com.football.model.Injuries
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.score.database.FootKickDatabase
import com.football.score.database.model.AdUnit
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LeagueRepositoryImp @Inject constructor(
    private val retrofitNiaNetworkApi: NiaNetworkDataSource,
    private val api: RetrofitNiaNetwork,
    private val footKickDatabase: FootKickDatabase
) : LeagueRepository {
    override suspend fun getLeagues(hashMap: HashMap<String, Any>) =
        api.getLeagues(
            hashMap
        )

    override suspend fun getLeagueById(hashMap: HashMap<String, Any>) =
        api.getLeagues(
            hashMap
        )


    override suspend fun getInjuries(hashMap: HashMap<String, Any>): Injuries =
        api.getInjuries(
            hashMap
        )

    override suspend fun getListingUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.LEAGUES_LISTING_AD_UNIT)
    }

    override suspend fun getDetailAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.LEAGUE_DETAIL_AD_UNIT)
    }


}