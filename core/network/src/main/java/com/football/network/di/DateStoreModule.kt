package com.football.network.di

import com.football.network.datastore.RemoteUrlRepository
import com.football.network.datastore.RemoteUrlRepositoryImp
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DateStoreModule {
    @Binds
    internal abstract fun bindDataStoreRepository(
        remoteUrlRepositoryImp: RemoteUrlRepositoryImp
    ): RemoteUrlRepository

}