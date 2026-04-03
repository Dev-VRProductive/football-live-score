package com.football.model

data class AdUnit(
    val adUnit: String = "",
    val key: String = "",
    val adType: String = "BANNER",
    val refreshRate: Int = 0,
    val secondaryValue: String? = null,
    val mediators: List<AdMediator> = emptyList()
)

data class AdMediator(
    val id: String,
    val unitId: String,
    val role: String,
    val priority: Int,
    val isBidding: Boolean
)
