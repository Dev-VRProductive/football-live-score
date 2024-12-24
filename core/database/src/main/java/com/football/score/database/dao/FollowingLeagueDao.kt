package com.football.score.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.football.score.database.model.League
import kotlinx.coroutines.flow.Flow

@Dao
interface FollowingLeagueDao {
    @Query("SELECT * FROM following_leagues WHERE leagueId = :leagueId")
    fun getLeagueById(leagueId: String): Flow<League>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeague(expense: League)

    @Delete
    suspend fun deleteLeague(expense: League)

    @Query("SELECT * FROM following_leagues")
    fun getAllLeagues(): Flow<List<League>>

}