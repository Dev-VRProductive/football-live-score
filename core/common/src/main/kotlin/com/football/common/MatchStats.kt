package com.football.common

import androidx.annotation.StringRes

enum class MatchStats(val key: String, @StringRes val displayResource: Int) {
    BALL_POSSESSION("Ball Possession", R.string.ball_possession),
    EXPECTED_GOALS("expected_goals", R.string.expected_goals_xg),
    SHOTS_ON_GOAL("Shots on Goal", R.string.shots_on_goal),
    SHOTS_OFF_GOAL("Shots off Goal", R.string.shots_off_goal),
    TOTAL_SHOTS("Total Shots", R.string.total_shots),
    BLOCKED_SHOTS("Blocked Shots", R.string.blocked_shots),
    SHOTS_INSIDEBOX("Shots insidebox", R.string.shots_inside),
    SHOTS_OUTSIDEBOX("Shots outsidebox", R.string.shots_outside),
    FOULS("Fouls", R.string.fouls),
    CORNER_KICKS("Corner Kicks", R.string.corner_kicks),
    OFFSIDES("Offsides", R.string.offsides),
    RED_CARDS("Red Cards", R.string.red_cards),
    YELLOW_CARDS("Yellow Cards", R.string.yellow_cards),
    GOALKEEPER_SAVES("Goalkeeper Saves", R.string.goalkeeper_saves),
    TOTAL_PASSES("Total passes", R.string.total_passes),
    PASSES_ACCURATE("Passes accurate", R.string.passes_accurate),
    PASSES_PERCENTAGE("Passes %", R.string.passes),
    GOALS_PREVENTED("goals_prevented", R.string.goal_prevented)
}