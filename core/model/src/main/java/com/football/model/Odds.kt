package com.football.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Odds(
    @SerialName("response")
    val response: List<Response?>? = listOf()
) {
    @Serializable
    data class Response(
        @SerialName("bookmakers")
        val bookmakers: List<Bookmaker?>? = listOf(),
        @SerialName("fixture")
        val fixture: Fixture? = Fixture(),
        @SerialName("league")
        val league: League? = League(),
        @SerialName("update")
        val update: String? = ""
    ) {
        @Serializable
        data class Bookmaker(
            @SerialName("bets")
            val bets: List<Bet?>? = listOf(),
            @SerialName("id")
            val id: Int? = 0,
            @SerialName("name")
            val name: String? = ""
        ) {
            @Serializable
            data class Bet(
                @SerialName("id")
                val id: Int? = 0,
                @SerialName("name")
                val name: String? = "",
                @SerialName("values")
                val values: List<Value?>? = listOf()
            ) {
                @Serializable
                data class Value(
                    @SerialName("odd")
                    val odd: String? = "",
                    @SerialName("value")
                    val value: String? = ""
                )
            }
        }

        @Serializable
        data class Fixture(
            @SerialName("date")
            val date: String? = "",
            @SerialName("id")
            val id: Int? = 0,
            @SerialName("timestamp")
            val timestamp: Int? = 0,
            @SerialName("timezone")
            val timezone: String? = ""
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
            @SerialName("season")
            val season: Int? = 0
        )
    }
}
