package com.football.data.repository.poll

import android.content.Context
import android.os.Build
import com.football.common.extensions.getAndroidId
import com.football.domain.repository.PollRepository
import com.football.model.PollStats
import com.football.model.PollVoteRequest
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.score.database.FootKickDatabase
import com.football.score.database.model.MatchPoll
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.util.Locale
import javax.inject.Inject

class PollRepositoryImp @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: FootKickDatabase,
    private val networkDataSource: NiaNetworkDataSource
) : PollRepository {

    override suspend fun saveVote(fixtureId: Int, vote: String) {
        val existing = database.matchPollDao().getPoll(fixtureId).firstOrNull()
        if (existing != null) return

        // Save locally first
        database.matchPollDao().insertPoll(
            MatchPoll(fixtureId = fixtureId, vote = vote)
        )
        // Send to Worker API
        try {
            val deviceId = getAndroidId(context) ?: "unknown_device"
            val deviceModel = Build.MODEL
            val deviceBrand = Build.BRAND
            val location = Locale.getDefault().country
            
            networkDataSource.submitVote(
                PollVoteRequest(
                    fixtureId = fixtureId,
                    vote = vote,
                    deviceId = deviceId,
                    deviceModel = deviceModel,
                    deviceBrand = deviceBrand,
                    location = location
                )
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun getVote(fixtureId: Int): Flow<String?> {
        return database.matchPollDao().getPoll(fixtureId).map { it?.vote }
    }

    override suspend fun getGlobalStats(fixtureId: Int): PollStats {
        return try {
            networkDataSource.getPollStats(fixtureId)
        } catch (e: Exception) {
            e.printStackTrace()
            PollStats()
        }
    }
}
