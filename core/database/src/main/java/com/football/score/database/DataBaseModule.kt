package com.football.score.database

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun providesFootKickDatabase(
        @ApplicationContext context: Context,
    ): FootKickDatabase = Room.databaseBuilder(
        context,
        FootKickDatabase::class.java,
        "football-score-database",
    ).addMigrations(
        DatabaseMigrations.MIGRATION_4_5,
        DatabaseMigrations.MIGRATION_5_6,
        DatabaseMigrations.MIGRATION_6_7,
        DatabaseMigrations.MIGRATION_7_8,
        DatabaseMigrations.MIGRATION_8_9,
        DatabaseMigrations.MIGRATION_9_10
    )
        .fallbackToDestructiveMigration(false).build()

    @Provides
    fun providesAlertPreferenceDao(
        database: FootKickDatabase,
    ) = database.alertPreferenceDao()

    @Provides
    fun providesFollowingPlayerDao(
        database: FootKickDatabase,
    ) = database.playerDao()

    @Provides
    fun providesFollowingTeamDao(
        database: FootKickDatabase,
    ) = database.teamDao()

    @Provides
    fun providesAdUnitDao(
        database: FootKickDatabase,
    ) = database.adUnitDao()

    @Provides
    fun providesMatchPollDao(
        database: FootKickDatabase,
    ) = database.matchPollDao()
}
