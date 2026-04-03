package com.football.score.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `match_polls` (`fixtureId` INTEGER NOT NULL, `vote` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`fixtureId`))"
        )
    }
}

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE ad_units ADD COLUMN ad_unit TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE ad_units ADD COLUMN ad_type TEXT NOT NULL DEFAULT 'BANNER'")
        db.execSQL("ALTER TABLE ad_units ADD COLUMN refresh_rate INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE ad_units ADD COLUMN mediators TEXT")
    }
    val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `match_polls` (`fixtureId` INTEGER NOT NULL, `vote` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`fixtureId`))"
            )
            db.execSQL("ALTER TABLE ad_units ADD COLUMN ad_type TEXT NOT NULL DEFAULT 'BANNER'")
            db.execSQL("ALTER TABLE ad_units ADD COLUMN refresh_rate INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE ad_units ADD COLUMN mediators TEXT")
            db.execSQL("ALTER TABLE ad_units ADD COLUMN secondaryValue TEXT")
        }
    }

}
