package com.football.score.app.ads.util

import com.football.score.app.ads.BuildConfig

object AdConfig {
    /**
     * Global toggle for ad debug mode.
     * When true, test ad unit IDs are used for all networks.
     * Follows BuildConfig.DEBUG by default to match app state.
     */
    var isDebug: Boolean = BuildConfig.DEBUG
}
