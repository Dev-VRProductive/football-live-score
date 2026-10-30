---
name: modern-android-architecture
description: Comprehensive guidelines for Modern Android Development (MAD), Clean Architecture, MVI Unidirectional Data Flow, Jetpack Navigation 3, Compose stability, Paging 3, and KSP tooling in FootKick.
---

# Modern Android Architecture & MAD Engineering Guidelines

This guide establishes the mandatory engineering standards for the FootKick Android application (`com.football.score.app`). All feature implementations, refactorings, and code generation must strictly conform to Google's latest **Modern Android Development (MAD)** best practices and Clean Architecture principles.

---

## 1. Clean Architecture & Layer Separation

The application enforces strict separation across three layers: **Presentation**, **Domain**, and **Data**.

```
+-------------------------------------------------------------------+
|                        PRESENTATION LAYER                         |
|   Composables (Stateless) <--> ViewModel (MVI / UDF StateFlow)   |
+---------------------------------+---------------------------------+
                                  | consumes
                                  v
+-------------------------------------------------------------------+
|                           DOMAIN LAYER                            |
|    Pure Kotlin: UseCases / Interactors, Domain Models, Contracts   |
|                 (STRICTLY ZERO android.* IMPORTS)                 |
+---------------------------------+---------------------------------+
                                  ^ implements
                                  |
+---------------------------------+---------------------------------+
|                            DATA LAYER                             |
| Repositories (Offline-First), Remote & Local Data Sources, Mappers |
|    (Room KSP, Retrofit / Ktor, Jetpack DataStore, WorkManager)    |
+-------------------------------------------------------------------+
```

### 1.1 Pure Kotlin Domain Layer Rules
- **ZERO Framework Imports**: The `domain` module must be pure Kotlin. Never import `android.*` packages (e.g., `android.content.Context`, `android.telephony.*`, `android.os.*`, `android.util.Log`).
- **Device Abstraction**: If domain logic requires platform info (e.g., country code, locale), declare a pure Kotlin interface in `core:domain` (e.g., `DeviceLocaleProvider`) and implement it in `core:data` using Android APIs.
- **Single Responsibility Use Cases**: Name use cases after distinct business actions (e.g., `GetMatchDetailsUseCase`, `ToggleFavoriteTeamUseCase`). Use cases should invoke repository contracts and map results into domain entities.

### 1.2 Data Layer & Offline-First Strategy
- **Repository as Single Source of Truth**: Repositories coordinate remote APIs and local storage. Expose data as reactive Kotlin `Flow<T>`.
- **Entity Isolation via Mappers**:
  - Network DTOs (`com.football.network.model.*`) represent remote schemas.
  - Room Entities (`com.football.score.database.model.*`) represent local SQLite tables.
  - Domain Models (`com.football.model.*`) represent business concepts.
  - Always use extension functions (`toDomain()`, `toEntity()`) to map between layers. Never leak network or database entities to the UI.
- **Paging 3 + RemoteMediator**: For large feeds (fixtures, standings, player lists), implement `RemoteMediator` to seamlessly cache remote pages into Room and expose a `PagingSource` directly from Room DAOs.

### 1.3 Dependency Injection (Hilt + KSP)
- **KSP Only**: Never use deprecated KAPT. All annotation processors (Room, Hilt) must run on KSP.
- **Constructor Injection**: Inject dependencies via `@Inject constructor(...)`.
- **Module Optimization**: Use `@Binds` instead of `@Provides` whenever binding an interface to its concrete implementation.
- **Scoping**: Use `@Singleton` for app-wide singletons (network clients, Room databases, DataStore) and `@ViewModelScoped` where appropriate.

---

## 2. Presentation & MVI Unidirectional Data Flow (UDF)

### 2.1 Unidirectional Data Flow Contract
Every screen must define a single immutable state and consume explicit user actions:

```kotlin
// 1. Single Immutable UI State
sealed interface FixtureDetailUiState {
    object Loading : FixtureDetailUiState
    data class Success(
        val fixture: FixtureDetail,
        val isFavorite: Boolean = false,
        val userMessage: String? = null // For Snackbars / Alerts
    ) : FixtureDetailUiState
    data class Error(val message: String) : FixtureDetailUiState
}

// 2. Sealed UI Actions / Intents
sealed interface FixtureDetailUiIntent {
    object Refresh : FixtureDetailUiIntent
    object ToggleFavorite : FixtureDetailUiIntent
    object DismissMessage : FixtureDetailUiIntent
}

// 3. ViewModel Standard Structure
@HiltViewModel
class FixtureDetailViewModel @Inject constructor(
    private val getFixtureDetailUseCase: GetFixtureDetailUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "Unhandled exception in FixtureDetailViewModel")
        _uiState.update { FixtureDetailUiState.Error("An unexpected error occurred.") }
    }

    private val _uiState = MutableStateFlow<FixtureDetailUiState>(FixtureDetailUiState.Loading)
    val uiState: StateFlow<FixtureDetailUiState> = _uiState.asStateFlow()

    fun onIntent(intent: FixtureDetailUiIntent) {
        when (intent) {
            is FixtureDetailUiIntent.Refresh -> loadFixture()
            is FixtureDetailUiIntent.ToggleFavorite -> handleToggleFavorite()
            is FixtureDetailUiIntent.DismissMessage -> clearMessage()
        }
    }
}
```

