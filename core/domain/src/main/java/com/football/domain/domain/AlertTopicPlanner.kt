package com.football.domain.domain

import com.football.model.alerts.AlertEntity
import com.football.model.alerts.AlertPreference
import com.football.model.alerts.AlertPresets

/** Works out which FCM topics a device should be on. Pure, so the sync worker stays thin. */
object AlertTopicPlanner {

    /**
     * Topics for every favourite (its own choice, else its entity's default preset) plus every
     * followed match that hasn't expired. Choices for items no longer followed are ignored.
     */
    fun desiredTopics(
        favourites: Map<AlertEntity, Set<String>>,
        preferences: List<AlertPreference>,
        defaultPresets: Map<AlertEntity, String>,
        now: Long,
    ): Set<String> {
        val byItem = preferences.associateBy { it.entity to it.entityId }
        val topics = mutableSetOf<String>()

        for ((entity, ids) in favourites) {
            if (entity == AlertEntity.MATCH) continue
            val defaultKinds = AlertPresets.kindsOf(entity, defaultPresets[entity] ?: AlertPresets.builtInDefault(entity))
            for (id in ids) {
                val kinds = byItem[entity to id]?.kinds ?: defaultKinds
                topics += AlertPresets.topicsFor(entity, id, kinds)
            }
        }
        for (match in preferences) {
            if (match.entity != AlertEntity.MATCH || (match.expiresAt ?: Long.MAX_VALUE) <= now) continue
            topics += AlertPresets.topicsFor(AlertEntity.MATCH, match.entityId, match.kinds)
        }
        return topics
    }

    /** Whole-item topics used before per-kind topics (app versions before 3.1). */
    fun legacyTopics(favourites: Map<AlertEntity, Set<String>>): Set<String> =
        favourites.filterKeys { it != AlertEntity.MATCH }
            .flatMap { (entity, ids) -> ids.map { "${entity.topic}_$it" } }
            .toSet()

    /** Preferences that can be deleted: expired matches, and items no longer followed. */
    fun stalePreferences(
        favourites: Map<AlertEntity, Set<String>>,
        preferences: List<AlertPreference>,
        now: Long,
    ): List<AlertPreference> = preferences.filter { preference ->
        if (preference.entity == AlertEntity.MATCH) (preference.expiresAt ?: Long.MAX_VALUE) <= now
        else preference.entityId !in favourites[preference.entity].orEmpty()
    }
}
