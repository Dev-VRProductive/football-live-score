package com.football.data.repository.datastore

import com.football.model.Leagues
import com.football.model.PlayerSquad
import com.football.model.Teams
import kotlinx.coroutines.flow.Flow

interface DataStoreRepository {

    suspend fun getTeamInfo(teamId:String):Flow<Teams?>
    suspend fun saveTeamInfo(team:Teams)

    suspend fun saveLeagues(leagues:Leagues)
    suspend fun getLeagues():Flow<Leagues>
    suspend fun getLong(key:String):Flow<Long>
    suspend fun getString(key:String):Flow<String>
    suspend fun setValue(key:String, value:Any)

    suspend fun getTimeStamp(key:String):Flow<Long>
    suspend fun setTimeStamp(key: String)

    suspend fun getTeamSquadInfo(teamId:String):Flow<PlayerSquad?>
    suspend fun saveTeamSquadInfo(team:PlayerSquad)
}