package com.football.score.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.data.repository.datastore.DataStoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(private val dataStoreRepository: DataStoreRepository) : ViewModel() {


    fun saveLanguage(en: String) = viewModelScope.launch {
        dataStoreRepository.saveLanguage(en)
    }
    fun saveTheme(theme: String) = viewModelScope.launch {
        dataStoreRepository.saveTheme(theme)

    }

    suspend fun getAppConfiguration() = dataStoreRepository.getAppConfiguration()
}