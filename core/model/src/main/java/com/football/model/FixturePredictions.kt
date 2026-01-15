package com.football.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FixturePredictions(
    @SerialName("response")
    val response: List<Response?>? = listOf(),
) {

    @Serializable
    data class Response(
        @SerialName("comparison")
        val comparison: Comparison? = Comparison(),
        @SerialName("h2h")
        val h2h: List<H2h?>? = listOf(),
        @SerialName("league")
        val league: League? = League(),
        @SerialName("predictions")
        val predictions: Predictions? = Predictions(),
        @SerialName("teams")
        val teams: Teams? = Teams()
    ) {
        @Serializable
        data class Comparison(
            @SerialName("att")
            val att: Att? = Att(),
            @SerialName("def")
            val def: Def? = Def(),
            @SerialName("form")
            val form: Form? = Form(),
            @SerialName("goals")
            val goals: Goals? = Goals(),
            @SerialName("h2h")
            val h2h: H2h? = H2h(),
            @SerialName("poisson_distribution")
            val poissonDistribution: PoissonDistribution? = PoissonDistribution(),
            @SerialName("total")
            val total: Total? = Total()
        ) {
            @Serializable
            data class Att(
                @SerialName("away")
                val away: String? = "",
                @SerialName("home")
                val home: String? = ""
            )

            @Serializable
            data class Def(
                @SerialName("away")
                val away: String? = "",
                @SerialName("home")
                val home: String? = ""
            )

            @Serializable
            data class Form(
                @SerialName("away")
                val away: String? = "",
                @SerialName("home")
                val home: String? = ""
            )

            @Serializable
            data class Goals(
                @SerialName("away")
                val away: String? = "",
                @SerialName("home")
                val home: String? = ""
            )

            @Serializable
            data class H2h(
                @SerialName("away")
                val away: String? = "",
                @SerialName("home")
                val home: String? = ""
            )

            @Serializable
            data class PoissonDistribution(
                @SerialName("away")
                val away: String? = "",
                @SerialName("home")
                val home: String? = ""
            )

            @Serializable
            data class Total(
                @SerialName("away")
                val away: String? = "",
                @SerialName("home")
                val home: String? = ""
            )
        }

        @Serializable
        data class H2h(
            @SerialName("fixture")
            val fixture: Fixture? = Fixture(),
            @SerialName("goals")
            val goals: Goals? = Goals(),
            @SerialName("league")
            val league: League? = League(),
            @SerialName("score")
            val score: Score? = Score(),
            @SerialName("teams")
            val teams: Teams? = Teams()
        ) {
            @Serializable
            data class Fixture(
                @SerialName("date")
                val date: String? = "",
                @SerialName("id")
                val id: Int? = 0,
                @SerialName("periods")
                val periods: Periods? = Periods(),
                @SerialName("referee")
                val referee: String? = "",
                @SerialName("status")
                val status: Status? = Status(),
                @SerialName("timestamp")
                val timestamp: Int? = 0,
                @SerialName("timezone")
                val timezone: String? = "",
                @SerialName("venue")
                val venue: Venue? = Venue()
            ) {
                @Serializable
                data class Periods(
                    @SerialName("first")
                    val first: Int? = 0,
                    @SerialName("second")
                    val second: Int? = 0
                )

                @Serializable
                data class Status(
                    @SerialName("elapsed")
                    val elapsed: Int? = 0,
                    @Serializable(with = StringOrIntSerializer::class)
                    @SerialName("extra")
                    val extra: String? = "",
                    @SerialName("long")
                    val long: String? = "",
                    @SerialName("short")
                    val short: String? = ""
                )

                @Serializable
                data class Venue(
                    @SerialName("city")
                    val city: String? = "",
                    @SerialName("id")
                    val id: Int? = 0,
                    @SerialName("name")
                    val name: String? = ""
                )
            }

            @Serializable
            data class Goals(
                @SerialName("away")
                val away: Int? = 0,
                @SerialName("home")
                val home: Int? = 0
            )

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
                @SerialName("round")
                val round: String? = "",
                @SerialName("season")
                val season: Int? = 0
            )

            @Serializable
            data class Score(
                @SerialName("extratime")
                val extratime: Fulltime? = Fulltime(),
                @SerialName("fulltime")
                val fulltime: Fulltime? = Fulltime(),
                @SerialName("halftime")
                val halftime: Fulltime? = Fulltime(),
                @SerialName("penalty")
                val penalty: Fulltime? = Fulltime()
            ) {

                @Serializable
                data class Fulltime(
                    @SerialName("away")
                    val away: Int? = 0,
                    @SerialName("home")
                    val home: Int? = 0
                )


            }

            @Serializable
            data class Teams(
                @SerialName("away")
                val away: Away? = Away(),
                @SerialName("home")
                val home: Home? = Home()
            ) {
                @Serializable
                data class Away(
                    @SerialName("id")
                    val id: Int? = 0,
                    @SerialName("logo")
                    val logo: String? = "",
                    @SerialName("name")
                    val name: String? = "",
                    @SerialName("winner")
                    val winner: Boolean? = false
                )

                @Serializable
                data class Home(
                    @SerialName("id")
                    val id: Int? = 0,
                    @SerialName("logo")
                    val logo: String? = "",
                    @SerialName("name")
                    val name: String? = "",
                    @SerialName("winner")
                    val winner: Boolean? = false
                )
            }
        }


        @Serializable
        data class Predictions(
            @SerialName("advice")
            val advice: String? = "",
            @SerialName("goals")
            val goals: Goals? = Goals(),
            @SerialName("percent")
            val percent: Percent? = Percent(),
            @SerialName("under_over")
            val underOver: String? = null,
            @SerialName("win_or_draw")
            val winOrDraw: Boolean? = false,
            @SerialName("winner")
            val winner: Winner? = Winner()
        ) {
            @Serializable
            data class Goals(
                @SerialName("away")
                val away: String? = "",
                @SerialName("home")
                val home: String? = ""
            )

            @Serializable
            data class Percent(
                @SerialName("away")
                val away: String? = "",
                @SerialName("draw")
                val draw: String? = "",
                @SerialName("home")
                val home: String? = ""
            )

            @Serializable
            data class Winner(
                @SerialName("comment")
                val comment: String? = "",
                @SerialName("id")
                val id: Int? = 0,
                @SerialName("name")
                val name: String? = ""
            )
        }

        @Serializable
        data class Teams(
            @SerialName("away")
            val away: Away? = Away(),
            @SerialName("home")
            val home: Away? = Away()
        ) {
            @Serializable
            data class Away(
                @SerialName("id")
                val id: Int? = 0,
                @SerialName("last_5")
                val last5: Last5? = Last5(),
                @SerialName("league")
                val league: LeaguePrediction? = LeaguePrediction(),
                @SerialName("logo")
                val logo: String? = "",
                @SerialName("name")
                val name: String? = ""
            ) {
                @Serializable
                data class Last5(
                    @SerialName("att")
                    val att: String? = "",
                    @SerialName("def")
                    val def: String? = "",
                    @SerialName("form")
                    val form: String? = "",
                    @SerialName("goals")
                    val goals: Goals? = Goals(),
                    @SerialName("played")
                    val played: Int? = 0
                ) {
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
                            val average: String? = "",
                            @SerialName("total")
                            val total: Int? = 0
                        )

                    }
                }

                @Serializable
                data class LeaguePrediction(
                    @SerialName("biggest")
                    val biggest: Biggest? = Biggest(),
                    @SerialName("cards")
                    val cards: Cards? = Cards(),
                    @SerialName("clean_sheet")
                    val cleanSheet: CleanSheet? = CleanSheet(),
                    @SerialName("failed_to_score")
                    val failedToScore: FailedToScore? = FailedToScore(),
                    @SerialName("fixtures")
                    val fixtures: Fixtures? = Fixtures(),
                    @SerialName("form")
                    val form: String? = "",
                    @SerialName("goals")
                    val goals: Goals? = Goals(),
                    @SerialName("penalty")
                    val penalty: Penalty? = Penalty()
                ) {
                    @Serializable
                    data class Biggest(
                        @SerialName("goals")
                        val goals: Goals? = Goals(),
                        @SerialName("loses")
                        val loses: Loses? = Loses(),
                        @SerialName("streak")
                        val streak: Streak? = Streak(),
                        @SerialName("wins")
                        val wins: Wins? = Wins()
                    ) {
                        @Serializable
                        data class Goals(
                            @SerialName("against")
                            val against: Against? = Against(),
                            @SerialName("for")
                            val forX: Against? = Against()
                        ) {
                            @Serializable
                            data class Against(
                                @SerialName("away")
                                val away: Int? = 0,
                                @SerialName("home")
                                val home: Int? = 0
                            )

                        }

                        @Serializable
                        data class Loses(
                            @SerialName("away")
                            val away: String? = "",
                            @SerialName("home")
                            val home: String? = ""
                        )

                        @Serializable
                        data class Streak(
                            @SerialName("draws")
                            val draws: Int? = 0,
                            @SerialName("loses")
                            val loses: Int? = 0,
                            @SerialName("wins")
                            val wins: Int? = 0
                        )

                        @Serializable
                        data class Wins(
                            @SerialName("away")
                            val away: String? = "",
                            @SerialName("home")
                            val home: String? = ""
                        )
                    }

                    @Serializable
                    data class Cards(
                        @SerialName("red")
                        val red: Red? = Red(),
                        @SerialName("yellow")
                        val yellow: Yellow? = Yellow()
                    ) {
                        @Serializable
                        data class Red(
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
                        data class Yellow(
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
                            val x91105: X015? = X015(),
                        )
                    }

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

                    data class FailedToScore(
                        @SerialName("away")
                        val away: Int? = 0,
                        @SerialName("home")
                        val home: Int? = 0,
                        @SerialName("total")
                        val total: Int? = 0
                    )

                    @Serializable
                    data class Fixtures(
                        @SerialName("draws")
                        val draws: Draws? = Draws(),
                        @SerialName("loses")
                        val loses: Loses? = Loses(),
                        @SerialName("played")
                        val played: Played? = Played(),
                        @SerialName("wins")
                        val wins: Wins? = Wins()
                    ) {
                        @Serializable
                        data class Draws(
                            @SerialName("away")
                            val away: Int? = 0,
                            @SerialName("home")
                            val home: Int? = 0,
                            @SerialName("total")
                            val total: Int? = 0
                        )

                        @Serializable
                        data class Loses(
                            @SerialName("away")
                            val away: Int? = 0,
                            @SerialName("home")
                            val home: Int? = 0,
                            @SerialName("total")
                            val total: Int? = 0
                        )

                        @Serializable
                        data class Played(
                            @SerialName("away")
                            val away: Int? = 0,
                            @SerialName("home")
                            val home: Int? = 0,
                            @SerialName("total")
                            val total: Int? = 0
                        )

                        @Serializable
                        data class Wins(
                            @SerialName("away")
                            val away: Int? = 0,
                            @SerialName("home")
                            val home: Int? = 0,
                            @SerialName("total")
                            val total: Int? = 0
                        )
                    }

                    @Serializable
                    data class Goals(
                        @SerialName("against")
                        val against: Against? = Against(),
                        @SerialName("for")
                        val forX: For? = For()
                    ) {
                        @Serializable

                        data class Against(
                            @SerialName("average")
                            val average: Average? = Average(),
                            @SerialName("minute")
                            val minute: Minute? = Minute(),
                            @SerialName("total")
                            val total: Total? = Total(),
                            @SerialName("under_over")
                            val underOver: UnderOver? = UnderOver()
                        ) {
                            @Serializable

                            data class Average(
                                @SerialName("away")
                                val away: String? = "",
                                @SerialName("home")
                                val home: String? = "",
                                @SerialName("total")
                                val total: String? = ""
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
                                val x91105: X015? = X015(),
                            )

                            @Serializable
                            data class Total(
                                @SerialName("away")
                                val away: Int? = 0,
                                @SerialName("home")
                                val home: Int? = 0,
                                @SerialName("total")
                                val total: Int? = 0
                            )
                        }

                        @Serializable
                        data class For(
                            @SerialName("average")
                            val average: Average? = Average(),
                            @SerialName("minute")
                            val minute: Minute? = Minute(),
                            @SerialName("total")
                            val total: Total? = Total(),
                            @SerialName("under_over")
                            val underOver: UnderOver? = UnderOver()
                        ) {
                            @Serializable
                            data class Average(
                                @SerialName("away")
                                val away: String? = "",
                                @SerialName("home")
                                val home: String? = "",
                                @SerialName("total")
                                val total: String? = ""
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
                            data class Total(
                                @SerialName("away")
                                val away: Int? = 0,
                                @SerialName("home")
                                val home: Int? = 0,
                                @SerialName("total")
                                val total: Int? = 0
                            )

                        }
                    }

                    @Serializable
                    data class Penalty(
                        @SerialName("missed")
                        val missed: Missed? = Missed(),
                        @SerialName("scored")
                        val scored: Missed? = Missed(),
                        @SerialName("total")
                        val total: Int? = 0
                    ) {
                        @Serializable
                        data class Missed(
                            @SerialName("percentage")
                            val percentage: String? = "",
                            @SerialName("total")
                            val total: Int? = 0
                        )
                    }
                }
            }

        }
    }
}

@Serializable
data class UnderOver(
    @SerialName("0.5")
    val _05: UnderOverItem? = UnderOverItem(),
    @SerialName("1.5")
    val _15: UnderOverItem? = UnderOverItem(),
    @SerialName("2.5")
    val _25: UnderOverItem? = UnderOverItem(),
    @SerialName("3.5")
    val _35: UnderOverItem? = UnderOverItem(),
    @SerialName("4.5")
    val _45: UnderOverItem? = UnderOverItem()
)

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
