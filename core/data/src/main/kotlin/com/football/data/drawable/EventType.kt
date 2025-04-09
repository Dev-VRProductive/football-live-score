package com.football.data.drawable

import androidx.annotation.DrawableRes
import com.football.common.R

enum class EventType(val eventType: String, val detail: String, @DrawableRes val drawable: Int) {
    GOAL("Goal", "Normal Goal", R.drawable.goal),
    OWN_GOAL("Goal", "Own Goal", R.drawable.goal),
    MISSED_PENALTY("Goal", "Missed Penalty", R.drawable.goal),
    PENALTY("Goal", "Penalty", R.drawable.goal),
    RED_CARD("Card", "Red Card", R.drawable.baseline_red_card),
    YELLOW_CARD("Card", "Yellow Card", R.drawable.baseline_yellow_card),
    SUBSTITUTION("subst", "Subst", R.drawable.ic_transfer)

}

fun String?.handleEvent(): Int {
    return when (this) {
        EventType.GOAL.eventType, EventType.OWN_GOAL.eventType, EventType.MISSED_PENALTY.eventType, EventType.PENALTY.eventType -> EventType.GOAL.drawable
        EventType.RED_CARD.eventType -> EventType.RED_CARD.drawable
        EventType.YELLOW_CARD.eventType -> EventType.YELLOW_CARD.drawable
        EventType.SUBSTITUTION.eventType -> EventType.SUBSTITUTION.drawable
        else -> {
            EventType.GOAL.drawable
        }
    }
}

fun String?.handleTitle(): String {
    return when (this) {
        EventType.GOAL.eventType, EventType.OWN_GOAL.eventType, EventType.MISSED_PENALTY.eventType, EventType.PENALTY.eventType -> EventType.GOAL.eventType
        EventType.RED_CARD.eventType -> EventType.RED_CARD.detail
        EventType.YELLOW_CARD.eventType -> EventType.YELLOW_CARD.detail
        EventType.SUBSTITUTION.eventType -> EventType.SUBSTITUTION.detail
        else -> {
            EventType.GOAL.eventType
        }
    }
}