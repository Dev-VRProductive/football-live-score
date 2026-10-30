package com.football.score.benchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val PACKAGE_NAME = "com.football.score.app"
private const val TIMEOUT_MS = 10_000L

/**
 * Captures FootKick's baseline profile, so ART compiles these code paths at install time instead
 * of interpreting and JIT-ing them on each user's first runs.
 *
 * Generate with an emulator or device attached (Android 13+ needs no root):
 *   ANDROID_SERIAL=emulator-5554 ./gradlew :app:generateProdReleaseBaselineProfile
 * The results land in app/src/prodRelease/generated/baselineProfiles/ (baseline-prof.txt and
 * startup-prof.txt). Commit both, and regenerate before releases that change startup or the
 * Matches, match detail or tab screens.
 *
 * Every step fails the run when its screen doesn't appear, rather than skipping ahead: a skipped
 * step would still "pass" while quietly leaving that screen out of the profile.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    /**
     * Cold start up to the Matches list. Also written to the startup profile, which R8 uses to
     * place these classes first in the primary dex file, so keep it to startup only.
     */
    @Test
    fun startup() = baselineProfileRule.collect(
        packageName = PACKAGE_NAME,
        includeInStartupProfile = true,
    ) {
        startToMatches()
    }

    /**
     * What nearly every session does after startup: scroll the match list, open a match (where
     * goal alerts and shared links land) and visit each bottom tab.
     */
    @Test
    fun journeys() = baselineProfileRule.collect(packageName = PACKAGE_NAME) {
        startToMatches()
        scrollMatchList()
        openFirstMatch()
        visitBottomTabs()
    }
}

private fun MacrobenchmarkScope.startToMatches() {
    // The notification permission prompt would otherwise sit on top of every screen
    device.executeShellCommand("pm grant $PACKAGE_NAME android.permission.POST_NOTIFICATIONS")
    pressHome()
    startActivityAndWait()
    // Only a fresh install shows the welcome flow; later iterations open straight on Matches
    device.wait(Until.findObject(By.text("Let's go")), 3_000)?.click()
    device.wait(Until.findObject(By.text("Skip")), 3_000)?.click()
    device.waitFor(By.res("match_row"), "a match on the Matches screen")
}

private fun MacrobenchmarkScope.scrollMatchList() {
    val list = device.waitFor(By.res("match_list"), "the match list")
    // Keeps the flings clear of the system gesture areas at the screen edges
    list.setGestureMargin(device.displayWidth / 5)
    repeat(3) {
        list.fling(Direction.DOWN)
        device.waitForIdle()
    }
    list.fling(Direction.UP)
    device.waitForIdle()
}

private fun MacrobenchmarkScope.openFirstMatch() {
    device.waitFor(By.res("match_row"), "a match to open").click()
    if (!device.wait(Until.gone(By.res("match_list")), TIMEOUT_MS)) {
        error("The match screen didn't open; the profile would miss match details")
    }
    // Which tabs a match has depends on its status, so swipe through the first few instead of
    // tapping them by name
    val y = device.displayHeight * 2 / 3
    repeat(2) {
        device.swipe(device.displayWidth * 4 / 5, y, device.displayWidth / 5, y, 20)
        device.waitForIdle()
    }
    device.pressBack()
    // An interstitial ad can open over the match screen; the first back only closes it
    if (!device.wait(Until.hasObject(By.res("match_list")), 5_000)) device.pressBack()
    device.waitFor(By.res("match_list"), "the Matches screen after leaving the match")
}

private fun MacrobenchmarkScope.visitBottomTabs() {
    listOf("News", "Leagues", "Favorites", "More", "Matches").forEach { tab ->
        // Looked up right before the click: Compose can recompose the bar between a lookup
        // and a click, which would leave an earlier handle stale. Material 3 hides the icon's
        // description behind the label, so match the label, lowest on screen in case a
        // heading above uses the same word.
        device.waitFor(By.text(tab), "the $tab tab")
        device.findObjects(By.text(tab)).maxBy { it.visibleBounds.bottom }.click()
        device.waitForIdle()
    }
}

private fun UiDevice.waitFor(selector: BySelector, what: String): UiObject2 =
    wait(Until.findObject(selector), TIMEOUT_MS)
        ?: error("Timed out waiting for $what; the profile would miss everything after this step")
