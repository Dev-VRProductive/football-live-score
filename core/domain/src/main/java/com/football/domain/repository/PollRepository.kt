package com.football.domain.repository

import com.football.model.PollStats
import com.football.score.database.model.MatchPoll
import kotlinx.coroutines.flow.Flow

interface PollRepository {
    suspend fun saveVote(fixtureId: Int, vote: String)
    fun getVote(fixtureId: Int): Flow<MatchPoll?>
    suspend fun getGlobalStats(fixtureId: Int): PollStats
}
