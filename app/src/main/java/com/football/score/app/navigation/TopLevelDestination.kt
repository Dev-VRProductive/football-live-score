package com.football.score.app.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.twotone.Newspaper
import androidx.compose.material.icons.twotone.Star
import androidx.compose.material.icons.twotone.VideoLibrary
import com.football.common.R
import com.football.score.favorites.navigation.FavoriteRoute
import com.football.score.league.navigation.LeagueRoute
import com.football.score.matches.navigation.MatchRoute
import com.football.score.news.navigation.NewsRoute
import com.football.score.video.navigation.VideoHubRoute
import kotlin.reflect.KClass


/**
 * Type for the top level destinations in the application. Each of these destinations
 * can contain one or more screens (based on the window size). Navigation from one screen to the
 * next within a single destination will be handled directly in composables.
 */
enum class TopLevelDestination(
    val selectedIcon: Any,
    val unselectedIcon: Any,
    @param:StringRes val iconTextId: Int,
    @param:StringRes val titleTextId: Int,
    val baseRoute: KClass<*>
) {
    MATCHES(
        selectedIcon = R.drawable.ic_matches_select,
        unselectedIcon = R.drawable.ic_matches,
        iconTextId = R.string.matches,
        titleTextId = R.string.matches,
        baseRoute = MatchRoute::class
    ),
    NEWS(
        selectedIcon = Icons.Filled.Newspaper,
        unselectedIcon = Icons.TwoTone.Newspaper,
        iconTextId = R.string.news,
        titleTextId = R.string.news,
        baseRoute = NewsRoute::class
    ),
    LEAGUES(
        selectedIcon = R.drawable.ic_league_selected,
        unselectedIcon = R.drawable.ic_league_unselected,
        iconTextId = R.string.leagues,
        titleTextId = R.string.leagues,
        baseRoute = LeagueRoute::class
    ),
    VIDEO(
        selectedIcon = Icons.Filled.VideoLibrary,
        unselectedIcon = Icons.TwoTone.VideoLibrary,
        iconTextId = R.string.video,
        titleTextId = R.string.video,
        baseRoute = VideoHubRoute::class
    ),
    FAVORITE(
        selectedIcon = Icons.Default.Star,
        unselectedIcon = Icons.TwoTone.Star,
        iconTextId = R.string.my_favorite,
        titleTextId = R.string.my_favorite,
        baseRoute = FavoriteRoute::class
    ),
}
