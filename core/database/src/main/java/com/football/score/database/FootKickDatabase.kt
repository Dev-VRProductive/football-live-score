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
    entities = [
        Player::class,
        Team::class,
        League::class,

    ],
    version = 1,
    exportSchema = false,
)
public abstract class FootKickDatabase : RoomDatabase() {
    public abstract fun leagueDao(): FollowingLeagueDao
    public  abstract fun playerDao(): FollowingPlayerDao
   public abstract fun teamDao(): FollowingTeamDao
}
