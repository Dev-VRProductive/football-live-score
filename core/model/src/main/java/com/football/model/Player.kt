package com.football.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class Player(
    @SerialName("grid") val grid: String? = "",
    @SerialName("reason") val reason: String? = "",
    @SerialName("type") val type: String? = "",
    @SerialName("number") var number: Int? = null,
    @SerialName("pos") val pos: String? = "",
    @SerialName("position") val position: String? = null,
    @SerialName("age")
    val age: Int? = 0,
    @SerialName("birth")
    val birth: Birth? = Birth(),
    @SerialName("firstname")
    val firstname: String? = "",
    @SerialName("height")
    val height: String? = "",
    @SerialName("id")
    val id: Int? = 0,
    @SerialName("injured")
    val injured: Boolean? = false,
    @SerialName("lastname")
    val lastname: String? = "",
    @SerialName("name")
    val name: String? = "",
    @SerialName("nationality")
    val nationality: String? = "",
    @SerialName("photo")
    var photo: String? = null,
    @SerialName("weight")
    val weight: String? = ""
) {
    @Serializable
    data class Birth(
        @SerialName("country")
        val country: String? = "",
        @SerialName("date")
        val date: String? = "",
        @SerialName("place")
        val place: String? = ""
    )
}