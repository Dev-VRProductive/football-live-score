package com.football.common.extensions

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale
import java.util.TimeZone

class DateExtensionsTest {
    private val originalZone = TimeZone.getDefault()
    private val originalLocale = Locale.getDefault()

    @Before
    fun setUp() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"))
        Locale.setDefault(Locale.US)
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(originalZone)
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `UTC kickoff is shown in device time`() {
        assertEquals("06:30 PM", "2026-09-20T13:00:00+00:00".toTimeFormat())
    }

    @Test
    fun `kickoff already in device offset is unchanged`() {
        assertEquals("06:30 PM", "2026-09-20T18:30:00+05:30".toTimeFormat())
    }

    @Test
    fun `date follows the device day, not the UTC day`() {
        assertEquals("Mon, Sep 21, 2026", "2026-09-20T20:00:00+00:00".toDayDateFormatYear())
        assertEquals("21-Sep-2026", "2026-09-20T20:00:00+00:00".toDateFormat())
    }

    @Test
    fun `knockout labels use device time`() {
        assertEquals("Mon, 21 Sep", "2026-09-20T20:00:00+00:00".toKnockoutDisplayDate())
        assertEquals("1:30 am", "2026-09-20T20:00:00+00:00".toKnockoutDisplayTime())
    }

    @Test
    fun `string without offset is read as device time`() {
        assertEquals("01:00 PM", "2026-09-20T13:00:00".toTimeFormat())
    }

    @Test
    fun `unparseable input gives empty string`() {
        assertEquals("", "not a date".toTimeFormat())
        assertEquals("", "".toDayDateFormatYear())
    }
}
