package com.football.network.datastore

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.football.network.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RemoteUrlRepositoryImp @Inject constructor(private val context: androidx.datastore.core.DataStore<Preferences>) :
    RemoteUrlRepository {


    override suspend fun getString(key: String): Flow<String> {
        return context.data.map {
            it[stringPreferencesKey(key)] ?: BuildConfig.BACKEND_URL
        }
    }

    override suspend fun setValue(key: String, value: Any) {
        context.edit {
            it[stringPreferencesKey(key)] = value.toString()
        }

    }


}