package com.football.data.repository.datastore

import kotlinx.coroutines.flow.Flow

interface DataStoreRepository {
    suspend fun getString(key:String):Flow<String>
    suspend fun setValue(key:String, value:Any)
    suspend fun onBoardingCompleted()
    fun isBoardingCompleted(): Flow<Boolean>
    suspend fun saveLanguage(ln: String)
    suspend fun getAppLanguage(): Flow<String>
}