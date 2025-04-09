package com.football.network.datastore

import kotlinx.coroutines.flow.Flow

interface RemoteUrlRepository {
    suspend fun getString(key: String): Flow<String>
    suspend fun setValue(key: String, value: Any)
}