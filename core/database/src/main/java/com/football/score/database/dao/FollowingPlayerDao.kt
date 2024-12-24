package com.football.score.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.football.score.database.model.Player
import kotlinx.coroutines.flow.Flow

@Dao
interface FollowingPlayerDao {
    @Query("SELECT * FROM following_players WHERE playerId = :id")
    fun getPlayerById(id: String): Flow<Player>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayer(player: Player)

    @Delete
    suspend fun deletePlayer(player: Player)

    @Query("SELECT * FROM following_players")
    fun getAllPlayers(): Flow<List<Player>>
}