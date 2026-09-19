---
name: footkick-testing
description: Guides writing and verifying Unit, Integration, and Instrumented (Screenshot) tests in the FootKick Android app.
---

# FootKick Testing Guidelines

This document provides extensive guidelines, code templates, and testing rules for local unit tests,
Room database integration tests, ViewModel flow assertions, and Roborazzi screenshot verification.
Use these rules to design, write, and verify tests.

---

## 1. Unit Testing with Fakes (Mock-free Pattern)

FootKick relies on **manual Test Fakes** rather than framework-generated mocks. This ensures robust
type checking and prevents tests from failing when interface designs evolve.

### 1.1 Complete Fake Repository Example

```kotlin
class FakeMatchRepository : MatchRepository {

    // Internal state mock-storage
    private val fixturesMap = mutableMapOf<FixtureQuery, Fixtures>()
    private val adUnitsFlow = MutableStateFlow<AdUnit?>(null)

    // Helper functions to configure the fake state in tests
    fun setFixtures(query: FixtureQuery, fixtures: Fixtures) {
        fixturesMap[query] = fixtures
    }

    fun emitAdUnit(adUnit: AdUnit?) {
        adUnitsFlow.value = adUnit
    }

    // Repository Overrides
    override suspend fun getFixtures(query: FixtureQuery): Fixtures {
        return fixturesMap[query] ?: throw NoSuchElementException("No fixtures configured")
    }

    override suspend fun getHomeAdUnit(): Flow<AdUnit?> = adUnitsFlow

    override suspend fun syncAdUnits() {
        // Stub implementation for sync operations
    }

    // Stub other required methods with default behaviors
    override suspend fun getFixtureDetail(query: FixtureQuery): FixtureDetail = FixtureDetail(emptyList())
    override suspend fun getWidgetDetail(query: FixtureQuery): FixtureDetail = FixtureDetail(emptyList())
    override suspend fun getPredictions(id: String) = ""
    override suspend fun getHeadToHead(query: H2HQuery) = ""
    override suspend fun getH2hUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getListingAdUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getDetailAdUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getRewardedAdUnit(): Flow<AdUnit?> = flowOf(null)
    override suspend fun getOdds(query: OddsQuery) = ""
    override suspend fun getOddsLive(query: OddsQuery) = ""
    override suspend fun getInjuries(query: FixtureQuery) = ""
    override suspend fun saveFallbackAdUnits(adUnits: List<AdUnitsItem>) {}
}
```

---

## 2. Testing ViewModels & Flows (Turbine)

Testing ViewModels requires managing asynchronous coroutine dispatchers and asserting exposed flow
emissions.

### 2.1 Standard Main Dispatcher Rule

Add this JUnit Rule to redirect `Dispatchers.Main` to a testing scope:

```kotlin
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestRule {
    override fun apply(base: Statement, description: Description): Statement = object : Statement() {
        override fun evaluate() {
            Dispatchers.setMain(testDispatcher)
            try {
                base.evaluate()
            } finally {
                Dispatchers.resetMain()
            }
        }
    }
}
```

### 2.2 ViewModel Test Implementation

```kotlin
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val fakeMatchRepository = FakeMatchRepository()
    private val fakeAnalyticsHelper = TestAnalyticsHelper() // Manual Fake

    private lateinit var viewModel: NiaAppViewModel

    @Before
    fun setup() {
        viewModel = NiaAppViewModel(
            analyticsHelper = fakeAnalyticsHelper,
            matchRepository = fakeMatchRepository
        )
    }

    @Test
    fun getHomeAdUnit_emitsCorrectData() = runTest {
        val expectedAdUnit = AdUnit(adUnit = "ca-app-pub-test", key = "home")
        fakeMatchRepository.emitAdUnit(expectedAdUnit)

        viewModel.getHomeAdUnit().test {
            // Assert that the first emitted ad unit matches our fake
            assertThat(awaitItem()).isEqualTo(expectedAdUnit)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
```

---

## 3. Database Testing (Room Integration)

Write unit tests for custom SQL Queries and DAO transactions under `src/test` using an in-memory
database to prevent test run crosstalk:

```kotlin
@RunWith(RobolectricTestRunner::class) // Light-weight simulation of Android components
class AdUnitDaoTest {

    private lateinit var database: FootKickDatabase
    private lateinit var adUnitDao: AdUnitDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, FootKickDatabase::class.java)
            .allowMainThreadQueries() // Allowed strictly for unit tests
            .build()
        adUnitDao = database.adUnitDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun writeAndReadAdUnit() = runTest {
        val adUnit = DbAdUnit(key = "test_key", adUnit = "ca-test-id", refreshRate = 30)
        adUnitDao.insertAdUnit(adUnit)

        val resultFlow = adUnitDao.getAdUnitById("test_key")
        resultFlow.test {
            assertThat(awaitItem()?.adUnit).isEqualTo("ca-test-id")
            cancelAndIgnoreRemainingEvents()
        }
    }
}
```

---

## 4. Screenshot Snapshot Testing (Roborazzi)

Roborazzi provides screenshot verification using host graphics processing tools:

* **Prerequisites**: Use `@GraphicsMode(GraphicsMode.Mode.NATIVE)` to render complex UI elements
  (text, fonts, curves) on the host environment.
* **Storage Location**: Screen captures are saved under the module's corresponding verification
  directories (e.g. `screenshots/`).

### 4.1 Sample Screen Snapshot Test

```kotlin
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OnboardingScreenScreenshotTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun onboarding_initialState() {
        composeTestRule.setContent {
            OnboardingScreen(
                uiState = OnboardingUiState.Success,
                onDismiss = {}
            )
        }
        
        // Capture component area and record to disk
        composeTestRule.onNodeWithTag("OnboardingContainer").captureToRoboImage()
    }
}
```

### 4.2 Recording and Asserting Snapshot Changes

1. **Record new baselines**: Execute when a UI change is deliberate:
   ```bash
   ./gradlew recordRoborazziDebug
   ```
2. **Verify layouts**: Execute to test local layouts against baseline screenshots:
   ```bash
   ./gradlew compareRoborazziDebug
   ```
