package com.football.network.di

import com.football.network.retrofit.endpoint.NiaNetworkDataSource
import com.football.network.retrofit.endpoint.RetrofitNiaNetwork
import com.football.network.websocket.LiveMatchWebSocketDataSource
import com.football.network.websocket.OkHttpLiveMatchWebSocketDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface FlavoredNetworkModule {

    @Binds
    fun binds(impl: RetrofitNiaNetwork): NiaNetworkDataSource

    @Binds
    fun bindLiveMatchWebSocketDataSource(impl: OkHttpLiveMatchWebSocketDataSource): LiveMatchWebSocketDataSource
}