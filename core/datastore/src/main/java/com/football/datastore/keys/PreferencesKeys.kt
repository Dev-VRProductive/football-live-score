package com.football.datastore.keys

import android.content.Context
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.football.datastore.di.dataStore
import com.football.model.Leagues
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

object PreferencesKeys {
    val USER_NAME = stringPreferencesKey("user_name")
    val AGE = intPreferencesKey("age")
    val LEAGUES= stringPreferencesKey("leagues")

    fun getJsonObject(context: Context): Flow<Leagues?> {
        val gson = Gson()
        val USER_KEY = stringPreferencesKey("user_data")

        return context.dataStore.data.map { preferences ->
            val jsonString = preferences[USER_KEY]
            jsonString?.let { gson.fromJson(it, Leagues::class.java) }
        }
    }
}