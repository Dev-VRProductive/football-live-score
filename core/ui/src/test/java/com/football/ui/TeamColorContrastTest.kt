package com.football.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TeamColorContrastTest {
    private val darkCard = Color(0xFF1E1F22)
    private val lightCard = Color(0xFFFFFFFF)

    @Test
    fun `pills in light team colours get black text, dark ones white`() {
        assertEquals(Color.Black, Color(0xFFFFEB3B).readableTextColor()) // yellow
        assertEquals(Color.Black, Color.White.readableTextColor())
        assertEquals(Color.Black, Color(0xFF8BC34A).readableTextColor()) // light green
        assertEquals(Color.White, Color(0xFF1E3A8A).readableTextColor()) // navy
        assertEquals(Color.White, Color(0xFFD82617).readableTextColor()) // red
        assertEquals(Color.White, Color.Black.readableTextColor())
    }

    @Test
    fun `team colours that already show on the card are left alone`() {
        assertEquals(Color(0xFFFFEB3B), Color(0xFFFFEB3B).visibleOn(darkCard))
        assertEquals(Color(0xFFD82617), Color(0xFFD82617).visibleOn(darkCard))
        assertEquals(Color(0xFF1E3A8A), Color(0xFF1E3A8A).visibleOn(lightCard))
    }

    @Test
    fun `a black crest on a dark card, or a white one on a light card, is moved until it shows`() {
        val onDark = Color.Black.visibleOn(darkCard)
        assertTrue("lifted towards white, was ${onDark.luminance()}", onDark.luminance() > darkCard.luminance() * 2)
        val onLight = Color.White.visibleOn(lightCard)
        assertTrue("pushed towards black, was ${onLight.luminance()}", onLight.luminance() < 0.5f)
    }
}
