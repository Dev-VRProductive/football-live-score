package com.football.domain.repository

import com.football.model.alerts.AlertEntity
import com.football.model.alerts.AlertPreference
import kotlinx.coroutines.flow.Flow

/** The alert choices fans made per followed item, plus their default preset per entity. */
interface AlertPreferenceRepository {
    fun observe(entity: AlertEntity, entityId: String): Flow<AlertPreference?>
    suspend fun getAll(): List<AlertPreference>
    suspend fun save(preference: AlertPreference)
    suspend fun delete(entity: AlertEntity, entityId: String)

    /** Preset id a new follow of [entity] starts with */
    fun observeDefaultPreset(entity: AlertEntity): Flow<String>
    suspend fun setDefaultPreset(entity: AlertEntity, presetId: String)
}

/** Brings the device's FCM topic subscriptions in line with favourites and alert choices. */
interface TopicSync {
    /** Queues a sync; returns immediately. Several calls in a row collapse into one run. */
    fun requestSync()
}
