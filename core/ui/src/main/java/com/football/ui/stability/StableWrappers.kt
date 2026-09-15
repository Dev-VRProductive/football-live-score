package com.football.ui.stability

import androidx.compose.runtime.Immutable
import com.football.model.LeagueHeader
import com.football.model.MatchUiModel

/**
 * :core:model is a pure Kotlin/JVM module with no Compose dependency, so its data classes
 * can't carry @Immutable themselves. These thin wrappers restore that compile-time stability
 * guarantee at the UI layer for the models actually rendered by list-row composables, so
 * unchanged rows can still skip recomposition.
 */
@Immutable
data class StableMatchUiModel(val value: MatchUiModel)

@Immutable
data class StableLeagueHeader(val value: LeagueHeader)
