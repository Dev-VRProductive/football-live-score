package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TeamStats(
    @SerialName("response")
    val response: Response? = Response(),
) {
    @Serializable
    data class Response(
        @SerialName("biggest")
        val biggest: Biggest? = Biggest(),
        @SerialName("cards")
        val cards: Cards? = Cards(),
        @SerialName("clean_sheet")
        val cleanSheet: CleanSheet? = CleanSheet(),
        @SerialName("failed_to_score")
        val failedToScore: CleanSheet? = CleanSheet(),
        @SerialName("fixtures")
        val fixtures: Fixtures? = Fixtures(),
        @SerialName("form")
        val form: String? = "",
        @SerialName("goals")
        val goals: Goals? = Goals(),
        @SerialName("league")
        val league: League? = League(),
        @SerialName("lineups")
        val lineups: List<Lineup?>? = listOf(),
        @SerialName("penalty")
        val penalty: Penalty? = Penalty(),
        @SerialName("team")
        val team: Team? = Team()
    ) {
        @Serializable
        data class Biggest(
            @SerialName("goals")
            val goals: Goals? = Goals(),
            @SerialName("loses")
            val loses: WinLoss? = WinLoss(),
            @SerialName("streak")
            val streak: Streak? = Streak(),
            @SerialName("wins")
            val wins: WinLoss? = WinLoss()
        ) {
            @Serializable
            data class WinLoss(
                @SerialName("away")
                val away: String? = "",
                @SerialName("home")
                val home: String? = ""
            )

            @Serializable
            data class Goals(
                @SerialName("against")
                val against: GoalAgainstFor? = GoalAgainstFor(),
                @SerialName("for")
                val forX: GoalAgainstFor? = GoalAgainstFor()
            ) {
                @Serializable
                data class GoalAgainstFor(
                    @SerialName("away")
                    val away: Int? = 0,
                    @SerialName("home")
                    val home: Int? = 0
                )
            }

            @Serializable
            data class Streak(
                @SerialName("draws")
                val draws: Int? = 0,
                @SerialName("loses")
                val loses: Int? = 0,
                @SerialName("wins")
                val wins: Int? = 0
            )

        }

        @Serializable
        data class Cards(
            @SerialName("red")
            val red: Minute? = Minute(),
            @SerialName("yellow")
            val yellow: Minute? = Minute()
        )

        @Serializable
        data class Fixtures(
            @SerialName("draws")
            val draws: CleanSheet? = CleanSheet(),
            @SerialName("loses")
            val loses: CleanSheet? = CleanSheet(),
            @SerialName("played")
            val played: CleanSheet? = CleanSheet(),
            @SerialName("wins")
            val wins: CleanSheet? = CleanSheet()
        )

        @Serializable
        data class Goals(
            @SerialName("against")
            val against: Against? = Against(),
            @SerialName("for")
            val forX: Against? = Against()
        ) {
            @Serializable
            data class Against(
                @SerialName("average")
                val average: Average? = Average(),
                @SerialName("minute")
                val minute: Minute? = Minute(),
                @SerialName("total")
                val total: CleanSheet? = CleanSheet(),
                @SerialName("under_over")
                val underOver: UnderOver? = UnderOver()
            )
        }

        @Serializable
        data class League(
            @SerialName("country")
            val country: String? = "",
            @SerialName("flag")
            val flag: String? = "",
            @SerialName("id")
            val id: Int? = 0,
            @SerialName("logo")
            val logo: String? = "",
            @SerialName("name")
            val name: String? = "",
            @SerialName("season")
            val season: Int? = 0
        )

        @Serializable
        data class Lineup(
            @SerialName("formation")
            val formation: String? = "",
            @SerialName("played")
            val played: Int? = 0
        )

        @Serializable
        data class Penalty(
            @SerialName("missed")
            val missed: X015? = X015(),
            @SerialName("scored")
            val scored: X015? = X015(),
            @SerialName("total")
            val total: Int? = 0
        )

        @Serializable
        data class Team(
            @SerialName("id")
            val id: Int? = 0,
            @SerialName("logo")
            val logo: String? = "",
            @SerialName("name")
            val name: String? = ""
        )
    }

    @Serializable
    data class UnderOverItem(
        @SerialName("over")
        val over: Int? = 0,
        @SerialName("under")
        val under: Int? = 0
    )

    @Serializable
    data class X015(
        @SerialName("percentage")
        val percentage: String? = "",
        @SerialName("total")
        val total: Int? = 0
    )

    @Serializable
    data class Minute(
        @SerialName("0-15")
        val x015: X015? = X015(),
        @SerialName("106-120")
        val x106120: X015? = X015(),
        @SerialName("16-30")
        val x1630: X015? = X015(),
        @SerialName("31-45")
        val x3145: X015? = X015(),
        @SerialName("46-60")
        val x4660: X015? = X015(),
        @SerialName("61-75")
        val x6175: X015? = X015(),
        @SerialName("76-90")
        val x7690: X015? = X015(),
        @SerialName("91-105")
        val x91105: X015? = X015()
    )

    @Serializable
    data class UnderOver(
        @SerialName("0.5")
        val underOverItem: UnderOverItem? = UnderOverItem(),
        @SerialName("1.5")
        val underOverItem1: UnderOverItem? = UnderOverItem(),
        @SerialName("2.5")
        val underOverItem2: UnderOverItem? = UnderOverItem(),
        @SerialName("3.5")
        val underOverItem3: UnderOverItem? = UnderOverItem(),
        @SerialName("4.5")
        val underOverItem4: UnderOverItem? = UnderOverItem(),
    )

    @Serializable
    data class CleanSheet(
        @SerialName("away")
        val away: Int? = 0,
        @SerialName("home")
        val home: Int? = 0,
        @SerialName("total")
        val total: Int? = 0
    )

    @Serializable
    data class Average(
        @SerialName("away")
        val away: String? = "",
        @SerialName("home")
        val home: String? = "",
        @SerialName("total")
        val total: String? = "",
    )
}