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
    GOAL("Goal", "Normal Goal", drawable = R.drawable.goal_event, event = R.string.goal),
    OWN_GOAL("Goal", "Own Goal", drawable = R.drawable.goal_event, event = R.string.goal),
    MISSED_PENALTY(
        "Goal",
        "Missed Penalty",
        drawable = R.drawable.goal_event,
        event = R.string.goal
    ),
    PENALTY("Goal", "Penalty", drawable = R.drawable.goal_event, event = R.string.goal),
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
    VAR("var", "VAR", drawable = R.drawable.ic_app_header, event = R.string.`var`)
}

fun String.isGoal(): Boolean {
    return this.equals(EventType.GOAL.eventType, ignoreCase = true) ||
            this.equals(EventType.OWN_GOAL.eventType, ignoreCase = true) ||
            this.equals(EventType.MISSED_PENALTY.eventType, ignoreCase = true) ||
            this.equals(EventType.PENALTY.eventType, ignoreCase = true)
}

fun handleEvent(type: String?, detail: String? = null): Int {
    val cleanType = type?.trim().orEmpty()
    val cleanDetail = detail?.trim().orEmpty()
    val combined = "$cleanType $cleanDetail".lowercase()

    return when {
        cleanType.isGoal() || combined.contains("goal") -> R.drawable.goal_event
        combined.contains("yellow") -> EventType.YELLOW_CARD.drawable
        combined.contains("red") -> EventType.RED_CARD.drawable
        cleanType.equals(EventType.SUBSTITUTION.eventType, ignoreCase = true) || combined.contains("subst") -> EventType.SUBSTITUTION.drawable
        cleanType.equals(EventType.VAR.eventType, ignoreCase = true) || combined.contains("var") -> EventType.VAR.drawable
        cleanType.equals("Card", ignoreCase = true) -> EventType.YELLOW_CARD.drawable
        else -> EventType.GOAL.drawable
    }
}

fun handleTitle(type: String?, detail: String? = null): String {
    val cleanType = type?.trim().orEmpty()
    val cleanDetail = detail?.trim().orEmpty()
    val combined = "$cleanType $cleanDetail".lowercase()

    return when {
        cleanType.isGoal() || combined.contains("goal") -> EventType.GOAL.eventType
        combined.contains("yellow") -> EventType.YELLOW_CARD.detail
        combined.contains("red") -> EventType.RED_CARD.detail
        cleanType.equals(EventType.SUBSTITUTION.eventType, ignoreCase = true) || combined.contains("subst") -> EventType.SUBSTITUTION.detail
        else -> EventType.GOAL.eventType
    }
}

fun handleEventTitle(type: String?, detail: String? = null): Int {
    val cleanType = type?.trim().orEmpty()
    val cleanDetail = detail?.trim().orEmpty()
    val combined = "$cleanType $cleanDetail".lowercase()

    return when {
        cleanType.isGoal() || combined.contains("goal") -> EventType.GOAL.event
        combined.contains("yellow") -> EventType.YELLOW_CARD.event
        combined.contains("red") -> EventType.RED_CARD.event
        cleanType.equals(EventType.SUBSTITUTION.eventType, ignoreCase = true) || combined.contains("subst") -> EventType.SUBSTITUTION.event
        cleanType.equals(EventType.VAR.eventType, ignoreCase = true) || combined.contains("var") -> EventType.VAR.event
        else -> EventType.GOAL.event
    }
}