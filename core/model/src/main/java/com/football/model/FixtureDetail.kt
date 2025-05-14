package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class FixtureDetail(
    @SerializedName("response")
    val response: List<Response?>? = listOf(),
) {

    @Serializable
    data class Response(
        @SerializedName("events")
        var events: List<Event?>? = listOf(),
        @SerializedName("fixture")
        val fixture: Fixture? = Fixture(),
        @SerializedName("goals")
        val goals: Goals? = Goals(),
        @SerializedName("league")
        val league: League? = League(),
        @SerializedName("lineups")
        val lineups: List<Lineup?>? = listOf(),
        @SerializedName("players")
        val players: List<MatchPlayer?>? = listOf(),
        @SerializedName("score")
        val score: Score? = Score(),
        @SerializedName("statistics")
        val statistics: List<Statistic?>? = listOf(),
        @SerializedName("teams")
        val teams: Teams? = Teams(),
        var totalGroundRow: Int = 0
    ) {
        @Serializable
        data class Event(
            @SerializedName("assist")
            val assist: Assist? = Assist(),
            @SerializedName("comments")
            val comments: String? = "",
            @SerializedName("detail")
            val detail: String? = "",
            @SerializedName("player")
            var player: Player? = Player(),
            @SerializedName("team")
            val team: Team? = Team(),
            @SerializedName("time")
            val time: Time? = Time(),
            @SerializedName("type")
            val type: String? = ""
        ) {
            @Serializable
            data class Assist(
                @SerializedName("id")
                override val id: Int? = 0,
                @SerializedName("name")
                override val name: String? = "",
                override val photo: String? = null
            ):PlayerInfo

            @Serializable
            data class Player(
                @SerializedName("id")
                override val id: Int? = 0,
                @SerializedName("name")
                override val name: String? = "",
                override var photo: String? = null
            ):PlayerInfo
            interface PlayerInfo {
                val id: Int?
                val name: String?
                val photo: String?
            }

            @Serializable
            data class Team(
                @SerializedName("id")
                val id: Int? = 0,
                @SerializedName("logo")
                val logo: String? = "",
                @SerializedName("name")
                val name: String? = ""
            )

            @Serializable
            data class Time(
                @SerializedName("elapsed")
                val elapsed: Int? = 0,
                @SerializedName("extra")
                val extra: Int? = 0
            )
        }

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
            val timestamp: Long? = 0,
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
                val extra: Int? = 0,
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
        data class Lineup(
            @SerializedName("coach")
            val coach: Coach? = Coach(),
            @SerializedName("formation")
            val formation: String? = null,
            @SerializedName("startXI")
            var startXI: List<StartXI?>? = listOf(),
            @SerializedName("substitutes")
            var substitutes: List<Substitute?>? = listOf(),
            @SerializedName("team")
            val team: Team? = Team()
        ) {
            @Serializable
            data class Coach(
                @SerializedName("id")
                val id: Int? = 0,
                @SerializedName("name")
                val name: String? = "",
                @SerializedName("photo")
                val photo: String? = ""
            )

            @Serializable
            data class StartXI(
                @SerializedName("player")
                var player: Player? = Player()
            ) {
                @Serializable
                data class Player(
                    @SerializedName("grid")
                    val grid: String? = "",
                    @SerializedName("id")
                    val id: Int? = 0,
                    @SerializedName("name")
                    val name: String? = "",
                    @SerializedName("number")
                    val number: Int? = 0,
                    @SerializedName("pos")
                    val pos: String? = "",
                    var photo: String? = "",
                    var rating: String? = "",
                    var injured: Boolean? = false,
                    var goals: Int? = 0,
                    var defended: Int? = 0,
                    var age: Int? = 34,
                    var country: String? = null,
                    var isCaptain: Boolean = false
                )
            }

            @Serializable
            data class Substitute(
                @SerializedName("player")
                var player: Player? = Player()
            ) {
                @Serializable
                data class Player(
                    @SerializedName("grid")
                    val grid: String? = "",
                    @SerializedName("id")
                    val id: Int? = 0,
                    @SerializedName("name")
                    val name: String? = "",
                    @SerializedName("number")
                    val number: Int? = 0,
                    @SerializedName("pos")
                    val pos: String? = "",
                    val photo: String? = "",
                    val team: String? = ""
                )
            }

            @Serializable
            data class Team(
                @SerializedName("colors")
                val colors: Colors? = Colors(),
                @SerializedName("id")
                val id: Int? = 0,
                @SerializedName("logo")
                val logo: String? = "",
                @SerializedName("name")
                val name: String? = ""
            ) {
                @Serializable
                data class Colors(
                    @SerializedName("goalkeeper")
                    val goalkeeper: Goalkeeper? = Goalkeeper(),
                    @SerializedName("player")
                    val player: Goalkeeper? = Goalkeeper()
                ) {
                    @Serializable
                    data class Goalkeeper(
                        @SerializedName("border")
                        val border: String? = "",
                        @SerializedName("number")
                        val number: String? = "",
                        @SerializedName("primary")
                        val primary: String? = ""
                    )

                }
            }
        }

        @Serializable
        data class MatchPlayer(
            @SerializedName("players")
            var players: List<PlayerItem?>? = listOf(),
            @SerializedName("team")
            val team: Team? = Team()
        ) {
            @Serializable
            data class PlayerItem(
                @SerializedName("player")
                var player: Player? = Player(),
                @SerializedName("statistics")
                val statistics: List<Statistic?>? = listOf()
            ) {

                @Serializable
                data class Statistic(
                    @SerializedName("cards")
                    val cards: Cards? = Cards(),
                    @SerializedName("dribbles")
                    val dribbles: Dribbles? = Dribbles(),
                    @SerializedName("duels")
                    val duels: Duels? = Duels(),
                    @SerializedName("fouls")
                    val fouls: Fouls? = Fouls(),
                    @SerializedName("games")
                    val games: Games? = Games(),
                    @SerializedName("goals")
                    val goals: Goals? = Goals(),
                    @SerializedName("offsides")
                    val offsides: Int? = 0,
                    @SerializedName("passes")
                    val passes: Passes? = Passes(),
                    @SerializedName("penalty")
                    val penalty: Penalty? = Penalty(),
                    @SerializedName("shots")
                    val shots: Shots? = Shots(),
                    @SerializedName("tackles")
                    val tackles: Tackles? = Tackles()
                ) {
                    @Serializable
                    data class Cards(
                        @SerializedName("red")
                        val red: Int? = 0,
                        @SerializedName("yellow")
                        val yellow: Int? = 0
                    )

                    @Serializable
                    data class Dribbles(
                        @SerializedName("attempts")
                        val attempts: Int? = 0,
                        @SerializedName("past")
                        val past: Int? = 0,
                        @SerializedName("success")
                        val success: Int? = 0
                    )

                    @Serializable
                    data class Duels(
                        @SerializedName("total")
                        val total: Int? = 0,
                        @SerializedName("won")
                        val won: Int? = 0
                    )

                    @Serializable
                    data class Fouls(
                        @SerializedName("committed")
                        val committed: Int? = 0,
                        @SerializedName("drawn")
                        val drawn: Int? = 0
                    )

                    @Serializable
                    data class Games(
                        @SerializedName("captain")
                        val captain: Boolean? = false,
                        @SerializedName("minutes")
                        val minutes: Int? = 0,
                        @SerializedName("number")
                        val number: Int? = 0,
                        @SerializedName("position")
                        val position: String? = "",
                        @SerializedName("rating")
                        val rating: String? = "",
                        @SerializedName("substitute")
                        val substitute: Boolean? = false
                    )

                    @Serializable
                    data class Goals(
                        @SerializedName("assists")
                        val assists: Int? = 0,
                        @SerializedName("conceded")
                        val conceded: Int? = 0,
                        @SerializedName("saves")
                        val saves: Int? = 0,
                        @SerializedName("total")
                        val total: Int? = 0
                    )

                    @Serializable
                    data class Passes(
                        @SerializedName("accuracy")
                        val accuracy: String? = "",
                        @SerializedName("key")
                        val key: Int? = 0,
                        @SerializedName("total")
                        val total: Int? = 0
                    )

                    @Serializable
                    data class Penalty(
                        @SerializedName("commited")
                        val commited: Int? = 0,
                        @SerializedName("missed")
                        val missed: Int? = 0,
                        @SerializedName("saved")
                        val saved: Int? = 0,
                        @SerializedName("scored")
                        val scored: Int? = 0,
                        @SerializedName("won")
                        val won: Int? = 0
                    )

                    @Serializable
                    data class Shots(
                        @SerializedName("on")
                        val on: Int? = 0,
                        @SerializedName("total")
                        val total: Int? = 0
                    )

                    @Serializable
                    data class Tackles(
                        @SerializedName("blocks")
                        val blocks: Int? = 0,
                        @SerializedName("interceptions")
                        val interceptions: Int? = 0,
                        @SerializedName("total")
                        val total: Int? = 0
                    )
                }
            }

            @Serializable
            data class Team(
                @SerializedName("id")
                val id: Int? = 0,
                @SerializedName("logo")
                val logo: String? = "",
                @SerializedName("name")
                val name: String? = "",
                @SerializedName("update")
                val update: String? = ""
            )
        }

        @Serializable
        data class Score(
            @SerializedName("extratime")
            val extratime: Halftime? = Halftime(),
            @SerializedName("fulltime")
            val fulltime: Halftime? = Halftime(),
            @SerializedName("halftime")
            val halftime: Halftime? = Halftime(),
            @SerializedName("penalty")
            val penalty: Halftime? = Halftime()
        ) {
            @Serializable
            data class Halftime(
                @SerializedName("away")
                val away: Int? = 0,
                @SerializedName("home")
                val home: Int? = 0
            )

        }

        @Serializable
        data class Statistic(
            @SerializedName("statistics")
            val statistics: List<Statistic?>? = listOf(),
            @SerializedName("team")
            val team: Team? = Team()
        ) {
            @Serializable
            data class Statistic(
                @SerializedName("type")
                val type: String? = "",
                @SerializedName("value")
                val value: String? = ""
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
        data class Teams(
            @SerializedName("away")
            val away: Away? = Away(),
            @SerializedName("home")
            val home: Away? = Away()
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

        }
    }
}