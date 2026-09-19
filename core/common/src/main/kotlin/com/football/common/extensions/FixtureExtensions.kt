package com.football.common.extensions

import com.football.model.FixtureDetail

fun FixtureDetail.Response.getDeeplink(): String {
    return "format11://fixture?matchId=${fixture?.id}&teamId1=${teams?.home?.id}&teamId2=${teams?.away?.id}&team1Name=${teams?.home?.name}&team2Name=${teams?.away?.name}&team1Logo=${teams?.home?.logo}&team2Logo=${teams?.away?.logo}"
}