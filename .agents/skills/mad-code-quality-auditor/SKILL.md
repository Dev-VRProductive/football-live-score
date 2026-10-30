---
name: mad-code-quality-auditor
description: Automated Google Modern Android Development (MAD) code auditor, Clean Architecture validator, and MVI/UDF enforcement tool for FootKick.
---

# MAD Code Quality & Clean Architecture Auditor

This skill enforces Google's latest **Modern Android Development (MAD)** standards, **Clean Architecture**, and **MVI / UDF** state patterns across all feature modules and core layers in FootKick (`com.football.score.app`).

Run this protocol before committing code, reviewing pull requests, or generating new features.

---

## 1. Architectural Guardrails & Enforcement Matrix

| Layer | Standard | Violation Check | Automated Script / Rule |
|---|---|---|---|
| **Domain** | Pure Kotlin JVM | Zero `android.*`, `retrofit`, or `compose` dependencies | `grep -rn "import android\." core/domain/src/main/` |
| **Domain** | Use Cases Only | No `PagingSource` or direct network/database orchestration inside UseCases | PagingSources belong in `core:data` |
| **Data** | Single Source of Truth | Repositories manage cache & offline-first strategies, mapping entities via extension functions | `toDomain()`, `toEntity()` |
| **DI** | Hilt + KSP | Strict KSP usage. No deprecated KAPT. Constructor injection with proper scoping | Verify `build.gradle.kts` uses `ksp` |
| **Presentation** | MVI / UDF | Single immutable `StateFlow<UiState>` + sealed `UiIntent` / `UiAction` | No scattered individual `MutableStateFlow`s |
| **Presentation** | No Event Channels | One-off UI events modeled inside `UiState` (e.g. `userMessage: String? = null`) | Zero `Channel<UiEvent>` or `SharedFlow<UiEvent>` |
| **Presentation** | Decoupled Views | Leaf and reusable composables MUST NOT accept ViewModels | Pass state models and lambda callbacks only |
| **Presentation** | Zero Context in VM | ViewModels must NEVER hold or receive `Context`, `Activity`, or Composable states | Context-bound operations belong in UI / Coordinators |
| **Compose** | Lifecycle Collection | `collectAsStateWithLifecycle()` mandatory everywhere | Zero raw `collectAsState()` in UI |
| **Compose** | Lazy Stability | Every `items(...)` call in `LazyColumn`/`LazyRow` MUST have `key` and `contentType` | Prevents recomposition churn & enables view recycling |
| **Compose** | Paging Stability | Paging flows in UI must be cached in ViewModel or wrapped with `remember(key) { ... }` | Calling `.getMatches()` directly in Composable is prohibited |
| **Navigation** | Navigation 3 | Type-safe `@Serializable` destination keys implementing `NavKey` | No string-based URLs or untyped bundles |

---

## 2. Automated Diagnostic Script

Run this verification suite from the project root to audit the entire codebase:

```bash
#!/usr/bin/env bash
set -e

echo "=== 1. Checking Domain Layer Purity ==="
DOMAIN_ANDROID_IMPORTS=$(grep -rn "import android\." core/domain/src/main/ || true)
if [ -n "$DOMAIN_ANDROID_IMPORTS" ]; then
    echo "❌ Domain layer contains forbidden android.* imports:"
    echo "$DOMAIN_ANDROID_IMPORTS"
    exit 1
else
    echo "✅ Domain layer is pure Kotlin (zero android.* imports)."
fi

echo "=== 2. Checking for Raw collectAsState() ==="
RAW_COLLECT=$(grep -rn "\.collectAsState(" feature/ core/ui/ || true)
if [ -n "$RAW_COLLECT" ]; then
    echo "❌ Found raw collectAsState(). Replace with collectAsStateWithLifecycle():"
    echo "$RAW_COLLECT"
    exit 1
else
    echo "✅ All Compose state collections use collectAsStateWithLifecycle()."
fi

echo "=== 3. Checking for ViewModel Injection in Leaf Items ==="
LEAF_VM_INJECTIONS=$(grep -rn "ViewModel = hiltViewModel()" feature/*/src/main/java/**/*Item*.kt || true)
if [ -n "$LEAF_VM_INJECTIONS" ]; then
    echo "⚠️ Warning: Found potential ViewModel injections in item/leaf views:"
    echo "$LEAF_VM_INJECTIONS"
else
    echo "✅ No ViewModels injected into item/leaf composables."
fi

echo "=== 4. Checking for Legacy SharedPreferences ==="
SHARED_PREFS=$(grep -rn "SharedPreferences" core/ feature/ app/ || true)
if [ -n "$SHARED_PREFS" ]; then
    echo "❌ Legacy SharedPreferences found. Migrate to Jetpack DataStore:"
    echo "$SHARED_PREFS"
    exit 1
else
    echo "✅ Codebase is 100% Jetpack DataStore."
fi
```

---

## 3. Production Architecture Pattern Reference

### 3.1 MVI Unidirectional Data Flow Blueprint
```kotlin
// 1. Navigation 3 Destination Key
@Serializable
sealed interface Screen : NavKey {
    @Serializable data object FixturesList : Screen
    @Serializable data class MatchDetails(val fixtureId: String) : Screen
}

// 2. Single Immutable UI State
sealed interface FixturesUiState {
    data object Loading : FixturesUiState
    data class Success(
        val pagingData: Flow<PagingData<ListItem>>,
        val selectedLeagueId: String? = null,
        val userMessage: String? = null
    ) : FixturesUiState
    data class Error(val message: String) : FixturesUiState
}

// 3. Sealed UI Intent
sealed interface FixturesUiIntent {
    data class SelectLeague(val leagueId: String) : FixturesUiIntent
    data object Refresh : FixturesUiIntent
    data object MessageShown : FixturesUiIntent
}

// 4. Lean MVI ViewModel
@HiltViewModel
class FixturesMviViewModel @Inject constructor(
    private val getPaginatedFixturesUseCase: GetPaginatedFixturesUseCase,
    private val analyticsHelper: AnalyticsHelper,
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "Unhandled exception in ViewModel")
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

### 3.2 Decoupled Route & Stateless Screen Blueprint
```kotlin
// Top-Level Route (State Holder)
@Composable
fun FixturesRoute(
    viewModel: FixturesMviViewModel = hiltViewModel(),
    onNavigateToDetails: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FixturesScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onFixtureClick = onNavigateToDetails
    )
}

// Pure Stateless Screen
@Composable
fun FixturesScreen(
    uiState: FixturesUiState,
    onIntent: (FixturesUiIntent) -> Unit,
    onFixtureClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Renders purely based on uiState and dispatches via onIntent
}
```
