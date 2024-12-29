package com.football.data.repository.datastore

import com.football.model.Leagues
import com.football.model.Teams
import kotlinx.coroutines.flow.Flow

interface DataStoreRepository {

    suspend fun getTeamInfo(teamId:String):Flow<Teams?>
    suspend fun saveTeamInfo(team:Teams)

    suspend fun saveLeagues(leagues:Leagues)
    suspend fun getLeagues():Flow<Leagues>
    suspend fun getApiCallInterval(key:String):Flow<Long>
    suspend fun setApiCallInterval(key:String,value:Long)

    suspend fun getTimeStamp(key:String):Flow<Long>
    suspend fun setTimeStamp(key: String)
}