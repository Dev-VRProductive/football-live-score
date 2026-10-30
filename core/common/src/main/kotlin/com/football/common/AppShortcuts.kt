package com.football.common

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Launcher shortcuts (long press on the app icon): Live matches, Search, Favourites, News.
 * They open `format11://shortcut/<name>`; the Live one also asks the Matches list to switch
 * Live on, which it does through [liveRequested] since that list lives in another module.
 */
object AppShortcuts {
    const val HOST = "shortcut"
    const val LIVE = "live"
    const val SEARCH = "search"
    const val FAVORITES = "favorites"
    const val NEWS = "news"

    private val _liveRequested = MutableStateFlow(false)
    val liveRequested: StateFlow<Boolean> = _liveRequested.asStateFlow()

    fun requestLive() { _liveRequested.value = true }
    fun consumeLive() { _liveRequested.value = false }
}
