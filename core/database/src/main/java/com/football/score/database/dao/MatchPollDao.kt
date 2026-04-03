package com.football.score.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.football.score.database.model.MatchPoll
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchPollDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoll(poll: MatchPoll)

    @Query("SELECT * FROM match_polls WHERE fixtureId = :fixtureId")
    fun getPoll(fixtureId: Int): Flow<MatchPoll?>

    @Query("SELECT * FROM match_polls")
    fun getAllPolls(): Flow<List<MatchPoll>>
}
