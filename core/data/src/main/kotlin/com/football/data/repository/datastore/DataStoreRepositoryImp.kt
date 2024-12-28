package com.football.data.repository.datastore

import androidx.core.app.PendingIntentCompat.send
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.football.common.extensions.stringToLongSafely
import com.football.datastore.keys.PreferencesKeys.LEAGUES
import com.football.datastore.keys.PreferencesKeys.TEAM_INFO
import com.football.model.Leagues
import com.football.model.Team
import com.football.model.Teams
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DataStoreRepositoryImp @Inject constructor(private val context: androidx.datastore.core.DataStore<Preferences>) :
    DataStoreRepository {
    override suspend fun getLeagues(): Flow<Leagues?> = channelFlow {
        val gson = Gson()
        val jsonListFlow = context.data.map { preferences ->
            preferences[LEAGUES] ?: ""
        }

        jsonListFlow.collect { jsonList ->
            if (jsonList.isEmpty()) {
                send(null)
            } else {
                val type = object : TypeToken<Leagues>() {}.type
                send(gson.fromJson(jsonList, type))
            }
        }
    }


    override suspend fun saveLeagues(leagues: Leagues) {
        val gson = Gson()
        val jsonList = gson.toJson(leagues)
        leagues.timeStamp = System.currentTimeMillis()
        context.edit { preferences ->
            preferences[LEAGUES] = jsonList
        }
    }

    override suspend fun getTeamInfo(teamId: String): Flow<Teams?> = channelFlow {
        val gson = Gson()
        val jsonListFlow = context.data.map { preferences ->
            preferences[stringPreferencesKey(TEAM_INFO + teamId)] ?: ""
        }

        jsonListFlow.collect { jsonList ->
            if (jsonList.isEmpty()) {
                send(null)
            } else {
                val type = object : TypeToken<Teams?>() {}.type
                send(gson.fromJson(jsonList, type))
            }
        }
    }

    override suspend fun saveTeamInfo(team: Teams) {
        val gson = Gson()
        val jsonList = gson.toJson(team)
        team.timeStamp = System.currentTimeMillis()
        context.edit { preferences ->
            preferences[stringPreferencesKey(TEAM_INFO + team.response.firstOrNull()?.team?.id)] =
                jsonList
        }
    }

    override suspend fun getApiCallInterval(key: String): Flow<Long> {
        return context.data.map {
            it[stringPreferencesKey(key)].stringToLongSafely()
        }
    }

    override suspend fun setApiCallInterval(key: String, value: Long) {
        context.edit {
            it[stringPreferencesKey(key)] = value.toString()
        }

    }

}