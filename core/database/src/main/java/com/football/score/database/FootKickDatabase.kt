package com.football.score.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.football.score.database.dao.AdUnitDao
import com.football.score.database.dao.AlertPreferenceDao
import com.football.score.database.dao.FavoriteLeagueDao
import com.football.score.database.dao.FixtureCacheDao
import com.football.score.database.dao.FollowingPlayerDao
import com.football.score.database.dao.FollowingTeamDao
import com.football.score.database.dao.MatchPollDao
import com.football.score.database.model.AdUnit
import com.football.score.database.model.AlertPreferenceEntity
import com.football.score.database.model.FixtureCache
import com.football.score.database.model.League
import com.football.score.database.model.MatchPoll
import com.football.score.database.model.Player
import com.football.score.database.model.Team


@Database(
    entities = [Player::class, Team::class, League::class, AdUnit::class, MatchPoll::class, FixtureCache::class, AlertPreferenceEntity::class],
    version = 10,
    exportSchema = false,
)
@androidx.room.TypeConverters(com.football.score.database.util.MediatorsConverter::class)
abstract class FootKickDatabase : RoomDatabase() {
    abstract fun leagueDao(): FavoriteLeagueDao
    abstract fun playerDao(): FollowingPlayerDao
    abstract fun teamDao(): FollowingTeamDao
    abstract fun adUnitDao(): AdUnitDao
    abstract fun matchPollDao(): MatchPollDao
    abstract fun alertPreferenceDao(): AlertPreferenceDao
    // Room DB code for fixtures commented out:
    // abstract fun fixtureCacheDao(): FixtureCacheDao
}