package com.football.score.matches.ui.list

import androidx.paging.PagingData
import com.football.model.ListItem
import kotlinx.coroutines.flow.Flow

/**
 * Modern Android Architecture MVI State Contract for Fixtures.
 *
 * Adheres strictly to Google's MAD & UDF architecture guidelines:
 * 1. Single Immutable UiState: Complete screen representation without fragmented state flows.
 * 2. Sealed UiIntent: Explicit user intentions and system events processed by the ViewModel.
 * 3. Event Handling Without Channels: One-off UI messages (e.g. Snackbars, errors) modeled
 *    as nullable fields in UiState, dismissed via explicit [FixturesUiIntent.MessageShown].
 */
sealed interface FixturesUiState {
    data object Loading : FixturesUiState

    data class Success(
        val pagingData: Flow<PagingData<ListItem>>,
        val selectedLeagueId: String? = null,
        val userMessage: String? = null
    ) : FixturesUiState

    data class Error(val message: String) : FixturesUiState
}

sealed interface FixturesUiIntent {
    data class SelectLeague(val leagueId: String) : FixturesUiIntent
    data object Refresh : FixturesUiIntent
    data object MessageShown : FixturesUiIntent
    data class FixtureCardClicked(
        val fixtureId: String,
        val homeTeam: String,
        val awayTeam: String,
        val leagueName: String,
        val matchStatus: String,
        val sourceScreen: String = "fixtures_mvi"
    ) : FixturesUiIntent
}
