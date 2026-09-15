package com.football.score.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Captures a baseline profile covering app startup plus a tour of the app's top-level
 * destinations, so ART can pre-compile those code paths ahead of time on user devices
 * instead of interpreting/JIT-ing them cold on every user's first run.
 *
 * Run via Android Studio's "Generate Baseline Profile" gutter action, or
 * `./gradlew :benchmark:prodBenchmarkConnectedCheck`, with a device/emulator attached.
 * The result is written back into app/src/prodRelease/generated/baselineProfiles/.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generate() = baselineProfileRule.collect(
        packageName = "com.football.score.app",
    ) {
        pressHome()
        startActivityAndWait()

        // Fresh installs land on the welcome/onboarding flow; skip it if present so every
        // run reaches the same steady-state Matches screen the rest of the profile covers.
        try {
            device.wait(Until.findObject(By.text("Let's go")), 5_000)?.click()
            device.wait(Until.findObject(By.text("Skip")), 5_000)?.click()
        } catch (_: Exception) {
            // Already past onboarding (e.g. app data wasn't wiped this run) — continue.
        }

        // Wait for the bottom navigation (and so the Matches screen behind it) to be up.
        device.wait(Until.hasObject(By.text("Leagues")), 5_000)

        // Tour every top-level destination — this is the app's steady-state navigation
        // graph, exercised on essentially every session regardless of what a user is
        // there for, making it the highest-value code path to pre-compile.
        //
        // Re-finding the node right before each click (rather than reusing a handle
        // captured earlier) avoids StaleObjectException: Compose can recompose the nav
        // bar between when a node is found and when it's clicked, invalidating any
        // handle obtained earlier. A per-destination try/catch means one flaky click
        // still lets the rest of the tour — and the profile — go through.
        listOf("Leagues", "Videos", "Favorites", "Settings", "Matches").forEach { destination ->
            try {
                device.wait(Until.findObject(By.text(destination)), 5_000)?.click()
                device.waitForIdle()
            } catch (_: Exception) {
                // Skip this destination; the rest of the tour still adds value.
            }
        }
    }
}
