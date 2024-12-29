package com.football.datastore.keys

import android.content.Context
import androidx.datastore.core.DataStore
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
    val LEAGUELIST = stringPreferencesKey("leagues_list")

    const val TEAM_INFO="TEAM_INFO_"

    const val TIMESTAMP="_timeStamp"
    const val LEAGUES="leagues"
}