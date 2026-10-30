package com.football.score.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.football.score.database.model.AlertPreferenceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertPreferenceDao {
    @Query("SELECT * FROM alert_preferences WHERE entity = :entity AND entity_id = :entityId")
    fun observe(entity: String, entityId: String): Flow<AlertPreferenceEntity?>

    @Query("SELECT * FROM alert_preferences")
    suspend fun getAll(): List<AlertPreferenceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(preference: AlertPreferenceEntity)

    @Query("DELETE FROM alert_preferences WHERE entity = :entity AND entity_id = :entityId")
    suspend fun delete(entity: String, entityId: String)
}
