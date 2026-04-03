package com.football.data.di

import com.football.domain.repository.DataStoreRepository
import com.football.domain.repository.FavoriteRepository
import com.football.domain.repository.FireStoreRepository
import com.football.score.database.FootKickDatabase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json

@EntryPoint
@InstallIn(SingletonComponent::class)
interface MyEntryPoint {
    fun provideDataStore(): DataStoreRepository
    fun provideFireStore(): FireStoreRepository
    fun provideDataBase(): FootKickDatabase
    fun provideNiaNetworkDataSource(): com.football.network.retrofit.endpoint.NiaNetworkDataSource
    fun provideMatchRepository(): com.football.domain.repository.MatchRepository
    fun provideMatchUseCase(): com.football.domain.domain.MatchUseCase
    fun favoriteRepository(): FavoriteRepository
    fun provideJson(): Json
}