package com.football.score.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity

/**
 * A fan's own alert choice for one followed item. Only explicit choices are stored; items without
 * a row use their entity's default preset.
 */
@Entity(tableName = "alert_preferences", primaryKeys = ["entity", "entity_id"])
data class AlertPreferenceEntity(
    /** team, league, player or match (AlertEntity.topic) */
    val entity: String,
    @ColumnInfo(name = "entity_id") val entityId: String,
    /** Comma-separated AlertKind.topic values; empty when the fan switched everything off */
    val kinds: String,
    /** Followed matches only: when alerts stop (epoch millis) */
    @ColumnInfo(name = "expires_at") val expiresAt: Long?,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)
