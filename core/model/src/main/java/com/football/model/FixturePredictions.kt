package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class FixturePredictions(
    @SerializedName("response")
    val response: List<Response?>? = listOf(),
) {

    @Serializable
    data class Response(
        @SerializedName("comparison")
        val comparison: Comparison? = Comparison(),
        @SerializedName("h2h")
        val h2h: List<H2h?>? = listOf(),
        @SerializedName("league")
        val league: League? = League(),
        @SerializedName("predictions")
        val predictions: Predictions? = Predictions(),
        @SerializedName("teams")
        val teams: Teams? = Teams()
    ) {
        @Serializable
        data class Comparison(
            @SerializedName("att")
            val att: Att? = Att(),
            @SerializedName("def")
            val def: Def? = Def(),
            @SerializedName("form")
            val form: Form? = Form(),
            @SerializedName("goals")
            val goals: Goals? = Goals(),
            @SerializedName("h2h")
            val h2h: H2h? = H2h(),
            @SerializedName("poisson_distribution")
            val poissonDistribution: PoissonDistribution? = PoissonDistribution(),
            @SerializedName("total")
            val total: Total? = Total()
        ) {
            @Serializable
            data class Att(
                @SerializedName("away")
                val away: String? = "",
                @SerializedName("home")
                val home: String? = ""
            )

            @Serializable
            data class Def(
                @SerializedName("away")
                val away: String? = "",
                @SerializedName("home")
                val home: String? = ""
            )

            @Serializable
            data class Form(
                @SerializedName("away")
                val away: String? = "",
                @SerializedName("home")
                val home: String? = ""
            )

            @Serializable
            data class Goals(
                @SerializedName("away")
                val away: String? = "",
                @SerializedName("home")
                val home: String? = ""
            )

            @Serializable
            data class H2h(
                @SerializedName("away")
                val away: String? = "",
                @SerializedName("home")
                val home: String? = ""
            )

            @Serializable
            data class PoissonDistribution(
                @SerializedName("away")
                val away: String? = "",
                @SerializedName("home")
                val home: String? = ""
            )

            @Serializable
            data class Total(
                @SerializedName("away")
                val away: String? = "",
                @SerializedName("home")
                val home: String? = ""
            )
        }

        @Serializable
        data class H2h(
            @SerializedName("fixture")
            val fixture: Fixture? = Fixture(),
            @SerializedName("goals")
            val goals: Goals? = Goals(),
            @SerializedName("league")
            val league: League? = League(),
            @SerializedName("score")
            val score: Score? = Score(),
            @SerializedName("teams")
            val teams: Teams? = Teams()
        ) {
            @Serializable
            data class Fixture(
                @SerializedName("date")
                val date: String? = "",
                @SerializedName("id")
                val id: Int? = 0,
                @SerializedName("periods")
                val periods: Periods? = Periods(),
                @SerializedName("referee")
                val referee: String? = "",
                @SerializedName("status")
                val status: Status? = Status(),
                @SerializedName("timestamp")
                val timestamp: Int? = 0,
                @SerializedName("timezone")
                val timezone: String? = "",
                @SerializedName("venue")
                val venue: Venue? = Venue()
            ) {
                @Serializable
                data class Periods(
                    @SerializedName("first")
                    val first: Int? = 0,
                    @SerializedName("second")
                    val second: Int? = 0
                )

                @Serializable
                data class Status(
                    @SerializedName("elapsed")
                    val elapsed: Int? = 0,
                    @SerializedName("extra")
                    val extra: String? = "",
                    @SerializedName("long")
                    val long: String? = "",
                    @SerializedName("short")
                    val short: String? = ""
                )

                @Serializable
                data class Venue(
                    @SerializedName("city")
                    val city: String? = "",
                    @SerializedName("id")
                    val id: Int? = 0,
                    @SerializedName("name")
                    val name: String? = ""
                )
            }

            @Serializable
            data class Goals(
                @SerializedName("away")
                val away: Int? = 0,
                @SerializedName("home")
                val home: Int? = 0
            )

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
                @SerializedName("round")
                val round: String? = "",
                @SerializedName("season")
                val season: Int? = 0
            )

            @Serializable
            data class Score(
                @SerializedName("extratime")
                val extratime: Fulltime? = Fulltime(),
                @SerializedName("fulltime")
                val fulltime: Fulltime? = Fulltime(),
                @SerializedName("halftime")
                val halftime: Fulltime? = Fulltime(),
                @SerializedName("penalty")
                val penalty: Fulltime? = Fulltime()
            ) {

                @Serializable
                data class Fulltime(
                    @SerializedName("away")
                    val away: Int? = 0,
                    @SerializedName("home")
                    val home: Int? = 0
                )


            }

            @Serializable
            data class Teams(
                @SerializedName("away")
                val away: Away? = Away(),
                @SerializedName("home")
                val home: Home? = Home()
            ) {
                @Serializable
                data class Away(
                    @SerializedName("id")
                    val id: Int? = 0,
                    @SerializedName("logo")
                    val logo: String? = "",
                    @SerializedName("name")
                    val name: String? = "",
                    @SerializedName("winner")
                    val winner: Boolean? = false
                )

                @Serializable
                data class Home(
                    @SerializedName("id")
                    val id: Int? = 0,
                    @SerializedName("logo")
                    val logo: String? = "",
                    @SerializedName("name")
                    val name: String? = "",
                    @SerializedName("winner")
                    val winner: Boolean? = false
                )
            }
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
        data class Predictions(
            @SerializedName("advice")
            val advice: String? = "",
            @SerializedName("goals")
            val goals: Goals? = Goals(),
            @SerializedName("percent")
            val percent: Percent? = Percent(),
            @SerializedName("under_over")
            val underOver: UnderOver? = UnderOver(),
            @SerializedName("win_or_draw")
            val winOrDraw: Boolean? = false,
            @SerializedName("winner")
            val winner: Winner? = Winner()
        ) {
            @Serializable
            data class Goals(
                @SerializedName("away")
                val away: String? = "",
                @SerializedName("home")
                val home: String? = ""
            )

            @Serializable
            data class Percent(
                @SerializedName("away")
                val away: String? = "",
                @SerializedName("draw")
                val draw: String? = "",
                @SerializedName("home")
                val home: String? = ""
            )

            @Serializable
            data class Winner(
                @SerializedName("comment")
                val comment: String? = "",
                @SerializedName("id")
                val id: Int? = 0,
                @SerializedName("name")
                val name: String? = ""
            )
        }

        @Serializable
        data class Teams(
            @SerializedName("away")
            val away: Away? = Away(),
            @SerializedName("home")
            val home: Home? = Home()
        ) {
            @Serializable
            data class Away(
                @SerializedName("id")
                val id: Int? = 0,
                @SerializedName("last_5")
                val last5: Last5? = Last5(),
                @SerializedName("league")
                val league: League? = League(),
                @SerializedName("logo")
                val logo: String? = "",
                @SerializedName("name")
                val name: String? = ""
            ) {
                @Serializable
                data class Last5(
                    @SerializedName("att")
                    val att: String? = "",
                    @SerializedName("def")
                    val def: String? = "",
                    @SerializedName("form")
                    val form: String? = "",
                    @SerializedName("goals")
                    val goals: Goals? = Goals(),
                    @SerializedName("played")
                    val played: Int? = 0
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
                            @SerializedName("average")
                            val average: String? = "",
                            @SerializedName("total")
                            val total: Int? = 0
                        )

                    }
                }

                @Serializable
                data class League(
                    @SerializedName("biggest")
                    val biggest: Biggest? = Biggest(),
                    @SerializedName("cards")
                    val cards: Cards? = Cards(),
                    @SerializedName("clean_sheet")
                    val cleanSheet: CleanSheet? = CleanSheet(),
                    @SerializedName("failed_to_score")
                    val failedToScore: FailedToScore? = FailedToScore(),
                    @SerializedName("fixtures")
                    val fixtures: Fixtures? = Fixtures(),
                    @SerializedName("form")
                    val form: String? = "",
                    @SerializedName("goals")
                    val goals: Goals? = Goals(),
                    @SerializedName("penalty")
                    val penalty: Penalty? = Penalty()
                ) {
                    @Serializable
                    data class Biggest(
                        @SerializedName("goals")
                        val goals: Goals? = Goals(),
                        @SerializedName("loses")
                        val loses: Loses? = Loses(),
                        @SerializedName("streak")
                        val streak: Streak? = Streak(),
                        @SerializedName("wins")
                        val wins: Wins? = Wins()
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
                        data class Loses(
                            @SerializedName("away")
                            val away: String? = "",
                            @SerializedName("home")
                            val home: String? = ""
                        )

                        @Serializable
                        data class Streak(
                            @SerializedName("draws")
                            val draws: Int? = 0,
                            @SerializedName("loses")
                            val loses: Int? = 0,
                            @SerializedName("wins")
                            val wins: Int? = 0
                        )

                        @Serializable
                        data class Wins(
                            @SerializedName("away")
                            val away: String? = "",
                            @SerializedName("home")
                            val home: String? = ""
                        )
                    }

                    @Serializable
                    data class Cards(
                        @SerializedName("red")
                        val red: Red? = Red(),
                        @SerializedName("yellow")
                        val yellow: Yellow? = Yellow()
                    ) {
                        @Serializable
                        data class Red(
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
                        data class Yellow(
                            @SerializedName("0-15")
                            val x015: X015? = X015(),
                            @SerializedName("106-120")
                            val x106120: X015? = X015(),
                            @SerializedName("16-30")
                            val x1630:  X015? = X015(),
                            @SerializedName("31-45")
                            val x3145:  X015? = X015(),
                            @SerializedName("46-60")
                            val x4660:  X015? = X015(),
                            @SerializedName("61-75")
                            val x6175: X015? = X015(),
                            @SerializedName("76-90")
                            val x7690:  X015? = X015(),
                            @SerializedName("91-105")
                            val x91105:  X015? = X015(),
                        )
                    }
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

                    data class FailedToScore(
                        @SerializedName("away")
                        val away: Int? = 0,
                        @SerializedName("home")
                        val home: Int? = 0,
                        @SerializedName("total")
                        val total: Int? = 0
                    )
                    @Serializable
                    data class Fixtures(
                        @SerializedName("draws")
                        val draws: Draws? = Draws(),
                        @SerializedName("loses")
                        val loses: Loses? = Loses(),
                        @SerializedName("played")
                        val played: Played? = Played(),
                        @SerializedName("wins")
                        val wins: Wins? = Wins()
                    ) {
                        @Serializable
                        data class Draws(
                            @SerializedName("away")
                            val away: Int? = 0,
                            @SerializedName("home")
                            val home: Int? = 0,
                            @SerializedName("total")
                            val total: Int? = 0
                        )
                        @Serializable
                        data class Loses(
                            @SerializedName("away")
                            val away: Int? = 0,
                            @SerializedName("home")
                            val home: Int? = 0,
                            @SerializedName("total")
                            val total: Int? = 0
                        )
                        @Serializable
                        data class Played(
                            @SerializedName("away")
                            val away: Int? = 0,
                            @SerializedName("home")
                            val home: Int? = 0,
                            @SerializedName("total")
                            val total: Int? = 0
                        )
                        @Serializable
                        data class Wins(
                            @SerializedName("away")
                            val away: Int? = 0,
                            @SerializedName("home")
                            val home: Int? = 0,
                            @SerializedName("total")
                            val total: Int? = 0
                        )
                    }
                    @Serializable
                    data class Goals(
                        @SerializedName("against")
                        val against: Against? = Against(),
                        @SerializedName("for")
                        val forX: For? = For()
                    ) {
                        @Serializable

                        data class Against(
                            @SerializedName("average")
                            val average: Average? = Average(),
                            @SerializedName("minute")
                            val minute: Minute? = Minute(),
                            @SerializedName("total")
                            val total: Total? = Total(),
                            @SerializedName("under_over")
                            val underOver: UnderOver? = UnderOver()
                        ) {
                            @Serializable

                            data class Average(
                                @SerializedName("away")
                                val away: String? = "",
                                @SerializedName("home")
                                val home: String? = "",
                                @SerializedName("total")
                                val total: String? = ""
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
                                val x91105: X015? = X015(),
                            )
                            @Serializable
                            data class Total(
                                @SerializedName("away")
                                val away: Int? = 0,
                                @SerializedName("home")
                                val home: Int? = 0,
                                @SerializedName("total")
                                val total: Int? = 0
                            )
                        }

                        @Serializable
                        data class For(
                            @SerializedName("average")
                            val average: Average? = Average(),
                            @SerializedName("minute")
                            val minute: Minute? = Minute(),
                            @SerializedName("total")
                            val total: Total? = Total(),
                            @SerializedName("under_over")
                            val underOver: UnderOver? = UnderOver()
                        ) {
                            @Serializable
                            data class Average(
                                @SerializedName("away")
                                val away: String? = "",
                                @SerializedName("home")
                                val home: String? = "",
                                @SerializedName("total")
                                val total: String? = ""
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
                            data class Total(
                                @SerializedName("away")
                                val away: Int? = 0,
                                @SerializedName("home")
                                val home: Int? = 0,
                                @SerializedName("total")
                                val total: Int? = 0
                            )

                        }
                    }

                    @Serializable
                    data class Penalty(
                        @SerializedName("missed")
                        val missed: Missed? = Missed(),
                        @SerializedName("scored")
                        val scored: Missed? = Missed(),
                        @SerializedName("total")
                        val total: Int? = 0
                    ) {
                        @Serializable
                        data class Missed(
                            @SerializedName("percentage")
                            val percentage: String? = "",
                            @SerializedName("total")
                            val total: Int? = 0
                        )
                    }
                }
            }
            @Serializable
            data class Home(
                @SerializedName("id")
                val id: Int? = 0,
                @SerializedName("last_5")
                val last5: Last5? = Last5(),
                @SerializedName("league")
                val league: League? = League(),
                @SerializedName("logo")
                val logo: String? = "",
                @SerializedName("name")
                val name: String? = ""
            ) {
                @Serializable
                data class Last5(
                    @SerializedName("att")
                    val att: String? = "",
                    @SerializedName("def")
                    val def: String? = "",
                    @SerializedName("form")
                    val form: String? = "",
                    @SerializedName("goals")
                    val goals: Goals? = Goals(),
                    @SerializedName("played")
                    val played: Int? = 0
                ) {
                    @Serializable
                    data class Goals(
                        @SerializedName("against")
                        val against: Against? = Against(),
                        @SerializedName("for")
                        val forX: For? = For()
                    ) {
                        @Serializable
                        data class Against(
                            @SerializedName("average")
                            val average: String? = "",
                            @SerializedName("total")
                            val total: Int? = 0
                        )
                        @Serializable
                        data class For(
                            @SerializedName("average")
                            val average: String? = "",
                            @SerializedName("total")
                            val total: Int? = 0
                        )
                    }
                }
                @Serializable
                data class League(
                    @SerializedName("biggest")
                    val biggest: Biggest? = Biggest(),
                    @SerializedName("cards")
                    val cards: Cards? = Cards(),
                    @SerializedName("clean_sheet")
                    val cleanSheet: CleanSheet? = CleanSheet(),
                    @SerializedName("failed_to_score")
                    val failedToScore: FailedToScore? = FailedToScore(),
                    @SerializedName("fixtures")
                    val fixtures: Fixtures? = Fixtures(),
                    @SerializedName("form")
                    val form: String? = "",
                    @SerializedName("goals")
                    val goals: Goals? = Goals(),
                    @SerializedName("penalty")
                    val penalty: Penalty? = Penalty()
                ) {
                    @Serializable
                    data class Biggest(
                        @SerializedName("goals")
                        val goals: Goals? = Goals(),
                        @SerializedName("loses")
                        val loses: Loses? = Loses(),
                        @SerializedName("streak")
                        val streak: Streak? = Streak(),
                        @SerializedName("wins")
                        val wins: Loses? = Loses()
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
                        data class Loses(
                            @SerializedName("away")
                            val away: String? = "",
                            @SerializedName("home")
                            val home: String? = ""
                        )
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
                        val red: Red? = Red(),
                        @SerializedName("yellow")
                        val yellow: Red? = Red()
                    ) {
                        @Serializable
                        data class Red(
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

                    }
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
                    data class FailedToScore(
                        @SerializedName("away")
                        val away: Int? = 0,
                        @SerializedName("home")
                        val home: Int? = 0,
                        @SerializedName("total")
                        val total: Int? = 0
                    )
                    @Serializable
                    data class Fixtures(
                        @SerializedName("draws")
                        val draws: Draws? = Draws(),
                        @SerializedName("loses")
                        val loses: Draws? = Draws(),
                        @SerializedName("played")
                        val played: Draws? = Draws(),
                        @SerializedName("wins")
                        val wins: Draws? = Draws()
                    ) {
                        @Serializable
                        data class Draws(
                            @SerializedName("away")
                            val away: Int? = 0,
                            @SerializedName("home")
                            val home: Int? = 0,
                            @SerializedName("total")
                            val total: Int? = 0
                        )


                    }

                    @Serializable
                    data class Goals(
                        @SerializedName("against")
                        val against: Against? = Against(),
                        @SerializedName("for")
                        val forX: For? = For()
                    ) {
                        @Serializable
                        data class Against(
                            @SerializedName("average")
                            val average: Average? = Average(),
                            @SerializedName("minute")
                            val minute: Minute? = Minute(),
                            @SerializedName("total")
                            val total: Total? = Total(),
                            @SerializedName("under_over")
                            val underOver: UnderOver? = UnderOver()
                        ) {
                            @Serializable
                            data class Average(
                                @SerializedName("away")
                                val away: String? = "",
                                @SerializedName("home")
                                val home: String? = "",
                                @SerializedName("total")
                                val total: String? = ""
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
                            data class Total(
                                @SerializedName("away")
                                val away: Int? = 0,
                                @SerializedName("home")
                                val home: Int? = 0,
                                @SerializedName("total")
                                val total: Int? = 0
                            )

                        }
                        @Serializable
                        data class For(
                            @SerializedName("average")
                            val average: Average? = Average(),
                            @SerializedName("minute")
                            val minute: Minute? = Minute(),
                            @SerializedName("total")
                            val total: Total? = Total(),
                            @SerializedName("under_over")
                            val underOver: UnderOver? = UnderOver()
                        ) {
                            @Serializable
                            data class Average(
                                @SerializedName("away")
                                val away: String? = "",
                                @SerializedName("home")
                                val home: String? = "",
                                @SerializedName("total")
                                val total: String? = ""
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
                            data class Total(
                                @SerializedName("away")
                                val away: Int? = 0,
                                @SerializedName("home")
                                val home: Int? = 0,
                                @SerializedName("total")
                                val total: Int? = 0
                            )

                        }
                    }

                    @Serializable
                    data class Penalty(
                        @SerializedName("missed")
                        val missed: X015? = X015(),
                        @SerializedName("scored")
                        val scored: X015? = X015(),
                        @SerializedName("total")
                        val total: Int? = 0
                    )
                }
            }
        }
    }
}

@Serializable
data class UnderOver(
    @SerializedName("0.5")
    val _05: UnderOverItem? = UnderOverItem(),
    @SerializedName("1.5")
    val _15: UnderOverItem? = UnderOverItem(),
    @SerializedName("2.5")
    val _25: UnderOverItem? = UnderOverItem(),
    @SerializedName("3.5")
    val _35: UnderOverItem? = UnderOverItem(),
    @SerializedName("4.5")
    val _45: UnderOverItem? = UnderOverItem()
)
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
