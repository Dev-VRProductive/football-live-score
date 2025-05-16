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
internal object DatabaseModule {
    @Provides
    @Singleton
    fun providesSplitHubDatabase(
        @ApplicationContext context: Context,
    ): FootKickDatabase = Room.databaseBuilder(
        context,
        FootKickDatabase::class.java,
        "football-score-database",
    ).fallbackToDestructiveMigration(false).build()

}