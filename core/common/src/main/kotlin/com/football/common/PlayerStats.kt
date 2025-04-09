package com.football.common

import androidx.annotation.StringRes

enum class PlayerStats(private val key: String, @StringRes val displayItem: Int) {
    TOP_SCORES("", R.string.top_scores),
    ASSISTS("", R.string.assists),
    GOAL_ASSISTS("", R.string.goal_assists),
    TOP_SAVES("", R.string.top_saves),
    TOP_PASSES("", R.string.top_passes),
    ACCURATE_PASSES("", R.string.accurate_passes),
    FOUL_COMMITED("", R.string.foul_committed),
    TOP_TACKLES("", R.string.top_tackles),
    TOP_DRIBBLES_SUCCESS("", R.string.top_dribbles_success),
    TOP_DUELS_WON("", R.string.top_duels_won),
    RED_CARDS("", R.string.red_cards),
    YELLOW_CARDS("", R.string.yellow_cards)
}