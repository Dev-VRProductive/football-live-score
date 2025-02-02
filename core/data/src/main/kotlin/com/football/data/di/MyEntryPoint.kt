package com.football.data.di

import com.football.data.repository.datastore.DataStoreRepository
import com.football.data.repository.firestore.FireStoreRepository
import com.football.data.repository.following.FavoriteRepository
import com.football.data.repository.league.LeagueRepository
import com.football.score.database.FootKickDatabase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface MyEntryPoint {
    fun provideDataStore(): DataStoreRepository
    fun provideFireStore(): FireStoreRepository
    fun provideDataBase():FootKickDatabase
    fun provideLeagueRepository(): LeagueRepository
    fun favoriteRepository(): FavoriteRepository
}