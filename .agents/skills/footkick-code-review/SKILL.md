---
name: footkick-code-review
description: Focuses on code quality, formatting, lint rules (Detekt, Ktlint, Android Lint), and code review checklists for FootKick.
---

# FootKick Code Review & Styling Guidelines

This guide details code review checklists, formatting expectations, Jetpack Compose performance
standards, and common anti-patterns to check in the FootKick project. Use these definitions to
review or write code.

---

## 1. Code Review Workflow & Automation Checklist

Every codebase modification must undergo verification against standard check pipelines:

```
  Local Dev:  ktlintFormat -> detekt -> local build
                               |
  CI Pipeline: androidLint -> ktlintCheck -> detekt -> testRun
```

### 1.1 Automated Commands

* Run Ktlint formatting before committing changes:
  ```bash
  ./gradlew ktlintFormat
  ```
* Run detekt static analysis:
  ```bash
  ./gradlew detekt
  ```
* Warnings are treated as compilation errors on CI. Overrides are specified in the root `lint.xml`
  (such as suppressing `Deprecated` and `UnusedResources` warnings).

---

## 2. Kotlin Programming Checklist

### 2.1 Standard Idioms & Scope Functions

* **Scope Function Selection**:
    - Use `let` primarily for null-safe checks on nullable types. Avoid deeply nested `let` blocks.
    - Use `apply` for object initialization (e.g., config setup, building intents).
    - Use `also` for side effects (e.g., logging, adding items to cache) that do not alter the main
      object.
    - Use `with` or `run` for performing multiple actions on a non-nullable receiver object.
* **Property Backing**: Expose read-only properties to observers while maintaining mutable variables
  privately inside classes:
  ```kotlin
  private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
  val uiState: StateFlow<UiState> = _uiState.asStateFlow()
  ```
* **Validation Assertions**: Validate inputs or state assumptions early inside functions using:
    - `require(condition) { "Error message" }` (throws `IllegalArgumentException`).
    - `check(condition) { "Error message" }` (throws `IllegalStateException`).
* **Unsafe Assertions**: Never use double-bang (`!!`) operator. Replace it with default value logic
  or explicit conditional assertions.

---

## 3. Jetpack Compose Performance Checklist

Since FootKick displays real-time score updates and statistics, maximizing Compose rendering
performance is essential to prevent frame skipping.

### 3.1 Recomposition & Parameter Stability

* **Collection Instability**: Standard Java collections (like `List<T>`) are considered **unstable**
  by Compose because they can be mutated. Passing an unstable collection to a Composable forces
  recomposition.
    * **Solution**: Wrap lists in a `@Stable` class or use KotlinX Immutable Collections:
      ```kotlin
      @Stable
      data class FixtureListWrapper(val fixtures: List<FixtureItem>)
      ```
* **Lambda Memoization**: Passing dynamic closures to child Composables can break memoization.
    * **Avoid**: `onSelect = { viewModel.selectItem(it) }`
    * **Prefer**: Passing method references directly: `onSelect = viewModel::selectItem`, or
      wrapping the lambda in a `remember` block.

### 3.2 Heavy Computations in Compose

* Do not perform sorting, filtering, or string concatenation directly inside Composable functions.
  Wrap them in a `remember` block keyed to the data:
  ```kotlin
  val sortedStandings = remember(standings) {
      standings.sortedByDescending { it.points }
  }
  ```

### 3.3 Compose Lifecycle & Listener Disposal

* If a Composable registers a receiver or starts a system callback, always use `DisposableEffect` to
  clean up when it exits recomposition:
  ```kotlin
  @Composable
  fun ConnectivityListener(context: Context) {
      val networkMonitor = remember { ConnectivityManagerNetworkMonitor(context) }
      
      DisposableEffect(context) {
          networkMonitor.startMonitoring()
          onDispose {
              networkMonitor.stopMonitoring()
          }
      }
  }
  ```

---

## 4. Resource Allocation & Leak Checkpoints

Check these specific anti-patterns during review:

* **Context Leaks**: ViewModels or repositories must never retain references to a `Context`,
  `Activity`, or `View`. If a Context is needed inside a class, inject the `@ApplicationContext`
  representation.
* **Coroutines Safety**: Ensure coroutines started in classes (such as database sync helpers) are
  bound to a scoped lifecycle. Verify they do not use `GlobalScope`.
* **String hardcoding**: Verify all visible labels on UI screens use resource lookups
  `stringResource(id = R.string.label)` rather than raw inline strings.
