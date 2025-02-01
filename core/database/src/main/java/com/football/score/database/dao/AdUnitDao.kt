package com.football.score.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.football.score.database.model.AdUnit
import kotlinx.coroutines.flow.Flow

@Dao
interface AdUnitDao {
    @Query("SELECT * FROM ad_units WHERE `key` = :key")
    fun getAdUnitById(key: String): Flow<AdUnit?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdUnit(adUnit: AdUnit)

    @Delete
    suspend fun deleteAdUnit(adUnit: AdUnit)

    @Query("SELECT * FROM ad_units")
    fun getAllAdUnits(): Flow<List<AdUnit>>

}