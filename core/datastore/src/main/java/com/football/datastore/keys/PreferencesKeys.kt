package com.football.datastore.keys

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object PreferencesKeys {
    val USER_NAME = stringPreferencesKey("user_name")
    val AGE = intPreferencesKey("age")
    val LEAGUELIST = stringPreferencesKey("leagues_list")

    const val TEAM_INFO="TEAM_INFO_"
    const val TEAM_SQUAD="TEAM_SQUAD_"

    const val TIMESTAMP="_timeStamp"
    const val LEAGUES="leagues"
}