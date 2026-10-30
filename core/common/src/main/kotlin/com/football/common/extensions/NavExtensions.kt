package com.football.common.extensions

import androidx.navigation.NavController
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.navigation.PlayerNav
import com.football.model.navigation.TeamNav
import kotlinx.serialization.Serializable

@Serializable
data class LeagueDetailRoute(val leagueId: String, val name: String, val logo: String)

@Serializable
data class PlayerDetailRoute(
    val playerId: String,
    val teamName: String,
    val playerName: String,
    val playerImage: String,
    val colorCode: Long? = null
)

@Serializable
data class MatchDetailRoute(
    val matchId: String,
    val teamId1: String,
    val teamId2: String,
    val team1Name: String,
    val team2Name: String,
    val team2Logo: String,
    val team1Logo: String,
    // Everything below is already known from the list row that was tapped — carrying it
    // through nav args lets MatchDetailViewModel seed the header instantly instead of showing
    // a blank shimmer until the fixtures?id= call (which still fires exactly as before, and
    // seamlessly replaces this seed once it lands) returns. Defaulted so the other construction
    // site (deep links in NiaNavHost, which don't have this data) keeps compiling unchanged.
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val statusShort: String = "",
    val statusElapsed: Int = 0,
    val kickoffDate: String = "",
    val kickoffTimestamp: Long = 0,
    val kickoffTimezone: String = "",
    val leagueName: String = "",
    val leagueLogo: String = "",
    val leagueRound: String = "",
)

@Serializable
data class NewsDetailRoute(
    val articleId: String
)

@Serializable
data class WebRoute(
    val url: String,
    val title: String,
    val content: String? = null,
    val imageUrl: String? = null
)

@Serializable
data class TeamDetailRoute(val teamId: String, val teamName: String, val logo: String)

@Serializable
data class CompareTeamRoute(
    val teamId1: String,
    val team1Name: String,
    val team1Logo: String,
    val teamId2: String = "",
    val team2Name: String = "",
    val team2Logo: String = ""
)

@Serializable
data class SelectTeamForCompareRoute(
    val slot: Int = 2,
    val leagueId: Int = 0,
    val currentTeamId: String = ""
)

@Serializable
data class VideoDetailRoute(val videoId: String)

fun NavController.navigateToPlayerDetail(player: PlayerNav) {
    navigate(
        route = PlayerDetailRoute(
            playerId = player.id.toStringOrEmpty(),
            teamName = player.teamName.toStringOrEmpty(),
            playerImage = player.logo.toStringOrEmpty(),
            playerName = player.name.toStringOrEmpty(),
            colorCode = player.colorCode
        )
    )
}


fun NavController.navigateToMatchDetail(
    match: Fixtures.Response,
) {

    navigate(
        MatchDetailRoute(
            matchId = match.fixture?.id.toStringOrEmpty(),
            team1Name = match.teams?.home?.name.toStringOrEmpty(),
            team2Name = match.teams?.away?.name.toStringOrEmpty(),
            team1Logo = match.teams?.home?.logo.toStringOrEmpty(),
            team2Logo = match.teams?.away?.logo.toStringOrEmpty(),
            teamId1 = match.teams?.home?.id.toStringOrEmpty(),
            teamId2 = match.teams?.away?.id.toStringOrEmpty(),
            homeGoals = match.goals?.home ?: 0,
            awayGoals = match.goals?.away ?: 0,
            statusShort = match.fixture?.status?.short.toStringOrEmpty(),
            statusElapsed = match.fixture?.status?.elapsed ?: 0,
            kickoffDate = match.fixture?.date.toStringOrEmpty(),
            kickoffTimestamp = match.fixture?.timestamp ?: 0,
            kickoffTimezone = match.fixture?.timezone.toStringOrEmpty(),
            leagueName = match.league?.name.toStringOrEmpty(),
            leagueLogo = match.league?.logo.toStringOrEmpty(),
            leagueRound = match.league?.round.toStringOrEmpty()
        )
    )

}

fun NavController.navigateToWebPage(
    title: String, url: String, content: String? = null, imageUrl: String? = null
) {
    navigate(
        WebRoute(
            url = url,
            title = title,
            content = content,
            imageUrl = imageUrl
        )
    )

}

fun NavController.navigateToNewsDetail(articleId: String) {
    navigate(NewsDetailRoute(articleId))
}

fun NavController.navigateToTeamDetail(team: TeamNav?) {
    navigate(
        route = TeamDetailRoute(
            teamId = team?.id.toStringOrEmpty(),
            teamName = team?.name.toStringOrEmpty(),
            logo = team?.logo.toStringOrEmpty()
        )
    )
}

fun NavController.navigateToLeagueDetail(league: League) {
    navigate(
        route = LeagueDetailRoute(
            leagueId = league.id.toStringOrEmpty(),
            name = league.name.toStringOrEmpty(),
            logo = league.logo.toStringOrEmpty()
        ), navOptions = null
    )
}

fun NavController.navigateToVideoDetail(videoId: String) {
    navigate(route = VideoDetailRoute(videoId = videoId))
}

fun NavController.navigateToCompareTeam(
    teamId1: String,
    team1Name: String,
    team1Logo: String,
    teamId2: String = "",
    team2Name: String = "",
    team2Logo: String = ""
) {
    navigate(
        CompareTeamRoute(
            teamId1 = teamId1,
            team1Name = team1Name,
            team1Logo = team1Logo,
            teamId2 = teamId2,
            team2Name = team2Name,
            team2Logo = team2Logo
        )
    )
}

fun NavController.navigateToSelectTeamForCompare(
    slot: Int = 2,
    leagueId: Int = 0,
    currentTeamId: String = ""
) {
    navigate(
        SelectTeamForCompareRoute(
            slot = slot,
            leagueId = leagueId,
            currentTeamId = currentTeamId
        )
    )
}

fun NavController.onBack() {
    this.navigateUp()
}