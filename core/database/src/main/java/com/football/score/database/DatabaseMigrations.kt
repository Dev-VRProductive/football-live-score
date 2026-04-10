package com.football.score.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {
    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // League table changes: fields became non-null
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `following_leagues_new` (
                    `id` INTEGER NOT NULL,
                    `logo` TEXT NOT NULL DEFAULT '',
                    `name` TEXT NOT NULL DEFAULT '',
                    `type` TEXT NOT NULL DEFAULT '',
                    `synced` INTEGER NOT NULL DEFAULT 0,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )

            // Copy data, handling potential NULLs by coalescing to default empty strings/0
            db.execSQL(
                """
                INSERT INTO `following_leagues_new` (`id`, `logo`, `name`, `type`, `synced`)
                SELECT 
                    `id`, 
                    COALESCE(`logo`, ''), 
                    COALESCE(`name`, ''), 
                    COALESCE(`type`, ''), 
                    `synced` 
                FROM `following_leagues`
                """.trimIndent()
            )

            db.execSQL("DROP TABLE `following_leagues`")
            db.execSQL("ALTER TABLE `following_leagues_new` RENAME TO `following_leagues`")
        }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Team table changes: founded, logo, national became nullable
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `following_teams_new` (
                    `id` INTEGER NOT NULL,
                    `code` TEXT NOT NULL,
                    `country` TEXT NOT NULL,
                    `founded` INTEGER,
                    `logo` TEXT,
                    `name` TEXT NOT NULL,
                    `national` INTEGER,
                    `synced` INTEGER NOT NULL DEFAULT 0,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                INSERT INTO `following_teams_new` (`id`, `code`, `country`, `founded`, `logo`, `name`, `national`, `synced`)
                SELECT `id`, `code`, `country`, `founded`, `logo`, `name`, `national`, `synced` FROM `following_teams`
                """.trimIndent()
            )

            db.execSQL("DROP TABLE `following_teams`")
            db.execSQL("ALTER TABLE `following_teams_new` RENAME TO `following_teams`")
        }
    }

    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Team table changes: code, country, name become nullable
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `following_teams_new` (
                    `id` INTEGER NOT NULL,
                    `code` TEXT,
                    `country` TEXT,
                    `founded` INTEGER,
                    `logo` TEXT,
                    `name` TEXT,
                    `national` INTEGER,
                    `synced` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )

            // Copy data from the old table
            db.execSQL(
                """
                INSERT INTO `following_teams_new` (`id`, `code`, `country`, `founded`, `logo`, `name`, `national`, `synced`)
                SELECT `id`, `code`, `country`, `founded`, `logo`, `name`, `national`, `synced` FROM `following_teams`
                """.trimIndent()
            )

            // Drop the old table
            db.execSQL("DROP TABLE `following_teams`")

            // Rename the new table to the old table name
            db.execSQL("ALTER TABLE `following_teams_new` RENAME TO `following_teams`")
        }
    }
    val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `match_polls` (`fixtureId` INTEGER NOT NULL, `vote` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`fixtureId`))"
            )
            // ad_type, refresh_rate, mediators are genuinely new in v8.
            // secondaryValue already existed in the v7 schema — do NOT add it again.
            db.execSQL("ALTER TABLE ad_units ADD COLUMN ad_type TEXT NOT NULL DEFAULT 'BANNER'")
            db.execSQL("ALTER TABLE ad_units ADD COLUMN refresh_rate INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE ad_units ADD COLUMN mediators TEXT")
        }
    }
}


