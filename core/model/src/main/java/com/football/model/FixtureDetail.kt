package com.football.model

import androidx.compose.runtime.Immutable
import com.football.model.util.StringOrIntSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FixtureDetail(
    @SerialName("response")
    val response: List<Response?>? = listOf(),
) {

    @Immutable
    @Serializable
    data class Response(
        @SerialName("events")
        var events: List<Event?>? = listOf(),
        @SerialName("fixture")
        val fixture: Fixture? = Fixture(),
        @SerialName("goals")
        val goals: Goals? = Goals(),
        @SerialName("league")
        val league: League? = League(),
        @SerialName("lineups")
        val lineups: List<Lineup?>? = listOf(),
        @SerialName("players")
        val players: List<MatchPlayer?>? = listOf(),
        @SerialName("score")
        val score: Score? = Score(),
        @SerialName("statistics")
        val statistics: List<Statistic?>? = listOf(),
        @SerialName("teams")
        val teams: Teams? = Teams(),
        var totalGroundRow: Int = 0
    ) {
        @Immutable
        @Serializable
        data class Event(
            @SerialName("assist")
            val assist: Assist? = Assist(),
            @SerialName("comments")
            val comments: String? = "",
            @SerialName("detail")
            val detail: String? = "",
            @SerialName("player")
            var player: Player? = Player(),
            @SerialName("team")
            val team: Team? = Team(),
            @SerialName("time")
            val time: Time? = Time(),
            @SerialName("type")
            val type: String? = ""
        ) {
            @Serializable
            data class Assist(
                @SerialName("id")
                override val id: Int? = 0,
                @SerialName("name")
                override val name: String? = "",
                override val photo: String? = null
            ):PlayerInfo

            @Serializable
            data class Player(
                @SerialName("id")
                override val id: Int? = 0,
                @SerialName("name")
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
                @SerialName("id")
                val id: Int? = 0,
                @SerialName("logo")
                val logo: String? = "",
                @SerialName("name")
                val name: String? = ""
            )

            @Serializable
            data class Time(
                @SerialName("elapsed")
                val elapsed: Int? = 0,
            @Serializable(with = StringOrIntSerializer::class)
            @SerialName("extra")
            val extra: String? = "0"
            )
        }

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
            val timestamp: Long? = 0,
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
                val extra: String? = "0",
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
        data class Lineup(
            @SerialName("coach")
            val coach: Coach? = Coach(),
            @SerialName("formation")
            val formation: String? = null,
            @SerialName("startXI")
            var startXI: List<StartXI?>? = listOf(),
            @SerialName("substitutes")
            var substitutes: List<Substitute?>? = listOf(),
            @SerialName("team")
            val team: Team? = Team()
        ) {
            @Serializable
            data class Coach(
                @SerialName("id")
                val id: Int? = 0,
                @SerialName("name")
                val name: String? = "",
                @SerialName("photo")
                val photo: String? = ""
            )

            @Serializable
            data class StartXI(
                @SerialName("player")
                var player: Player? = Player()
            ) {
                @Serializable
                data class Player(
                    @SerialName("grid")
                    val grid: String? = "",
                    @SerialName("id")
                    val id: Int? = 0,
                    @SerialName("name")
                    val name: String? = "",
                    @SerialName("number")
                    val number: Int? = 0,
                    @SerialName("pos")
                    val pos: String? = "",
                    var photo: String? = "",
                    @Serializable(with = StringOrIntSerializer::class)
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
                @SerialName("player")
                var player: Player? = Player()
            ) {
                @Serializable
                data class Player(
                    @SerialName("grid")
                    val grid: String? = "",
                    @SerialName("id")
                    val id: Int? = 0,
                    @SerialName("name")
                    val name: String? = "",
                    @SerialName("number")
                    val number: Int? = 0,
                    @SerialName("pos")
                    val pos: String? = "",
                    val photo: String? = "",
                    val team: String? = ""
                )
            }

            @Serializable
            data class Team(
                @SerialName("colors")
                val colors: Colors? = Colors(),
                @SerialName("id")
                val id: Int? = 0,
                @SerialName("logo")
                val logo: String? = "",
                @SerialName("name")
                val name: String? = ""
            ) {
                @Serializable
                data class Colors(
                    @SerialName("goalkeeper")
                    val goalkeeper: Goalkeeper? = Goalkeeper(),
                    @SerialName("player")
                    val player: Goalkeeper? = Goalkeeper()
                ) {
                    @Serializable
                    data class Goalkeeper(
                        @SerialName("border")
                        val border: String? = "",
                        @SerialName("number")
                        val number: String? = "",
                        @SerialName("primary")
                        val primary: String? = ""
                    )

                }
            }
        }

        @Serializable
        data class MatchPlayer(
            @SerialName("players")
            var players: List<PlayerItem?>? = listOf(),
            @SerialName("team")
            val team: Team? = Team()
        ) {
            @Serializable
            data class PlayerItem(
                @SerialName("player")
                var player: Player? = Player(),
                @SerialName("statistics")
                val statistics: List<Statistic?>? = listOf()
            ) {

                @Serializable
                data class Statistic(
                    @SerialName("cards")
                    val cards: Cards? = Cards(),
                    @SerialName("dribbles")
                    val dribbles: Dribbles? = Dribbles(),
                    @SerialName("duels")
                    val duels: Duels? = Duels(),
                    @SerialName("fouls")
                    val fouls: Fouls? = Fouls(),
                    @SerialName("games")
                    val games: Games? = Games(),
                    @SerialName("goals")
                    val goals: Goals? = Goals(),
                    @SerialName("offsides")
                    val offsides: Int? = 0,
                    @SerialName("passes")
                    val passes: Passes? = Passes(),
                    @SerialName("penalty")
                    val penalty: Penalty? = Penalty(),
                    @SerialName("shots")
                    val shots: Shots? = Shots(),
                    @SerialName("tackles")
                    val tackles: Tackles? = Tackles()
                ) {
                    @Serializable
                    data class Cards(
                        @SerialName("red")
                        val red: Int? = 0,
                        @SerialName("yellow")
                        val yellow: Int? = 0
                    )

                    @Serializable
                    data class Dribbles(
                        @SerialName("attempts")
                        val attempts: Int? = 0,
                        @SerialName("past")
                        val past: Int? = 0,
                        @SerialName("success")
                        val success: Int? = 0
                    )

                    @Serializable
                    data class Duels(
                        @SerialName("total")
                        val total: Int? = 0,
                        @SerialName("won")
                        val won: Int? = 0
                    )

                    @Serializable
                    data class Fouls(
                        @SerialName("committed")
                        val committed: Int? = 0,
                        @SerialName("drawn")
                        val drawn: Int? = 0
                    )

                    @Serializable
                    data class Games(
                        @SerialName("captain")
                        val captain: Boolean? = false,
                        @SerialName("minutes")
                        val minutes: Int? = 0,
                        @SerialName("number")
                        val number: Int? = 0,
                        @SerialName("position")
                        val position: String? = "",
                        @SerialName("rating")
                        @Serializable(with = StringOrIntSerializer::class)
                        val rating: String? = "",
                        @SerialName("substitute")
                        val substitute: Boolean? = false
                    )

                    @Serializable
                    data class Goals(
                        @SerialName("assists")
                        val assists: Int? = 0,
                        @SerialName("conceded")
                        val conceded: Int? = 0,
                        @SerialName("saves")
                        val saves: Int? = 0,
                        @SerialName("total")
                        val total: Int? = 0
                    )

                    @Serializable
                    data class Passes(
                        @SerialName("accuracy")
                        val accuracy: String? = "",
                        @SerialName("key")
                        val key: Int? = 0,
                        @SerialName("total")
                        val total: Int? = 0
                    )

                    @Serializable
                    data class Penalty(
                        @SerialName("commited")
                        val commited: Int? = 0,
                        @SerialName("missed")
                        val missed: Int? = 0,
                        @SerialName("saved")
                        val saved: Int? = 0,
                        @SerialName("scored")
                        val scored: Int? = 0,
                        @SerialName("won")
                        val won: Int? = 0
                    )

                    @Serializable
                    data class Shots(
                        @SerialName("on")
                        val on: Int? = 0,
                        @SerialName("total")
                        val total: Int? = 0
                    )

                    @Serializable
                    data class Tackles(
                        @SerialName("blocks")
                        val blocks: Int? = 0,
                        @SerialName("interceptions")
                        val interceptions: Int? = 0,
                        @SerialName("total")
                        val total: Int? = 0
                    )
                }
            }

            @Serializable
            data class Team(
                @SerialName("id")
                val id: Int? = 0,
                @SerialName("logo")
                val logo: String? = "",
                @SerialName("name")
                val name: String? = "",
                @SerialName("update")
                val update: String? = ""
            )
        }

        @Serializable
        data class Score(
            @SerialName("extratime")
            val extratime: Halftime? = Halftime(),
            @SerialName("fulltime")
            val fulltime: Halftime? = Halftime(),
            @SerialName("halftime")
            val halftime: Halftime? = Halftime(),
            @SerialName("penalty")
            val penalty: Halftime? = Halftime()
        ) {
            @Serializable
            data class Halftime(
                @SerialName("away")
                val away: Int? = 0,
                @SerialName("home")
                val home: Int? = 0
            )

        }

        @Serializable
        data class Statistic(
            @SerialName("statistics")
            val statistics: List<Statistic?>? = listOf(),
            @SerialName("team")
            val team: Team? = Team()
        ) {
                @Serializable
                data class Statistic(
                    @SerialName("type")
                    val type: String? = "",
                    @Serializable(with = StringOrIntSerializer::class)
                    @SerialName("value")
                    val value: String? = ""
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
                    @SerialName("logo")
                    val logo: String? = "",
                    @SerialName("name")
                    val name: String? = "",
                    @SerialName("winner")
                    val winner: Boolean? = false
                )

            }
        }
    }
