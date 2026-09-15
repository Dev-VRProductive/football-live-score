package com.football.domain.repository

import com.football.model.PollStats
import kotlinx.coroutines.flow.Flow

interface PollRepository {
    suspend fun saveVote(fixtureId: Int, vote: String)

    /** The caller's own saved vote choice ("HOME"/"DRAW"/"AWAY"/"SKIP"), or null if none yet. */
    fun getVote(fixtureId: Int): Flow<String?>
    suspend fun getGlobalStats(fixtureId: Int): PollStats
}
