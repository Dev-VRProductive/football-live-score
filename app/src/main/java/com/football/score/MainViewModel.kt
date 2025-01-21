package com.football.score

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.data.repository.datastore.DataStoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(private val dataStoreRepository: DataStoreRepository) : ViewModel(){
    val userConfig = dataStoreRepository.getAppLanguage().map {
        MainActivityUiState.Success(it)
    }.stateIn(
        scope = viewModelScope,
        initialValue = MainActivityUiState.Loading,
        started = SharingStarted.WhileSubscribed(5_000),
    )
    sealed interface MainActivityUiState {

        data object Loading : MainActivityUiState

        data class Success(val language: String) :
           MainActivityUiState {
            override val shouldDisableDynamicTheming = true

            override val shouldUseAndroidTheme: Boolean = true

            override val appLanguage: String
                get() =language

        }
        /**
         * Returns `true` if the state wasn't loaded yet and it should keep showing the splash screen.
         */
        fun shouldKeepSplashScreen() = this is Loading

        /**
         * Returns `true` if the dynamic color is disabled.
         */
        val shouldDisableDynamicTheming: Boolean get() = true

        /**
         * Returns `true` if the Android theme should be used.
         */
        val shouldUseAndroidTheme: Boolean get() = false

        val appLanguage: String get() = ""


        /**
         * Returns `true` if dark theme should be used.
         */
        fun getAppLanguage(appLanguage: String) = appLanguage
    }
}