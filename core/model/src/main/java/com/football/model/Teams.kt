package com.football.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Teams(
    @SerializedName("response")
    val response: List<Response> = listOf(),
) {
    @Serializable
    data class Response(
        @SerializedName("team")
        val team: Team?=null,
        @SerializedName("venue")
        val venue: Venue?=null
    ) {
        @Serializable
        data class Team(
            @SerializedName("code")
            val code: String?="",
            @SerializedName("country")
            val country: String?="",
            @SerializedName("founded")
            val founded: Int?=-1,
            @SerializedName("id")
            val id: Int?=-1,
            @SerializedName("logo")
            val logo: String?="",
            @SerializedName("name")
            val name: String?="",
            @SerializedName("national")
            val national: Boolean?=false
        )
        @Serializable
        data class Venue(
            @SerializedName("address")
            val address: String?,
            @SerializedName("capacity")
            val capacity: Int?,
            @SerializedName("city")
            val city: String?,
            @SerializedName("id")
            val id: Int?,
            @SerializedName("image")
            val image: String?,
            @SerializedName("name")
            val name: String?,
            @SerializedName("surface")
            val surface: String?
        )
    }
}