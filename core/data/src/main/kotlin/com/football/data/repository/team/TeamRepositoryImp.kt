package com.football.data.repository.team

import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.TeamRepository
import com.football.model.AdUnit
import com.football.model.Fixtures
import com.football.model.SuggestedTeams
import com.football.network.demo.DemoNiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.score.database.FootKickDatabase
import com.football.score.database.model.AdUnit as DbAdUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TeamRepositoryImp @Inject constructor(
    private val demoApi: DemoNiaNetworkDataSource,
    private val api: RetrofitNiaNetwork,
    private val footKickDatabase: FootKickDatabase
) : TeamRepository {
    override suspend fun getTeams(query: com.football.model.TeamQuery) = api.getTeams(query)

    override suspend fun getMatches(query: com.football.model.FixtureQuery): Fixtures = api.getFixtures(query)

    override suspend fun getTeamStatistics(query: com.football.model.TeamQuery) = api.getTeamStatistics(query)

    override suspend fun getTeamCoachs(teamId: Int) = api.getCoachs(teamId)

    override suspend fun getTeamTransfers(query: com.football.model.TransferQuery) = api.getTransfers(query)

    override suspend fun getSquads(query: com.football.model.PlayerQuery) = api.getPlayerSquads(query)

    override suspend fun getTrophies(query: com.football.model.TrophyQuery) = api.getTrophies(query)

    override suspend fun getSuggestedTeams(): SuggestedTeams {
        return api.getSuggestedTeams()
    }

    override suspend fun getDetailAdUnit(): Flow<AdUnit?> {
        return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.TEAM_DETAIL_AD_UNIT)
            .map { it?.toDomain() }
    }
}

private fun DbAdUnit.toDomain() = AdUnit(
    adUnit = adUnit,
    key = key,
    secondaryValue = secondaryValue
)