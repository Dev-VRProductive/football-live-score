---
name: footkick-architecture
description: Guides the architectural boundaries, dependency injection (Hilt), data flows (Flow, Coroutines), UI design system, and multi-module layout in FootKick.
---

# FootKick Architectural Boundary & Design System Guidelines

This document serves as the source of truth for architectural boundaries, modular layers, data
bindings, dependency injection conventions, and asynchronous streaming paradigms in the FootKick
codebase. Use this guide alongside [.agents/skills/modern-android-architecture/SKILL.md](file:///Users/dipesh.saini/AndroidStudioProjects/FootKick/.agents/skills/modern-android-architecture/SKILL.md) to review pull requests, design features, and implement changes according to Google's Modern Android Development (MAD) standards.

---

## 1. Modular Architecture Boundaries

FootKick is modularized using a layer-based and feature-based architecture pattern.

```
                  +-----------------------------------+
                  |            :app                   |
                  +-----------------+-----------------+
                                    |
                                    v
                  +-----------------------------------+
                  |         :feature:*                |
                  |  (home, matches, player, etc.)    |
                  +--------+-----------------+--------+
                           |                 |
                           v                 v
                  +----------------+ +----------------+
                  |  :core:domain  | |  :core:ui      |
                  |  (contracts,   | |  :core:design  |
                  |   use cases)   | |   system       |
                  +--------+-------+ +----------------+
                           ^
                           |
                  +--------+-------+
                  |  :core:data    |
                  |  (Repository   |
                  |   impl, cache) |
                  +---+-------+----+
                      |       |
                      v       v
           +--------------+ +---------------+
           |:core:database| | :core:network |
           +--------------+ +---------------+
```

### 1.1 App Module (`:app`)

* **Purpose**: Coordinates top-level navigation, application setup (`FootKickApplication`),
  Firebase/crashlytics initialization, and builds the global dependency injection graph.
* **Rules**: Must depend on all feature modules. No feature-specific UI logic should reside here
  except the shell app containers (e.g., `MainActivity`, `NiaAppState`).

### 1.2 Feature Modules (`:feature:*`)

* **Modules**: `:feature:home`, `:feature:matches`, `:feature:league`, `:feature:teams`,
  `:feature:player`, `:feature:news`, `:feature:video`, `:feature:favorites`, `:feature:more`.
* **Rules**:
    - Feature modules must remain isolated. Under no circumstances should feature modules depend on
      each other.
    - ViewModels in feature modules must query **Domain Use Cases** (never Room database, network APIs, or repositories directly where a domain UseCase exists).
    - ViewModels act strictly as lean, auditable state holders and intent dispatchers exposing immutable `StateFlow<UiState>`, handling sealed `UiIntent` actions, and attaching `CoroutineExceptionHandler` for robust error logging.
    - All business logic (caching orchestration, data filtering, sorting, transformations, multi-repository coordination, formatting, ad interlacing) must be encapsulated in pure Kotlin domain `UseCase` interactors in `core:domain`.
    - All UI elements must rely on `:core:designsystem` for layouts, colors, and typography to maintain visual consistency.

### 1.3 Core Modules (`:core:*`)

* **`:core:model`**: Houses domain data classes (e.g., `FixtureDetail`, `AdUnit`, `SuggestedTeams`,
  `Standings`). It is a pure Kotlin module with zero dependencies on Android libraries or other
  project modules.
* **`:core:domain`**: Pure Kotlin module with strictly **ZERO** `android.*` imports. Defines Repository interfaces (`MatchRepository`, `FavoriteRepository`,
  `PollRepository`, `VideoRepository`) and UseCases (`MatchUseCase`, `SearchUseCase`, `TeamCompareUseCase`, `TeamUseCase`, `PlayerUseCase`, `LeagueUseCase`, `FavoriteUseCase`, `NewsUseCase`, `VideoUseCase`, `SettingsUseCase`, `CoreUseCase`). Coordinates complex business workflows that span multiple repositories. Device-specific attributes (locale, telephony) must be queried via repository/provider abstractions.
* **`:core:data`**: Implements repositories (e.g., `MatchRepositoryImp`). Handles caching logic
  (e.g. `ConcurrentHashMap` caches with specific TTL rules) and coordinates database/network
  synchronization.
* **`:core:database`**: Room database, entities, and DAOs (`FootKickDatabase`, `AdUnitDao`). Handles
  persistence of configurations, ad units, and favorites. Presentation layers must never directly inject Room database classes.
* **`:core:network`**: Retrofit REST endpoints (`RetrofitNiaNetwork`), JSON serialization
  (`kotlinx.serialization`), interop with remote config, and API interceptors.
* **`:core:datastore`**: Lightweight settings preferences storing sync timestamps, current locale,
  and app configs.
* **`:core:ui` / `:core:designsystem`**: Theme configurations, shared Compose elements, custom
  components, typography definitions, and icon packs.
* **`:core:analytics`**: Interfaces (`AnalyticsHelper`) and custom analytics models to track client
  behavior.

---

## 2. Unidirectional Data Flow (UDF) & MVI State Management

All user interfaces must follow a strictly unidirectional data flow with clean MVI intent dispatching:

1. **User Action / Intent**: The UI dispatches user actions by emitting a sealed `UiIntent` (e.g. `MatchUiIntent.SelectDate(date)`, `SearchUiIntent.QueryChanged(query)`, `onIntent(intent)`) or calling lean ViewModel dispatch methods.
2. **Lean ViewModel**: The ViewModel catches errors with a `CoroutineExceptionHandler`, dispatches work to the appropriate `UseCase`, and maps domain results to presentation states.
3. **Business Logic in UseCase**: Pure domain `UseCase` interactors execute business rules (filtering, sorting, calculating tabs, interlacing ads, data validation) and return `Flow<Result<T>>` or domain entities.
4. **State Observance**: The Compose UI screens collect the `StateFlow<UiState>` safely via `collectAsStateWithLifecycle()` and reconstruct layouts.

### 2.1 UI State & Intent Models

Always represent screen states using typed sealed interfaces/classes to enforce compile-time
exhaustive checks:

```kotlin
sealed interface MatchesUiState {
    data object Loading : MatchesUiState
    data class Success(val fixtures: List<ListItem>) : MatchesUiState
    data class Error(val throwable: Throwable) : MatchesUiState
}

sealed interface MatchUiIntent {
    data class DateSelected(val date: String) : MatchUiIntent
    data class CalendarSelected(val date: String) : MatchUiIntent
    data class TabSelected(val tab: String) : MatchUiIntent
    data object Refresh : MatchUiIntent
}
```

### 2.2 Event Collection Patterns

- Use **`collectAsStateWithLifecycle()`** to prevent resource leaks when the screen is in the
  background:

```kotlin
@Composable
fun MatchesScreenRoute(
    viewModel: MatchesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    when (val state = uiState) {
        is MatchesUiState.Loading -> CircularProgressIndicator()
        is MatchesUiState.Success -> FixtureList(state.fixtures)
        is MatchesUiState.Error -> ErrorPlaceholder(state.throwable.message)
    }
}
```

---

## 3. Data Flow Mapping & Conversions

To maintain strict boundaries between database, network, and domain models, you must implement
mapping extensions:

* **Network Payloads (`com.football.network.*`)** represent raw API contracts.
* **Database Entities (`com.football.score.database.model.*`)** represent Room tables.
* **Domain Models (`com.football.model.*`)** represent clean, UI-friendly configurations.

### 3.1 Mapping Rule

Never leak network payloads or database entities into the UI layer or ViewModels. Map them in the
repository implementation:

```kotlin
// In MatchRepositoryImp.kt
override suspend fun getHomeAdUnit(): Flow<AdUnit?> {
    return footKickDatabase.adUnitDao().getAdUnitById(PreferencesKeys.HOME_AD_UNIT)
        .map { dbEntity -> dbEntity?.toDomain() }
}

// Map extensions
private fun DbAdUnit.toDomain() = AdUnit(
    adUnit = adUnit,
    key = key,
    adType = adType,
    refreshRate = refreshRate,
    secondaryValue = secondaryValue,
    mediators = mediators?.map { m ->
        com.football.model.AdMediator(
            id = m.id,
            unitId = m.unit_id,
            role = m.role,
            priority = m.priority,
            isBidding = m.is_bidding
        )
    } ?: emptyList()
)
```

---

## 4. Dependency Injection (Hilt) Guidelines

### 4.1 Convention Modules

- Define DI configurations within `di` sub-folders inside the module package structure (e.g.
  `com.football.data.di.DataModule`).
- Prefer `@Binds` over `@Provides` when binding interface-to-implementation declarations for optimal
  compile-time footprint:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    abstract fun bindsMatchRepository(
        impl: MatchRepositoryImp
    ): MatchRepository
}
```

### 4.2 Entry Points inside Background Workers

Since Android `WorkManager` workers and AppWidgets are instantiated by the OS, they cannot directly
leverage `@AndroidEntryPoint` constructor injection. Instead, use custom EntryPoints to query Hilt:

1. **Defining the EntryPoint** (`com.football.data.di.MyEntryPoint`):

```kotlin
@EntryPoint
@InstallIn(SingletonComponent::class)
interface MyEntryPoint {
    fun provideDataStore(): DataStoreRepository
    fun provideFireStore(): FireStoreRepository
    fun provideDataBase(): FootKickDatabase
    fun provideNiaNetworkDataSource(): NiaNetworkDataSource
    fun provideMatchRepository(): MatchRepository
    fun provideMatchUseCase(): MatchUseCase
    fun favoriteRepository(): FavoriteRepository
    fun provideJson(): Json
}
```

2. **Resolving the EntryPoint inside Workers** (e.g. `RemoteConfigWorker`):

```kotlin
class RemoteConfigWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val myEntryPoint by lazy {
        EntryPointAccessors.fromApplication(
            applicationContext, 
            MyEntryPoint::class.java
        )
    }

    override suspend fun doWork(): Result {
        val dataStore = myEntryPoint.provideDataStore()
        val json = myEntryPoint.provideJson()
        // Perform background work
        return Result.success()
    }
}
```

---

## 5. Coroutines & Flows Multi-Threading Standards

- **Dispatcher Injection**: Avoid using `Dispatchers.IO` or `Dispatchers.Default` directly. Inject
  named dispatchers using Hilt qualifiers:
    - `@Dispatcher(NiaDispatchers.IO)`: For database accesses, file writing, or Retrofit requests.
    - `@Dispatcher(NiaDispatchers.Default)`: For resource-heavy operations (e.g., parsing
      configurations).
- **Suspending Contracts**: Repository methods that query blocking systems must use
  `withContext(dispatcher)` inside their scope to ensure they are thread-safe and safe to call from
  the Main thread.
