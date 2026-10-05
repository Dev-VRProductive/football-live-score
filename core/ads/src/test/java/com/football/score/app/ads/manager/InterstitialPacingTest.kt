package com.football.score.app.ads.manager

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.TimeUnit

class InterstitialPacingTest {

    @Test
    fun `missing or empty config uses defaults`() {
        assertEquals(InterstitialPacing.DEFAULT, InterstitialPacing.parse(null))
        assertEquals(InterstitialPacing.DEFAULT, InterstitialPacing.parse(""))
    }

    @Test
    fun `named keys override each value`() {
        val pacing = InterstitialPacing.parse("grace_hours=12, interval_min=3, every=6")

        assertEquals(TimeUnit.HOURS.toMillis(12), pacing.newUserGraceMs)
        assertEquals(TimeUnit.MINUTES.toMillis(3), pacing.minIntervalMs)
        assertEquals(6, pacing.navigationsBetweenAds)
    }

    @Test
    fun `a value written for another purpose is ignored`() {
        assertEquals(InterstitialPacing.DEFAULT, InterstitialPacing.parse("2,4,8"))
    }

    @Test
    fun `missing or invalid keys fall back to defaults individually`() {
        val pacing = InterstitialPacing.parse("every=2,interval_min=x,unknown=9")

        assertEquals(InterstitialPacing.DEFAULT.newUserGraceMs, pacing.newUserGraceMs)
        assertEquals(InterstitialPacing.DEFAULT.minIntervalMs, pacing.minIntervalMs)
        assertEquals(2, pacing.navigationsBetweenAds)
    }

    @Test
    fun `zero disables grace and interval but never the navigation threshold`() {
        val pacing = InterstitialPacing.parse("grace_hours=0,interval_min=0,every=0")

        assertEquals(0L, pacing.newUserGraceMs)
        assertEquals(0L, pacing.minIntervalMs)
        assertEquals(1, pacing.navigationsBetweenAds)
    }
}
