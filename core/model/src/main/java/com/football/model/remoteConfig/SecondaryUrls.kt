package com.football.model.remoteConfig


import com.google.gson.annotations.SerializedName

class SecondaryUrls : ArrayList<SecondaryUrl>()

data class SecondaryUrl(
    @SerializedName("url")
    val url: String?,
    @SerializedName("key")
    val key: String?,
)