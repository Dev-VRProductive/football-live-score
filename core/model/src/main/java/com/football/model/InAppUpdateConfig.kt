package com.football.model

data class InAppUpdateConfig(
    val targetFlexibleVersion: Long,
    val targetForcedVersion: Long,
    val updateType: String,
    val inAppUpdateEnable: Boolean
)