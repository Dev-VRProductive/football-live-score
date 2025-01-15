package com.football.score

import androidx.lifecycle.ViewModel
import com.football.data.repository.datastore.DataStoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(private val dataStoreRepository: DataStoreRepository) : ViewModel(){
    suspend fun getAppLanguage() = dataStoreRepository.getAppLanguage()

}