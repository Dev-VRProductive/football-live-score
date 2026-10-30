package com.football.score.app.navigation

import android.app.Activity
import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import com.football.common.extensions.LeagueDetailRoute
import com.football.common.extensions.MatchDetailRoute
import com.football.common.extensions.PlayerDetailRoute
import com.football.common.extensions.TeamDetailRoute
import com.football.common.extensions.navigateToLeagueDetail
import com.football.common.extensions.navigateToMatchDetail
import com.football.common.extensions.navigateToNewsDetail
import com.football.common.extensions.navigateToPlayerDetail
import com.football.common.extensions.navigateToCompareTeam
import com.football.common.extensions.navigateToSelectTeamForCompare
import com.football.common.extensions.navigateToTeamDetail
import com.football.common.extensions.navigateToVideoDetail
import com.football.common.extensions.navigateToWebPage
import com.football.common.extensions.onBack
import com.football.common.extensions.toStringOrEmpty
import com.football.score.app.ads.manager.InterstitialAdManager
import com.football.score.app.ui.NiaAppState
import com.football.score.favorites.navigation.favoriteScreen
import com.football.score.league.navigation.leagueDetailScreen
import com.football.score.league.navigation.leagueScreen
import com.football.score.matches.navigation.MatchRoute
import com.football.score.matches.navigation.matchDetailScreen
import com.football.score.matches.navigation.matchesScreen
import com.football.score.more.navigation.moreScreen
import com.football.score.news.navigation.newsDetailScreen
import com.football.score.news.navigation.newsScreen
import com.football.score.player.navigation.playerDetailScreen
import com.football.score.teams.navigation.teamCompareScreen
import com.football.score.teams.navigation.teamDetailScreen
import com.football.score.teams.navigation.teamSelectScreen
import com.football.score.video.navigation.navigateToVideoHub
import com.football.score.video.navigation.videoHubScreen
import com.football.score.video.ui.MatchHighlightsCarousel
import timber.log.Timber

import com.football.common.extensions.NewsDetailRoute

