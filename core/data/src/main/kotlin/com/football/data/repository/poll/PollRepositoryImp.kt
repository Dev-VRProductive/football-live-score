package com.football.data.repository.poll

import com.football.domain.repository.PollRepository
import com.football.model.PollStats
import com.football.model.PollVoteRequest
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.score.database.FootKickDatabase
import com.football.score.database.model.MatchPoll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class PollRepositoryImp @Inject constructor(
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
            networkDataSource.submitVote(PollVoteRequest(fixtureId, vote))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun getVote(fixtureId: Int): Flow<MatchPoll?> {
        return database.matchPollDao().getPoll(fixtureId)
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
