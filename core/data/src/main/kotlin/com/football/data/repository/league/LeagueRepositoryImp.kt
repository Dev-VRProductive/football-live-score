package com.football.data.repository.league
import com.football.datastore.keys.PreferencesKeys
import com.football.model.Injuries
import com.football.network.BuildConfig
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
        if (BuildConfig.FLAVOR == "demo") retrofitNiaNetworkApi.getLeagues(hashMap) else api.getLeagues(
            hashMap
        )

    override suspend fun getLeagueById(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") retrofitNiaNetworkApi.getLeagueById(hashMap) else api.getLeagues(
            hashMap
        )


    override suspend fun getLeagueSeasons(hashMap: HashMap<String, Any>) =
        if (BuildConfig.FLAVOR == "demo") retrofitNiaNetworkApi.getLeagueSeasons(hashMap) else api.getLeagueSeasons(
            hashMap
        )


    override suspend fun getInjuries(hashMap: HashMap<String, Any>): Injuries =
        if (BuildConfig.FLAVOR == "demo") retrofitNiaNetworkApi.getInjuries(hashMap) else api.getInjuries(
            hashMap
        )

    override suspend fun getListingUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.LEAGUES_LISTING_AD_UNIT)
    }


}