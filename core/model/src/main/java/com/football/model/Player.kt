package com.football.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable


@Serializable
data class Player(
    @SerializedName("grid") val grid: String? = "",
    @SerializedName("reason") val reason: String? = "",
    @SerializedName("type") val type: String? = "",
    @SerializedName("number") var number: Int? = null,
    @SerializedName("pos") val pos: String? = "",
    @SerializedName("position") val position: String? = null,
    @SerializedName("age")
    val age: Int? = 0,
    @SerializedName("birth")
    val birth: Birth? = Birth(),
    @SerializedName("firstname")
    val firstname: String? = "",
    @SerializedName("height")
    val height: String? = "",
    @SerializedName("id")
    val id: Int? = 0,
    @SerializedName("injured")
    val injured: Boolean? = false,
    @SerializedName("lastname")
    val lastname: String? = "",
    @SerializedName("name")
    val name: String? = "",
    @SerializedName("nationality")
    val nationality: String? = "",
    @SerializedName("photo")
    var photo: String? = null,
    @SerializedName("weight")
    val weight: String? = ""
) {
    @Serializable
    data class Birth(
        @SerializedName("country")
        val country: String? = "",
        @SerializedName("date")
        val date: String? = "",
        @SerializedName("place")
        val place: String? = ""
    )
}