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
            // Create the match_polls table (new in v8)
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `match_polls` (`fixtureId` INTEGER NOT NULL, `vote` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`fixtureId`))"
            )

            // Recreate ad_units so that:
            //  - adUnit gets DEFAULT '' (the entity now declares defaultValue="")
            //  - ad_type, refresh_rate, mediators are added as new columns
            //  - secondaryValue is preserved as-is (nullable, no default)
            // Simple ALTER TABLE cannot add DEFAULT to an existing column in SQLite.
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `ad_units_new` (
                    `key` TEXT NOT NULL,
                    `adUnit` TEXT NOT NULL DEFAULT '',
                    `ad_type` TEXT NOT NULL DEFAULT 'BANNER',
                    `refresh_rate` INTEGER NOT NULL DEFAULT 0,
                    `secondaryValue` TEXT,
                    `mediators` TEXT,
                    PRIMARY KEY(`key`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO `ad_units_new` (`key`, `adUnit`, `secondaryValue`)
                SELECT `key`, COALESCE(`adUnit`, ''), `secondaryValue` FROM `ad_units`
                """.trimIndent()
            )
            db.execSQL("DROP TABLE `ad_units`")
            db.execSQL("ALTER TABLE `ad_units_new` RENAME TO `ad_units`")
        }
    }

    val MIGRATION_8_9 = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Fixture/match listing cache (new in v9) — gives the app persisted, offline-capable
            // fixture data instead of only ever holding it in an in-memory map. See FixtureCache.
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `fixture_cache` (`cacheKey` TEXT NOT NULL, `json` TEXT NOT NULL, `cachedAt` INTEGER NOT NULL, PRIMARY KEY(`cacheKey`))"
            )
        }
    }

    val MIGRATION_9_10 = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Per-item match alert choices (new in v10). See AlertPreferenceEntity.
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `alert_preferences` (`entity` TEXT NOT NULL, `entity_id` TEXT NOT NULL, `kinds` TEXT NOT NULL, `expires_at` INTEGER, `updated_at` INTEGER NOT NULL, PRIMARY KEY(`entity`, `entity_id`))"
            )
        }
    }
}
