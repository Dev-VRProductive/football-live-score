package com.football.score.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.football.score.database.dao.LeagueDao
import com.football.score.database.dao.PlayerDao
import com.football.score.database.dao.TeamDao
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
    public abstract fun leagueDao(): LeagueDao
    public  abstract fun playerDao(): PlayerDao
   public abstract fun teamDao(): TeamDao
}