@Composable
fun NiaNavHost(
    appState: NiaAppState,
    onShowSnackbar: suspend (String, String?) -> Boolean,
    mainNavHostController: NavHostController,
    modifier: Modifier = Modifier,
    matchDateChange: String,
    currentMatchDate: (String) -> Unit,
    onMatchesOverflowState: (
        sortByTime: Boolean,
        onToggleSortByTime: () -> Unit,
        onCollapseAllLeagues: () -> Unit,
        onExpandAllLeagues: () -> Unit
    ) -> Unit = { _, _, _, _ -> },
    onSearch: (String) -> Unit = {},
    uri: Uri? = null
) {
    val navController = appState.navController
    var showVideoId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(uri) {
        if (uri != null) {
            val host = uri.host?.lowercase()
            Timber.tag("NiaNavHost: ").e("Uri: $uri | Host: $host")
            when (host) {
                // Launcher shortcuts (res/xml/shortcuts.xml): format11://shortcut/<name>
                com.football.common.AppShortcuts.HOST -> {
                    when (uri.pathSegments?.firstOrNull()) {
                        com.football.common.AppShortcuts.LIVE -> {
                            appState.navigateToTopLevelDestination(TopLevelDestination.MATCHES)
                            com.football.common.AppShortcuts.requestLive()
                        }
                        com.football.common.AppShortcuts.SEARCH -> onSearch("")
                        com.football.common.AppShortcuts.FAVORITES ->
                            appState.navigateToTopLevelDestination(TopLevelDestination.FAVORITE)
                        com.football.common.AppShortcuts.NEWS ->
                            appState.navigateToTopLevelDestination(TopLevelDestination.NEWS)
                    }
                }
                "format11.com", "www.format11.com" -> {
                    val segments = uri.pathSegments ?: emptyList()
                    val root = segments.getOrNull(0)?.lowercase()
                    when (root) {
                        "match", "matches", "score" -> {
                            val matchId = segments.getOrNull(1).toStringOrEmpty()
                            if (matchId.isNotEmpty()) {
                                navController.navigate(
                                    MatchDetailRoute(
                                        matchId = matchId,
                                        teamId1 = "",
                                        teamId2 = "",
                                        team1Name = "",
                                        team2Name = "",
                                        team1Logo = "",
                                        team2Logo = ""
                                    )
                                )
                            }
                        }
                        "team", "teams" -> {
                            val teamId = segments.getOrNull(1).toStringOrEmpty()
                            val teamName = segments.getOrNull(2)?.replace("-", " ") ?: ""
                            if (teamId.isNotEmpty()) {
                                navController.navigate(
                                    TeamDetailRoute(
                                        teamId = teamId,
                                        teamName = teamName,
                                        logo = ""
                                    )
                                )
                            }
                        }
                        "league", "leagues" -> {
                            val leagueId = segments.getOrNull(1).toStringOrEmpty()
                            val leagueName = segments.getOrNull(2)?.replace("-", " ") ?: ""
                            if (leagueId.isNotEmpty()) {
                                navController.navigate(
                                    LeagueDetailRoute(
                                        leagueId = leagueId,
                                        name = leagueName,
                                        logo = ""
                                    )
                                )
                            }
                        }
                        "news" -> {
                            val articleId = segments.getOrNull(1).toStringOrEmpty()
                            if (articleId.isNotEmpty()) {
                                navController.navigate(
                                    NewsDetailRoute(
                                        articleId = articleId
                                    )
                                )
                            }
                        }
                    }
                }

                "fixture" -> {
                    val matchId = uri.getQueryParameter("matchId").toStringOrEmpty()
                    val teamId1 = uri.getQueryParameter("teamId1").toStringOrEmpty()
                    val teamId2 = uri.getQueryParameter("teamId2").toStringOrEmpty()
                    val team1Name = uri.getQueryParameter("team1Name") ?: ""
                    val team2Name = uri.getQueryParameter("team2Name") ?: ""
                    val team1Logo = uri.getQueryParameter("team1Logo") ?: ""
                    val team2Logo = uri.getQueryParameter("team2Logo") ?: ""
                    navController.navigate(
                        MatchDetailRoute(
                            matchId = matchId,
                            teamId1 = teamId1,
                            teamId2 = teamId2,
                            team1Name = team1Name,
                            team2Name = team2Name,
                            team1Logo = team1Logo,
                            team2Logo = team2Logo
                        )
                    )
                }

                "league" -> {
                    val leagueId = uri.getQueryParameter("leagueId").toStringOrEmpty()
                    val name = uri.getQueryParameter("name").toStringOrEmpty()
                    val logo = uri.getQueryParameter("logo").toStringOrEmpty()
                    navController.navigate(
                        LeagueDetailRoute(
                            leagueId = leagueId,
                            name = name,
                            logo = logo,
                        )
                    )
                }

                "player" -> {
                    val playerId = uri.getQueryParameter("playerId").toStringOrEmpty()
                    val teamName = uri.getQueryParameter("teamName").toStringOrEmpty()
                    val name = uri.getQueryParameter("playerName").toStringOrEmpty()
                    val logo = uri.getQueryParameter("playerImage").toStringOrEmpty()
                    navController.navigate(
                        PlayerDetailRoute(
                            playerId = playerId,
                            playerName = name,
                            playerImage = logo,
                            teamName = teamName
                        )
                    )
                }

                "team" -> {
                    val teamId = uri.getQueryParameter("teamId").toStringOrEmpty()
                    val teamName = uri.getQueryParameter("teamName").toStringOrEmpty()
                    val logo = uri.getQueryParameter("logo").toStringOrEmpty()
                    navController.navigate(
                        TeamDetailRoute(
                            teamId = teamId,
                            teamName = teamName,
                            logo = logo
                        )
                    )
                }

                "video" -> {
                    val videoId = uri.getQueryParameter("id").toStringOrEmpty()
                    if (videoId.isNotEmpty()) {
                        showVideoId = videoId
                    }
                }
            }
        }
    }
    val context = LocalContext.current
    val activity = context as? Activity
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentActivity by rememberUpdatedState(newValue = activity)
    // An id seen before means Back or a restored tab, not a screen the user just opened.
    // Saveable because entry ids survive activity recreation (theme or language change).
    val seenEntryIds = rememberSaveable(
        saver = listSaver(save = { it.toList() }, restore = { it.toMutableSet() })
    ) { mutableSetOf<String>() }
    LaunchedEffect(navBackStackEntry?.id) {
        val entry = navBackStackEntry ?: return@LaunchedEffect
        val isStartScreen = seenEntryIds.isEmpty()
        if (!seenEntryIds.add(entry.id) || isStartScreen) return@LaunchedEffect
        val host = currentActivity ?: return@LaunchedEffect
        InterstitialAdManager.onForwardNavigation(
            host,
            isAdSlot = !entry.destination.hasRoute<MatchDetailRoute>()
        )
    }
    NavHost(
        navController = navController,
        startDestination = MatchRoute,
        modifier = modifier,
    ) {

        favoriteScreen(
            onLeagueClick = navController::navigateToLeagueDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
            onTeamClick = navController::navigateToTeamDetail
        )
        matchesScreen(
            onFixtureClick = navController::navigateToMatchDetail,
            onLeagueClick = navController::navigateToLeagueDetail,
            matchDate = matchDateChange,
            currentMatchDate = currentMatchDate,
            onVideoClick = mainNavHostController::navigateToVideoDetail,
            onOverflowState = onMatchesOverflowState
        )
        leagueScreen(navController::navigateToLeagueDetail)
        moreScreen(
            onWebPage = mainNavHostController::navigateToWebPage,
            onVideoDetail = mainNavHostController::navigateToVideoDetail,
            onVideosClick = { navController.navigateToVideoHub() },
            onBack = navController::popBackStack
        )
        matchDetailScreen(
            onBack = navController::onBack,
            onFlagClick = navController::navigateToTeamDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
            onFixtureClick = navController::navigateToMatchDetail,
            onTeam = navController::navigateToTeamDetail,
            onVideoClick = mainNavHostController::navigateToVideoDetail,
            matchHighlightsSlot = { homeTeam, awayTeam ->
                MatchHighlightsCarousel(
                    query = "$homeTeam vs $awayTeam",
                    modifier = Modifier.padding(vertical = 8.dp),
                    onVideoClick = mainNavHostController::navigateToVideoDetail
                )
            }
        )
        teamDetailScreen(
            onBack = navController::onBack,
            onFixtureClick = navController::navigateToMatchDetail,
            onPlayerClick = navController::navigateToPlayerDetail,
            onLeagueClick = navController::navigateToLeagueDetail,
            onTeamSearch = onSearch,
            onTeamClick = navController::navigateToTeamDetail,
            onCompareClick = { teamId, teamName, logo ->
                navController.navigateToCompareTeam(
                    teamId1 = teamId,
                    team1Name = teamName,
                    team1Logo = logo
                )
            }
        )
        teamCompareScreen(
            onBack = navController::onBack,
            onSelectTeamClick = { slot, leagueId, currentTeamId ->
                navController.navigateToSelectTeamForCompare(
                    slot = slot,
                    leagueId = leagueId,
                    currentTeamId = currentTeamId
                )
            },
            onFixtureClick = navController::navigateToMatchDetail
        )
        teamSelectScreen(
            onBack = navController::onBack,
            onTeamSelected = { slot, teamId, teamName, teamLogo ->
                navController.previousBackStackEntry?.savedStateHandle?.set("selected_team_slot", slot)
                navController.previousBackStackEntry?.savedStateHandle?.set("selected_team_name", teamName)
                navController.previousBackStackEntry?.savedStateHandle?.set("selected_team_logo", teamLogo)
                navController.previousBackStackEntry?.savedStateHandle?.set("selected_team_id", teamId)
                navController.popBackStack()
            }
        )
        playerDetailScreen(
            onBack = navController::onBack,
            onPlayerClick = navController::navigateToPlayerDetail,
            onLeagueClick = navController::navigateToLeagueDetail
        )
        leagueDetailScreen(
            onBack = navController::onBack,
            onPlayerClick = navController::navigateToPlayerDetail,
            onFixtureClick = navController::navigateToMatchDetail,
            onTeamClick = navController::navigateToTeamDetail
        )
        newsScreen(onNewsClick = mainNavHostController::navigateToNewsDetail)
        videoHubScreen(
            onVideoClick = mainNavHostController::navigateToVideoDetail,
            onBack = navController::popBackStack
        )
        newsDetailScreen(onBack = mainNavHostController::onBack)
    }

    val currentVideoId = showVideoId
    if (currentVideoId != null) {
        com.football.score.video.ui.VideoBottomSheet(
            videoId = currentVideoId,
            onDismissRequest = { showVideoId = null }
        )
    }
}