### 2.2 Event Handling ("No Event Channels")
- **Anti-Pattern**: Avoid using `Channel<UiEvent>` or `SharedFlow<UiEvent>` for one-off events (snackbars, toasts, navigation triggers).
- **Recommended**: Model one-off notifications inside `UiState` (e.g., `userMessage: String? = null`). Once displayed, the UI dispatches a `DismissMessage` intent to clear it.
- **Navigation Actions**: Navigation is driven directly by user callbacks in the composable (`onNavigateToMatch: (String) -> Unit`), not by ViewModel side-effect channels.

### 2.3 ViewModel Anti-Patterns
- **No Android Context/Activity**: Never store `Context`, `Activity`, `View`, or Compose `State` instances in ViewModels.
- **Never Pass ViewModels into Reusable/Leaf Composables**:
  - Top-level Route: `FixtureDetailRoute(viewModel: FixtureDetailViewModel = hiltViewModel(), ...)` collects state.
  - Screen Composable: `FixtureDetailScreen(uiState: FixtureDetailUiState, onIntent: (FixtureDetailUiIntent) -> Unit)` is pure and stateless.
  - Leaf Items: `PlayerCard(player: Player, onClick: () -> Unit)` must only accept required primitive/domain parameters and lambda callbacks.

---

## 3. Jetpack Compose Performance & Modern Stack

### 3.1 Lifecycle-Aware State Collection
- **Mandatory**: Always use `collectAsStateWithLifecycle()` when collecting `Flow` / `StateFlow` inside Compose.
- **Prohibited**: Never use raw `collectAsState()`, which keeps collecting flows while the app is in the background, wasting CPU and battery.

```kotlin
@Composable
fun FixtureDetailRoute(
    viewModel: FixtureDetailViewModel = hiltViewModel(),
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FixtureDetailScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onBackClick = onBackClick
    )
}
```

### 3.2 Lazy Layout Stability & Recomposition Optimization
- **Stable Keys**: Always supply a unique, stable key for every item in `LazyColumn` and `LazyRow`:
  ```kotlin
  items(
      items = fixtures,
      key = { fixture -> fixture.id },
      contentType = { "fixture_card" }
  ) { fixture ->
      FixtureCard(fixture = fixture, onClick = { onSelectFixture(fixture.id) })
  }
  ```
- **Content Type**: Always specify `contentType` for heterogeneous lists to enable optimal Android view recycling in Compose.
- **Deferred State Reads**: Defer reading frequently changing state (e.g. scroll offsets, animations) into layout or draw phases:
  ```kotlin
  // Preferred: Skips recomposition
  Modifier.graphicsLayer {
      alpha = scrollOffset / 100f
  }
  ```
- **Paging Flows**: Wrap `Flow<PagingData<T>>` in `remember` if derived inside Composable bodies, or expose directly from ViewModel `val pagingData = ... .cachedIn(viewModelScope)`.

### 3.3 Navigation 3 (State-Driven Navigation)
- Navigation must be type-safe and state-driven using `@Serializable` keys:
  ```kotlin
  @Serializable
  sealed interface Screen : NavKey {
      @Serializable object FixturesList : Screen
      @Serializable data class MatchDetails(val fixtureId: String) : Screen
      @Serializable data class TeamDetails(val teamId: String) : Screen
  }
  ```
- Do not construct string-based routes with query parameters (`"match/{id}?date={date}"`).

### 3.4 Adaptive Layouts (Material 3 Adaptive)
- Design screens to gracefully scale across mobile, foldable, and tablet form factors.
- Use `ListDetailPaneScaffold` for split-pane master-detail flows (e.g., Matches feed on left pane, Match Details on right pane on tablets/foldables).
- Use `SupportingPaneScaffold` for auxiliary context panels (e.g., live statistics or team lineups).

### 3.5 System UI & Edge-to-Edge
- `enableEdgeToEdge()` must be called in `MainActivity.onCreate()`.
- Use `WindowInsets.safeDrawing`, `WindowInsets.statusBars`, and `WindowInsets.navigationBars` padding to avoid content overlapping system bars or camera cutouts.

### 3.6 Security & Authentication
- Replace legacy Google Sign-In with **Android Credential Manager API** supporting Passkeys and Federated Identity.
- Utilize **Google Play Integrity API** for client attestation and abuse protection.

---

## 4. Code Quality & Architectural Review Checklist

Before approving any PR or completing a code generation task, verify every item on this checklist:

| Check | Requirement | Verification Method |
|---|---|---|
| **Domain Purity** | Zero `android.*` imports in `core:domain` | Grep for `import android.` in `core:domain` |
| **UDF Compliance** | Single `StateFlow<UiState>` + sealed `UiIntent` | Check ViewModel declarations |
| **No Event Channels** | One-off UI messages modeled in `UiState` | No `Channel<UiEvent>` in ViewModels |
| **No VM in Leaf Views** | Reusable/leaf composables receive values & lambdas | Check parameters of items in `LazyColumn` |
| **Lifecycle Collection** | `collectAsStateWithLifecycle()` used everywhere | Grep for raw `collectAsState()` in UI |
| **Lazy Layout Keys** | Every `items(...)` has `key` and `contentType` | Check `LazyColumn` / `LazyRow` usage |
| **Exception Handling** | ViewModel coroutines use `CoroutineExceptionHandler` | Verify `viewModelScope.launch` calls |
| **File Size Limit** | ViewModels and Composables <= 150 LOC | Decompose bloated screens into modular components |
| **No Hardcoded Tokens** | All typography, colors, and dimensions use Material3 / Core Theme | Check for hardcoded `Color(0x...)` or `dp` |
| **Offline-First Data** | Repositories leverage local database/DataStore caches | Check repository caching policies |
| **KSP Exclusivity** | No `kapt` plugins in `build.gradle.kts` | Verify Gradle catalogs and module builds |
