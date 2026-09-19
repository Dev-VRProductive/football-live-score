---
name: footkick-architecture
description: Guides the architectural boundaries, dependency injection (Hilt), data flows (Flow, Coroutines), UI design system, and multi-module layout in FootKick.
---

# FootKick Architectural Boundary & Design System Guidelines

This document serves as the source of truth for architectural boundaries, modular layers, data
bindings, dependency injection conventions, and asynchronous streaming paradigms in the FootKick
codebase. Use this guide to review pull requests, design features, and implement changes.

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
    - ViewModels in feature modules must query either **Domain Use Cases** or **Repositories**
      (never databases or network APIs directly).
    - All UI elements must rely on `:core:designsystem` for layouts, colors, and typography to
      maintain visual consistency.

### 1.3 Core Modules (`:core:*`)

* **`:core:model`**: Houses domain data classes (e.g., `FixtureDetail`, `AdUnit`, `SuggestedTeams`,
  `Standings`). It is a pure Kotlin module with zero dependencies on Android libraries or other
  project modules.
* **`:core:domain`**: Defines Repository interfaces (`MatchRepository`, `FavoriteRepository`,
  `PollRepository`) and UseCases (`MatchUseCase`). Coordinates complex business workflows that span
  multiple repositories.
* **`:core:data`**: Implements repositories (e.g., `MatchRepositoryImp`). Handles caching logic
  (e.g. `ConcurrentHashMap` caches with specific TTL rules) and coordinates database/network
  synchronization.
* **`:core:database`**: Room database, entities, and DAOs (`FootKickDatabase`, `AdUnitDao`). Handles
  persistence of configurations, ad units, and favorites.
* **`:core:network`**: Retrofit REST endpoints (`RetrofitNiaNetwork`), JSON serialization
  (`kotlinx.serialization`), interop with remote config, and API interceptors.
* **`:core:datastore`**: Lightweight settings preferences storing sync timestamps, current locale,
  and app configs.
* **`:core:ui` / `:core:designsystem`**: Theme configurations, shared Compose elements, custom
  components, typography definitions, and icon packs.
* **`:core:analytics`**: Interfaces (`AnalyticsHelper`) and custom analytics models to track client
  behavior.

---

## 2. Unidirectional Data Flow (UDF) & State Management

All user interfaces must follow a strictly unidirectional data flow:

1. **User Action / Event**: The UI dispatches user actions (e.g., `logEventForSearchAction()`,
   `fetchFixtures(query)`) by calling methods on the ViewModel.
2. **State Mutation**: The ViewModel processes the action on a background thread, updates private
   mutable state properties, and exposes a read-only StateFlow.
3. **State Observance**: The Compose UI screens collect the StateFlow safely and reconstruct
   layouts.

### 2.1 UI State Models

Always represent screen states using typed sealed interfaces/classes to enforce compile-time
exhaustive checks:

```kotlin
sealed interface MatchesUiState {
    object Loading : MatchesUiState
    data class Success(val fixtures: Fixtures) : MatchesUiState
    data class Error(val throwable: Throwable) : MatchesUiState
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
