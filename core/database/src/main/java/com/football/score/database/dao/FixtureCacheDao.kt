package com.football.score.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.football.score.database.model.FixtureCache

@Dao
interface FixtureCacheDao {
    @Query("SELECT * FROM fixture_cache WHERE cacheKey = :cacheKey")
    suspend fun get(cacheKey: String): FixtureCache?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: FixtureCache)

    @Query("DELETE FROM fixture_cache WHERE cachedAt < :olderThan")
    suspend fun evictOlderThan(olderThan: Long)
}
