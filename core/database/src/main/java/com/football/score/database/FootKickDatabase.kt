package com.football.score.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.football.score.database.dao.FollowingLeagueDao
import com.football.score.database.dao.FollowingPlayerDao
import com.football.score.database.dao.FollowingTeamDao
import com.football.score.database.model.League
import com.football.score.database.model.Player
import com.football.score.database.model.Team


@Database(
    entities = [Player::class, Team::class, League::class],
    version = 2,
    exportSchema = false,
)
abstract class FootKickDatabase : RoomDatabase() {
    abstract fun leagueDao(): FollowingLeagueDao
    abstract fun playerDao(): FollowingPlayerDao
    abstract fun teamDao(): FollowingTeamDao
}
