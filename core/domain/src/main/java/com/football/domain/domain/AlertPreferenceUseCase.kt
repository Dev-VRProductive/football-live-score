package com.football.domain.domain

import com.football.domain.repository.AlertPreferenceRepository
import com.football.domain.repository.TopicSync
import com.football.model.alerts.AlertEntity
import com.football.model.alerts.AlertKind
import com.football.model.alerts.AlertPreference
import com.football.model.alerts.AlertPresets
import com.football.model.alerts.AlertSelection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Which match alerts a fan gets per team, league, player and followed match. An item the fan never
 * changed uses its entity's default preset; every change re-syncs the device's FCM topics.
 */
class AlertPreferenceUseCase @Inject constructor(
    private val repository: AlertPreferenceRepository,
    private val topicSync: TopicSync,
) {
    /**
     * The kinds on for an item. A favourite with no choice of its own uses its entity's default;
     * a match is only on once followed with the bell, and goes back to off when its alerts end.
     */
    fun observeSelection(
        entity: AlertEntity,
        entityId: String,
        now: () -> Long = System::currentTimeMillis,
    ): Flow<AlertSelection> =
        combine(repository.observe(entity, entityId), repository.observeDefaultPreset(entity)) { preference, defaultPreset ->
            val kinds = when {
                entity == AlertEntity.MATCH ->
                    preference?.takeIf { (it.expiresAt ?: Long.MAX_VALUE) > now() }?.kinds.orEmpty()
                else -> preference?.kinds ?: AlertPresets.kindsOf(entity, defaultPreset)
            }
            AlertSelection(entity, entityId, kinds, AlertPresets.presetMatching(entity, kinds))
        }

    suspend fun selectPreset(entity: AlertEntity, entityId: String, presetId: String) {
        setKinds(entity, entityId, AlertPresets.kindsOf(entity, presetId))
    }

    suspend fun toggleKind(selection: AlertSelection, kind: AlertKind) {
        val kinds = if (kind in selection.kinds) selection.kinds - kind else selection.kinds + kind
        setKinds(selection.entity, selection.entityId, kinds)
    }

    private suspend fun setKinds(entity: AlertEntity, entityId: String, kinds: Set<AlertKind>) {
        val existing = repository.observe(entity, entityId).first()
        // A followed match with nothing switched on is simply no longer followed
        if (entity == AlertEntity.MATCH && kinds.isEmpty()) {
            repository.delete(entity, entityId)
        } else {
            // A match switched back on after being turned off has lost its kick-off time
            val expiresAt = existing?.expiresAt
                ?: if (entity == AlertEntity.MATCH) System.currentTimeMillis() + MATCH_ALERT_WINDOW_MS else null
            repository.save(AlertPreference(entity, entityId, kinds, expiresAt))
        }
        topicSync.requestSync()
    }

    /** Whether alerts are on for this match (followed with the bell, and not finished). */
    fun observeMatchFollowed(fixtureId: String, now: () -> Long = System::currentTimeMillis): Flow<Boolean> =
        repository.observe(AlertEntity.MATCH, fixtureId).map { preference ->
            preference != null && preference.kinds.isNotEmpty() && (preference.expiresAt ?: Long.MAX_VALUE) > now()
        }

    /** Follows a match with the fan's match default. Alerts stop [MATCH_ALERT_WINDOW_MS] after kick-off. */
    suspend fun followMatch(fixtureId: String, kickoffMillis: Long) {
        val defaultPreset = repository.observeDefaultPreset(AlertEntity.MATCH).first()
        repository.save(
            AlertPreference(
                entity = AlertEntity.MATCH,
                entityId = fixtureId,
                kinds = AlertPresets.kindsOf(AlertEntity.MATCH, defaultPreset),
                expiresAt = kickoffMillis + MATCH_ALERT_WINDOW_MS,
            )
        )
        topicSync.requestSync()
    }

    suspend fun unfollowMatch(fixtureId: String) {
        repository.delete(AlertEntity.MATCH, fixtureId)
        topicSync.requestSync()
    }

    /** A default saved from a preset that no longer exists reads as the built-in one. */
    fun observeDefaultPreset(entity: AlertEntity): Flow<String> = repository.observeDefaultPreset(entity).map { id ->
        id.takeIf { saved -> AlertPresets.presetsFor(entity).any { it.id == saved } } ?: AlertPresets.builtInDefault(entity)
    }

    suspend fun setDefaultPreset(entity: AlertEntity, presetId: String) {
        repository.setDefaultPreset(entity, presetId)
        topicSync.requestSync()
    }

    companion object {
        /** Long enough for extra time, penalties and a late full-time update */
        const val MATCH_ALERT_WINDOW_MS = 5 * 60 * 60 * 1000L
    }
}
