package com.football.data.drawable

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.football.common.R

enum class EventType(
    val eventType: String,
    val detail: String,
    @DrawableRes val drawable: Int,
    @StringRes val event: Int
) {
    GOAL("Goal", "Normal Goal", drawable = R.drawable.ic_app_header, event = R.string.goal),
    OWN_GOAL("Goal", "Own Goal", drawable = R.drawable.ic_app_header, event = R.string.goal),
    MISSED_PENALTY(
        "Goal",
        "Missed Penalty",
        drawable = R.drawable.ic_app_header,
        event = R.string.goal
    ),
    PENALTY("Goal", "Penalty", drawable = R.drawable.ic_app_header, event = R.string.goal),
    RED_CARD(
        "Card",
        "Red Card",
        drawable = R.drawable.baseline_red_card,
        event = R.string.red_card
    ),
    YELLOW_CARD(
        "Card",
        "Yellow Card",
        drawable = R.drawable.baseline_yellow_card,
        event = R.string.yellow_card
    ),
    SUBSTITUTION(
        "subst",
        "Subst",
        drawable = R.drawable.ic_transfer,
        event = R.string.substitution
    ),
    VAR("var", "VAR", drawable = R.drawable.baseline_yellow_card, event = R.string.`var`)

}

fun String.isGoal(): Boolean {
    return this == EventType.GOAL.eventType || this == EventType.OWN_GOAL.eventType || this == EventType.MISSED_PENALTY.eventType || this == EventType.PENALTY.eventType
}

fun String?.handleEvent(): Int {
    return when (this) {
        EventType.GOAL.eventType, EventType.OWN_GOAL.eventType, EventType.MISSED_PENALTY.eventType, EventType.PENALTY.eventType -> EventType.GOAL.drawable
        EventType.RED_CARD.eventType -> EventType.RED_CARD.drawable
        EventType.YELLOW_CARD.eventType -> EventType.YELLOW_CARD.drawable
        EventType.VAR.eventType -> EventType.VAR.drawable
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

fun String?.handleEventTitle(): Int {
    return when (this) {
        EventType.GOAL.eventType, EventType.OWN_GOAL.eventType, EventType.MISSED_PENALTY.eventType, EventType.PENALTY.eventType -> EventType.GOAL.event
        EventType.RED_CARD.eventType -> EventType.RED_CARD.event
        EventType.YELLOW_CARD.eventType -> EventType.YELLOW_CARD.event
        EventType.SUBSTITUTION.eventType -> EventType.SUBSTITUTION.event
        EventType.VAR.eventType -> EventType.VAR.event
        else -> {
            EventType.GOAL.event
        }
    }
}