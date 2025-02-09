package com.football.data.repository.datastore

import com.football.data.util.AppConfiguration
import com.football.data.util.InAppUpdateConfig
import kotlinx.coroutines.flow.Flow

interface DataStoreRepository {
    suspend fun getString(key:String):Flow<String>
    suspend fun setValue(key:String, value:Any)
    suspend fun onBoardingCompleted()
    fun isBoardingCompleted(): Flow<Boolean>
    fun isDataSync(): Flow<Boolean>
    suspend fun onSyncCompleted()
    suspend fun saveLanguage(ln: String)
    fun getAppLanguage(): Flow<String>
    fun getTheme(): Flow<String>
    fun getAppConfiguration(): Flow<AppConfiguration>
    fun getInAppUpdateConfiguration(): Flow<InAppUpdateConfig>
    suspend fun saveTheme(ln: String)
    suspend fun getH2HAdUnit(): Flow<String>
    suspend fun getLeaguesListingAdUnit(): Flow<String>
    suspend fun getMatchesListingAdUnit(): Flow<String>
    suspend fun isDataSyncWithFireStore(): Flow<Boolean>
}