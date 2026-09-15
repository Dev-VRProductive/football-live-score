package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persists the raw JSON of a [com.football.model.Fixtures] response, keyed by the query that
 * produced it. This is what makes fixture/match listings survive process death and gives the
 * app something to show offline — previously this data only ever lived in an in-memory
 * ConcurrentHashMap that vanished with the process (see the engineering audit's "no offline
 * persistence for fixtures" finding).
 *
 * A JSON blob rather than a fully relational fixture schema is a deliberate scope choice: the
 * upstream response shape (nested fixture/goals/teams/league/score) is large and already modeled
 * as @Serializable classes in :core:model, and re-deriving a relational schema from it would be
 * a much larger, riskier migration for the same practical benefit here.
 */
@Entity(tableName = "fixture_cache")
data class FixtureCache(
    @PrimaryKey
    val cacheKey: String,
    val json: String,
    val cachedAt: Long
)
