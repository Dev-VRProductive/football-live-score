package com.football.data.repository.alerts

import android.content.Context
import com.football.common.FireStoreCollection.ALERT_PREFERENCES
import com.football.common.FireStoreDocument.USERS
import com.football.common.extensions.getAndroidId
import com.football.common.extensions.recordException
import com.football.common.extensions.toStringOrEmpty
import com.football.common.network.di.ApplicationScope
import com.football.datastore.keys.PreferencesKeys
import com.football.domain.repository.AlertPreferenceRepository
import com.football.domain.repository.DataStoreRepository
import com.football.model.alerts.AlertEntity
import com.football.model.alerts.AlertKind
import com.football.model.alerts.AlertPreference
import com.football.model.alerts.AlertPresets
import com.football.score.database.dao.AlertPreferenceDao
import com.football.score.database.model.AlertPreferenceEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Alert choices live in Room and are copied to Firestore (when the remote sync flag is on) so a
 * reinstall can restore them; see [restoreFromFirestore]. Default presets live in DataStore.
 */
class AlertPreferenceRepositoryImp @Inject constructor(
    private val context: Context,
    private val dao: AlertPreferenceDao,
    private val dataStoreRepository: DataStoreRepository,
    @ApplicationScope private val appScope: CoroutineScope,
) : AlertPreferenceRepository {

    override fun observe(entity: AlertEntity, entityId: String): Flow<AlertPreference?> =
        dao.observe(entity.topic, entityId).map { it?.toDomain() }

    override suspend fun getAll(): List<AlertPreference> = dao.getAll().mapNotNull { it.toDomain() }

    override suspend fun save(preference: AlertPreference) {
        dao.upsert(preference.toEntity(System.currentTimeMillis()))
        mirror { document(preference.entity, preference.entityId).set(preference.toFirestore()).await() }
    }

    override suspend fun delete(entity: AlertEntity, entityId: String) {
        dao.delete(entity.topic, entityId)
        mirror { document(entity, entityId).delete().await() }
    }

    override fun observeDefaultPreset(entity: AlertEntity): Flow<String> = flow {
        emitAll(
            dataStoreRepository.getString(PreferencesKeys.ALERT_DEFAULT_PRESET_PREFIX + entity.topic)
                .map { stored -> stored.takeIf { id -> AlertPresets.presetsFor(entity).any { it.id == id } } ?: AlertPresets.builtInDefault(entity) }
        )
    }

    override suspend fun setDefaultPreset(entity: AlertEntity, presetId: String) {
        dataStoreRepository.setValue(PreferencesKeys.ALERT_DEFAULT_PRESET_PREFIX + entity.topic, presetId)
    }

    /** Puts the alert choices saved for this device back into Room, e.g. after a reinstall. */
    suspend fun restoreFromFirestore() {
        if (!isSyncEnabled()) return
        val documents = FirebaseFirestore.getInstance().collection(USERS).document(deviceId())
            .collection(ALERT_PREFERENCES).get().await().documents
        for (document in documents) {
            val entity = AlertEntity.fromTopic(document.getString("entity").orEmpty()) ?: continue
            val entityId = document.getString("entityId") ?: continue
            @Suppress("UNCHECKED_CAST")
            val kinds = (document.get("kinds") as? List<String>).orEmpty().mapNotNullTo(mutableSetOf(), AlertKind::fromTopic)
            val expiresAt = document.getLong("expiresAt")
            dao.upsert(AlertPreference(entity, entityId, kinds, expiresAt).toEntity(document.getLong("updatedAt") ?: 0L))
        }
    }

    // Firestore is a backup copy: writes run in the background and never hold up the screen
    private fun mirror(write: suspend FirebaseFirestore.() -> Unit) {
        appScope.launch {
            try {
                if (isSyncEnabled()) FirebaseFirestore.getInstance().write()
            } catch (e: Exception) {
                e.recordException()
            }
        }
    }

    private suspend fun isSyncEnabled() = dataStoreRepository.isDataSyncWithFireStore().firstOrNull() == true

    private fun deviceId() = getAndroidId(context).toStringOrEmpty()

    private fun FirebaseFirestore.document(entity: AlertEntity, entityId: String) =
        collection(USERS).document(deviceId()).collection(ALERT_PREFERENCES).document("${entity.topic}_$entityId")
}

private fun AlertPreference.toEntity(updatedAt: Long) = AlertPreferenceEntity(
    entity = entity.topic,
    entityId = entityId,
    kinds = kinds.joinToString(",") { it.topic },
    expiresAt = expiresAt,
    updatedAt = updatedAt,
)

private fun AlertPreferenceEntity.toDomain(): AlertPreference? {
    val entity = AlertEntity.fromTopic(entity) ?: return null
    val kinds = kinds.split(',').filter { it.isNotBlank() }.mapNotNullTo(mutableSetOf(), AlertKind::fromTopic)
    return AlertPreference(entity, entityId, kinds, expiresAt)
}

private fun AlertPreference.toFirestore() = hashMapOf(
    "entity" to entity.topic,
    "entityId" to entityId,
    "kinds" to kinds.map { it.topic },
    "expiresAt" to expiresAt,
    "updatedAt" to System.currentTimeMillis(),
)
