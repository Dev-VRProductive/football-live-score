package com.football.data.util

data class InAppUpdateConfig(
    val targetVersion: Long,
    val updateType: String,
    val inAppUpdateEnable: Boolean
)
