package com.football.data.util

data class InAppUpdateConfig(
    val targetFlexibleVersion: Long,
    val targetForcedVersion: Long,
    val updateType: String,
    val inAppUpdateEnable: Boolean
)
