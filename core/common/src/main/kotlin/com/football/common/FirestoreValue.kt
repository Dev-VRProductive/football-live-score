package com.football.common

object FireStoreParam {
    const val FCM_TOKEN = "fcm_token"
    const val DEVICE_ID = "device_id"
}

object FireStoreCollection {
    const val FAVORITES = "favorites"
    const val ITEMS = "items"
    /** users/{deviceId}/alert_preferences/{entity}_{entityId} */
    const val ALERT_PREFERENCES = "alert_preferences"
}

object FireStoreDocument {
    const val USERS = "users"
}

object FireStoreFields {
    const val LEAGUES = "leagues"
    const val TEAMS = "teams"
    const val PLAYERS = "players"
}