package com.football.model.alerts

/**
 * One kind of match alert the server sends. [topic] is the FCM topic suffix it publishes to:
 * `{entity}_{id}_{topic}`, e.g. `team_40_goal`.
 */
enum class AlertKind(val topic: String) {
    KICKOFF("kickoff"),
    FULL_TIME("ft"),
    GOAL("goal"),
    GOAL_DISALLOWED("var"),
    RED_CARD("red");

    companion object {
        fun fromTopic(topic: String): AlertKind? = entries.firstOrNull { it.topic == topic }
    }
}

/** What a fan follows. [topic] is the FCM topic prefix. */
enum class AlertEntity(val topic: String) {
    TEAM("team"),
    LEAGUE("league"),
    PLAYER("player"),
    MATCH("match");

    companion object {
        fun fromTopic(topic: String): AlertEntity? = entries.firstOrNull { it.topic == topic }
    }
}

/** A fan's own choice for one followed item. Items without one use their entity's default preset. */
data class AlertPreference(
    val entity: AlertEntity,
    val entityId: String,
    val kinds: Set<AlertKind>,
    /** Followed matches stop alerting after this time (epoch millis); null for favourites */
    val expiresAt: Long? = null,
)

/** A named set of kinds offered in the alert sheet. [id] is stable: it is stored and logged. */
data class AlertPreset(val id: String, val kinds: Set<AlertKind>)

/** What the alert sheet shows for one item: the kinds on, and the preset they match, if any. */
data class AlertSelection(
    val entity: AlertEntity,
    val entityId: String,
    val kinds: Set<AlertKind>,
    val presetId: String?,
)

/** The options each entity offers, in the order the sheet shows them. */
object AlertPresets {
    const val OFF = "off"
    const val GOALS_ONLY = "goals_only"
    const val ALL = "all"
    const val RESULTS_ONLY = "results_only"
    const val GOALS_AND_RESULTS = "goals_and_results"

    private val MATCH_KINDS = listOf(
        AlertKind.KICKOFF, AlertKind.GOAL, AlertKind.GOAL_DISALLOWED, AlertKind.RED_CARD, AlertKind.FULL_TIME,
    )

    private val TEAM_OR_MATCH = listOf(
        AlertPreset(OFF, emptySet()),
        AlertPreset(GOALS_ONLY, setOf(AlertKind.GOAL, AlertKind.GOAL_DISALLOWED)),
        AlertPreset(ALL, MATCH_KINDS.toSet()),
    )

    /** The kinds an entity's sheet lists, in match order. Players get no alerts from the server yet. */
    fun kindsFor(entity: AlertEntity): List<AlertKind> = when (entity) {
        AlertEntity.TEAM, AlertEntity.MATCH, AlertEntity.LEAGUE -> MATCH_KINDS
        AlertEntity.PLAYER -> emptyList()
    }

    fun presetsFor(entity: AlertEntity): List<AlertPreset> = when (entity) {
        AlertEntity.TEAM, AlertEntity.MATCH -> TEAM_OR_MATCH
        AlertEntity.LEAGUE -> listOf(
            AlertPreset(OFF, emptySet()),
            AlertPreset(GOALS_ONLY, setOf(AlertKind.GOAL, AlertKind.GOAL_DISALLOWED)),
            AlertPreset(RESULTS_ONLY, setOf(AlertKind.FULL_TIME)),
            AlertPreset(GOALS_AND_RESULTS, setOf(AlertKind.GOAL, AlertKind.GOAL_DISALLOWED, AlertKind.FULL_TIME)),
            AlertPreset(ALL, MATCH_KINDS.toSet()),
        )
        AlertEntity.PLAYER -> listOf(AlertPreset(OFF, emptySet()))
    }

    /** The preset a new follow starts with, unless the fan changed the default in Settings. */
    fun builtInDefault(entity: AlertEntity): String = when (entity) {
        AlertEntity.TEAM, AlertEntity.MATCH, AlertEntity.LEAGUE -> GOALS_ONLY
        AlertEntity.PLAYER -> OFF
    }

    fun kindsOf(entity: AlertEntity, presetId: String): Set<AlertKind> =
        presetsFor(entity).firstOrNull { it.id == presetId }?.kinds
            ?: presetsFor(entity).first { it.id == builtInDefault(entity) }.kinds

    /** The preset exactly matching [kinds], or null when the fan made a custom mix. */
    fun presetMatching(entity: AlertEntity, kinds: Set<AlertKind>): String? =
        presetsFor(entity).firstOrNull { it.kinds == kinds }?.id

    /** The FCM topics a device follows for this choice. */
    fun topicsFor(entity: AlertEntity, entityId: String, kinds: Set<AlertKind>): Set<String> =
        kinds.mapTo(mutableSetOf()) { "${entity.topic}_${entityId}_${it.topic}" }
}
