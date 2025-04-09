package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class TeamStats(
    @SerializedName("response")
    val response: Response? = Response(),
) {
    @Serializable
    data class Response(
        @SerializedName("biggest")
        val biggest: Biggest? = Biggest(),
        @SerializedName("cards")
        val cards: Cards? = Cards(),
        @SerializedName("clean_sheet")
        val cleanSheet: CleanSheet? = CleanSheet(),
        @SerializedName("failed_to_score")
        val failedToScore: CleanSheet? = CleanSheet(),
        @SerializedName("fixtures")
        val fixtures: Fixtures? = Fixtures(),
        @SerializedName("form")
        val form: String? = "",
        @SerializedName("goals")
        val goals: Goals? = Goals(),
        @SerializedName("league")
        val league: League? = League(),
        @SerializedName("lineups")
        val lineups: List<Lineup?>? = listOf(),
        @SerializedName("penalty")
        val penalty: Penalty? = Penalty(),
        @SerializedName("team")
        val team: Team? = Team()
    ) {
        @Serializable
        data class Biggest(
            @SerializedName("goals")
            val goals: Goals? = Goals(),
            @SerializedName("loses")
            val loses: Goals? = Goals(),
            @SerializedName("streak")
            val streak: Streak? = Streak(),
            @SerializedName("wins")
            val wins: Goals? = Goals()
        ) {
            @Serializable
            data class Goals(
                @SerializedName("against")
                val against: Against? = Against(),
                @SerializedName("for")
                val forX: Against? = Against()
            ) {
                @Serializable
                data class Against(
                    @SerializedName("away")
                    val away: Int? = 0,
                    @SerializedName("home")
                    val home: Int? = 0
                )

            }

            @Serializable
            data class Streak(
                @SerializedName("draws")
                val draws: Int? = 0,
                @SerializedName("loses")
                val loses: Int? = 0,
                @SerializedName("wins")
                val wins: Int? = 0
            )

        }

        @Serializable
        data class Cards(
            @SerializedName("red")
            val red: Minute? = Minute(),
            @SerializedName("yellow")
            val yellow: Minute? = Minute()
        )

        @Serializable
        data class Fixtures(
            @SerializedName("draws")
            val draws: CleanSheet? = CleanSheet(),
            @SerializedName("loses")
            val loses: CleanSheet? = CleanSheet(),
            @SerializedName("played")
            val played: CleanSheet? = CleanSheet(),
            @SerializedName("wins")
            val wins: CleanSheet? = CleanSheet()
        )

        @Serializable
        data class Goals(
            @SerializedName("against")
            val against: Against? = Against(),
            @SerializedName("for")
            val forX: Against? = Against()
        ) {
            @Serializable
            data class Against(
                @SerializedName("average")
                val average: Average? = Average(),
                @SerializedName("minute")
                val minute: Minute? = Minute(),
                @SerializedName("total")
                val total: CleanSheet? = CleanSheet(),
                @SerializedName("under_over")
                val underOver: UnderOver? = UnderOver()
            )
        }

        @Serializable
        data class League(
            @SerializedName("country")
            val country: String? = "",
            @SerializedName("flag")
            val flag: String? = "",
            @SerializedName("id")
            val id: Int? = 0,
            @SerializedName("logo")
            val logo: String? = "",
            @SerializedName("name")
            val name: String? = "",
            @SerializedName("season")
            val season: Int? = 0
        )

        @Serializable
        data class Lineup(
            @SerializedName("formation")
            val formation: String? = "",
            @SerializedName("played")
            val played: Int? = 0
        )

        @Serializable
        data class Penalty(
            @SerializedName("missed")
            val missed: X015? = X015(),
            @SerializedName("scored")
            val scored: X015? = X015(),
            @SerializedName("total")
            val total: Int? = 0
        )

        @Serializable
        data class Team(
            @SerializedName("id")
            val id: Int? = 0,
            @SerializedName("logo")
            val logo: String? = "",
            @SerializedName("name")
            val name: String? = ""
        )
    }

    @Serializable
    data class UnderOverItem(
        @SerializedName("over")
        val over: Int? = 0,
        @SerializedName("under")
        val under: Int? = 0
    )

    @Serializable
    data class X015(
        @SerializedName("percentage")
        val percentage: String? = "",
        @SerializedName("total")
        val total: Int? = 0
    )

    @Serializable
    data class Minute(
        @SerializedName("0-15")
        val x015: X015? = X015(),
        @SerializedName("106-120")
        val x106120: X015? = X015(),
        @SerializedName("16-30")
        val x1630: X015? = X015(),
        @SerializedName("31-45")
        val x3145: X015? = X015(),
        @SerializedName("46-60")
        val x4660: X015? = X015(),
        @SerializedName("61-75")
        val x6175: X015? = X015(),
        @SerializedName("76-90")
        val x7690: X015? = X015(),
        @SerializedName("91-105")
        val x91105: X015? = X015()
    )

    @Serializable
    data class UnderOver(
        @SerializedName("0.5")
        val underOverItem: UnderOverItem? = UnderOverItem(),
        @SerializedName("1.5")
        val underOverItem1: UnderOverItem? = UnderOverItem(),
        @SerializedName("2.5")
        val underOverItem2: UnderOverItem? = UnderOverItem(),
        @SerializedName("3.5")
        val underOverItem3: UnderOverItem? = UnderOverItem(),
        @SerializedName("4.5")
        val underOverItem4: UnderOverItem? = UnderOverItem(),
    )

    @Serializable
    data class CleanSheet(
        @SerializedName("away")
        val away: Int? = 0,
        @SerializedName("home")
        val home: Int? = 0,
        @SerializedName("total")
        val total: Int? = 0
    )

    @Serializable
    data class Average(
        @SerializedName("away")
        val away: String? = "",
        @SerializedName("home")
        val home: String? = "",
        @SerializedName("total")
        val total: String? = "",
    )
}