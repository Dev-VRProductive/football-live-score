package com.football.data.repository.datastore

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.football.common.extensions.isApiCallNotExpired
import com.football.common.extensions.stringToLongSafely
import com.football.common.extensions.toStringOrEmpty
import com.football.common.remoteconfig.RemoteConfigKeys.TEAM_INFO_LISTING_INTERVAL
import com.football.common.remoteconfig.RemoteConfigKeys.TEAM_SQUAD_INTERVAL
import com.football.datastore.keys.PreferencesKeys.LEAGUELIST
import com.football.datastore.keys.PreferencesKeys.TEAM_INFO
import com.football.datastore.keys.PreferencesKeys.TEAM_SQUAD
import com.football.datastore.keys.PreferencesKeys.TIMESTAMP
import com.football.model.Leagues
import com.football.model.PlayerSquad
import com.football.model.Teams
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DataStoreRepositoryImp @Inject constructor(private val context: androidx.datastore.core.DataStore<Preferences>) :
    DataStoreRepository {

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
                val team = gson.fromJson(jsonList, type) as Teams
                val time = getLong(TEAM_INFO_LISTING_INTERVAL).firstOrNull()
                val isNotExpired = isApiCallNotExpired(team.timeStamp, time?:0)
                if (isNotExpired){
                    send(team)
                }else{
                    send(null)
                }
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

    override suspend fun saveLeagues(leagues: Leagues) {
        val gson = Gson()
        leagues.timeStamp = System.currentTimeMillis()
        val jsonList = gson.toJson(leagues)
        context.edit { preferences ->
            preferences[LEAGUELIST] =
                jsonList
        }
    }

    override suspend fun getLeagues(): Flow<Leagues>  = channelFlow {
        val gson = Gson()
        val jsonListFlow = context.data.map { preferences ->
            preferences[LEAGUELIST] ?: ""
        }

        jsonListFlow.collect { jsonList ->
            if (jsonList.isEmpty()) {
                send(Leagues())
            } else {
                val type = object : TypeToken<Leagues?>() {}.type
                send(gson.fromJson(jsonList, type))
            }
        }
    }
    override suspend fun getLong(key: String): Flow<Long> {
        return context.data.map {
            it[stringPreferencesKey(key)].stringToLongSafely()
        }
    }

    override suspend fun getString(key: String): Flow<String> {
        return context.data.map {
            it[stringPreferencesKey(key)].toStringOrEmpty()
        }
    }

    override suspend fun setValue(key: String, value: Any) {
        context.edit {
            it[stringPreferencesKey(key)] = value.toString()
        }

    }



    override suspend fun getTimeStamp(key: String): Flow<Long> {
        return context.data.map {
            it[stringPreferencesKey(key+ TIMESTAMP)].stringToLongSafely()
        }
    }

    override suspend fun setTimeStamp(key: String) {
        context.edit {
            it[stringPreferencesKey(key+ TIMESTAMP)]= System.currentTimeMillis().toStringOrEmpty()
        }
    }

    override suspend fun getTeamSquadInfo(teamId: String): Flow<PlayerSquad?> = channelFlow {
        val gson = Gson()
        val jsonListFlow = context.data.map { preferences ->
            preferences[stringPreferencesKey(TEAM_SQUAD + teamId)] ?: ""
        }

        jsonListFlow.collect { jsonList ->
            if (jsonList.isEmpty()) {
                send(null)
            } else {
                val type = object : TypeToken<PlayerSquad?>() {}.type
                val squad = gson.fromJson(jsonList, type) as PlayerSquad
                val time = getLong(TEAM_SQUAD_INTERVAL).firstOrNull()
                val isNotExpired = isApiCallNotExpired(squad.timeStamp, time?:0)
                if (isNotExpired){
                    send(squad)
                }else{
                    send(null)
                }
            }
        }
    }

    override suspend fun saveTeamSquadInfo(team: PlayerSquad) {
        val gson = Gson()
        val jsonList = gson.toJson(team)
        team.timeStamp = System.currentTimeMillis()
        context.edit { preferences ->
            preferences[stringPreferencesKey(TEAM_SQUAD + team.response?.firstOrNull()?.team?.id)] =
                jsonList
        }
    }

}