package com.football.score.home.navigation

import com.football.common.R


/**
 * Type for the top level destinations in the application. Each of these destinations
 * can contain one or more screens (based on the window size). Navigation from one screen to the
 * next within a single destination will be handled directly in composables.
 */
enum class TopLevelDestination(
    val selectedIcon: Int,
    val unselectedIcon: Int,
    val iconTextId: Int,
    val titleTextId: Int,
    val actionString: Int?
) {

    LEAGUES(
        selectedIcon = R.drawable.ic_league_unselected,
        unselectedIcon = R.drawable.ic_league_unselected,
        iconTextId = R.string.leagues,
        titleTextId = R.string.leagues,
        actionString = R.string.leagues
    ),
    MATCHES(
        selectedIcon = R.drawable.ic_matches_select,
        unselectedIcon = R.drawable.ic_matches,
        iconTextId = R.string.matches,
        titleTextId = R.string.matches,
        actionString = R.string.matches
    ),
    FOLLOWING(
        selectedIcon = R.drawable.baseline_star_24,
        unselectedIcon = R.drawable.baseline_star_outline_24,
        iconTextId = R.string.my_favorite,
        titleTextId = R.string.my_favorite,
        actionString = R.string.my_favorite
    ),
    MORE(
        selectedIcon = R.drawable.baseline_menu_24,
        unselectedIcon = R.drawable.baseline_menu_24,
        iconTextId = R.string.more,
        titleTextId = R.string.more,
        actionString = R.string.more
    ),

}
