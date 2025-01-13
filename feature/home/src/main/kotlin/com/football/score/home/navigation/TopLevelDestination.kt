package com.football.score.home.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.twotone.Settings
import androidx.compose.material.icons.twotone.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.football.common.R
import com.football.score.favorites.navigation.FavoriteRoute
import com.football.score.league.navigation.LeagueRoute
import com.football.score.matches.navigation.MatchRoute
import com.football.score.more.navigation.SettingRoute

import designsystem.icon.NiaIcons
import kotlin.reflect.KClass


/**
 * Type for the top level destinations in the application. Each of these destinations
 * can contain one or more screens (based on the window size). Navigation from one screen to the
 * next within a single destination will be handled directly in composables.
 */
enum class TopLevelDestination(
    val selectedIcon: Any,
    val unselectedIcon: Any,
    @StringRes val iconTextId: Int,
    @StringRes val titleTextId: Int,
    val baseRoute: KClass<*>
) {
    LEAGUES(
        selectedIcon = R.drawable.ic_league_selected,
        unselectedIcon = R.drawable.ic_league_unselected,
        iconTextId = R.string.leagues,
        titleTextId = R.string.app_name,
        baseRoute = LeagueRoute::class
    ),
    MATCHES(
        selectedIcon = R.drawable.ic_matches_select,
        unselectedIcon = R.drawable.ic_matches,
        iconTextId = R.string.matches,
        titleTextId = R.string.matches,
        baseRoute = MatchRoute::class

    ),
    FAVORITE(
        selectedIcon = Icons.Default.Star,
        unselectedIcon = Icons.TwoTone.Star,
        iconTextId = R.string.my_favorite,
        titleTextId = R.string.my_favorite,
        baseRoute = FavoriteRoute::class

    ),
    SETTINGS(
        selectedIcon = Icons.Default.Settings,
        unselectedIcon = Icons.TwoTone.Settings,
        iconTextId =  R.string.settings,
        titleTextId =  R.string.settings,
        baseRoute = SettingRoute::class

    ),
}
/*enum class TopLevelDestination(
    val selectedIcon: Any,
    val unselectedIcon: Any,
    val iconTextId: Int,
    val titleTextId: Int,
    val actionString: Int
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
        selectedIcon = Icons.Default.Star,
        unselectedIcon = Icons.Outlined.Star,
        iconTextId = R.string.my_favorite,
        titleTextId = R.string.my_favorite,
        actionString = R.string.my_favorite
    ),
    SETTINGS(
        selectedIcon = Icons.Default.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        iconTextId = R.string.settings,
        titleTextId = R.string.settings,
        actionString = R.string.settings
    ),

}*/
