---
name: android-clean-code
description: Enforces Google's Modern Android Development (MAD) standards, Clean Architecture, MVI UDF patterns, Jetpack Compose performance rules, Navigation 3, Material 3 Adaptive, and Paging 3 best practices whenever Android Kotlin code is written or updated.
---

# Modern Android Development (MAD) Clean Code Mandate

## Mandatory Development Rules:
1. **Clean Architecture Invariant:** Keep the `domain` layer pure Kotlin. Never import `android.*` inside domain models or UseCases.
2. **MVI / UDF Enforcement:** 
   - ViewModels MUST expose a single immutable `StateFlow<UiState>`.
   - All user actions MUST pass through a `UiIntent` sealed class/interface.
   - User messages and temporary state updates MUST be represented inside `UiState` and cleared via an intent (e.g., `MessageShown`).
3. **Jetpack Navigation 3 Standard:** Use state-driven `androidx.navigation3` APIs with `@Serializable` `NavKey` destinations instead of legacy string routes and NavControllers.
4. **Jetpack Compose Performance & Readability:**
   - Every Composable MUST accept an optional `modifier: Modifier = Modifier` as its first optional parameter.
   - Do NOT pass `ViewModel` instances into reusable child Composables; pass state primitives and lambda callbacks instead.
   - Always collect flows using `collectAsStateWithLifecycle()`.
   - Provide stable `key` and `contentType` parameters in `LazyColumn` / `LazyRow` items.
   - Use lambda modifiers (`Modifier.graphicsLayer { ... }` / `Modifier.offset { ... }`) for rapidly changing UI states to skip recomposition.
5. **Paging 3 Standard:** Always use Paging 3 for dynamic/paginated lists. Cache Paging flows in `viewModelScope` and handle `LoadState` (Loading, Error) cleanly.
6. **Platform Standards:**
   - Use **KSP** for annotation processing (Room, Hilt) instead of KAPT.
   - Use **Jetpack DataStore** instead of SharedPreferences.
   - Use **Credential Manager API** for user auth/passkeys.
   - Enforce **Edge-to-Edge** (`enableEdgeToEdge()`) with proper `WindowInsets` padding.
   - Manage all dependencies via Gradle Version Catalogs (`libs.versions.toml`).
7. **Readability & Structuring:** Keep Composables under 150 lines, extract sub-composables, use explicit Kotlin visibility modifiers, and execute all async disk/network work via Coroutine `Dispatchers.IO`.

---

## Architecture Implementation Blueprints

### 1. Navigation 3 Destination Contract
```kotlin
package com.football.model.navigation

import kotlinx.serialization.Serializable

interface NavKey

@Serializable
sealed interface Screen : NavKey {
    @Serializable data object FixturesList : Screen
    @Serializable data class MatchDetails(val fixtureId: String) : Screen
    @Serializable data class TeamDetails(val teamId: String, val teamName: String? = null) : Screen
    @Serializable data class LeagueDetails(val leagueId: String, val leagueName: String? = null) : Screen
    @Serializable data class PlayerDetails(val playerId: String, val playerName: String? = null) : Screen
}
```

### 2. MVI State & Intent Pattern
```kotlin
// 1. Single Immutable UI State
sealed interface FixturesUiState {
    data object Loading : FixturesUiState
    data class Success(
        val pagingData: Flow<PagingData<ListItem>>,
        val selectedLeagueId: String? = null,
        val userMessage: String? = null
    ) : FixturesUiState
    data class Error(val message: String) : FixturesUiState
}

// 2. Sealed UI Intent
sealed interface FixturesUiIntent {
    data class SelectLeague(val leagueId: String) : FixturesUiIntent
    data object Refresh : FixturesUiIntent
    data object MessageShown : FixturesUiIntent
}

// 3. Lean MVI ViewModel
@HiltViewModel
class FixturesMviViewModel @Inject constructor(
    private val getPaginatedFixturesUseCase: GetPaginatedFixturesUseCase,
    private val analyticsHelper: AnalyticsHelper,
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "Unhandled exception in FixturesMviViewModel")
        _uiState.update { FixturesUiState.Error(throwable.message ?: "An unexpected error occurred.") }
    }

    private val _uiState = MutableStateFlow<FixturesUiState>(FixturesUiState.Loading)
    val uiState: StateFlow<FixturesUiState> = _uiState.asStateFlow()

    fun onIntent(intent: FixturesUiIntent) {
        when (intent) {
            is FixturesUiIntent.Refresh -> loadData()
            is FixturesUiIntent.SelectLeague -> filterByLeague(intent.leagueId)
            is FixturesUiIntent.MessageShown -> clearUserMessage()
        }
    }
}
```

### 3. Decoupled Route & Stateless Screen
```kotlin
// Route Composable: Injects ViewModel and collects state safely
@Composable
fun FixturesRoute(
    modifier: Modifier = Modifier,
    viewModel: FixturesMviViewModel = hiltViewModel(),
    onNavigateToDetails: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FixturesScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onFixtureClick = onNavigateToDetails,
        modifier = modifier
    )
}

// Pure Stateless Screen Composable
@Composable
fun FixturesScreen(
    uiState: FixturesUiState,
    onIntent: (FixturesUiIntent) -> Unit,
    onFixtureClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Renders based strictly on uiState and passes user interactions through onIntent
}
```
