package com.football.network.di

import com.football.network.demo.DemoNiaNetworkDataSource
import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface FlavoredNetworkModule {

    @Binds
    fun binds(impl: DemoNiaNetworkDataSource): NiaNetworkDataSource
}