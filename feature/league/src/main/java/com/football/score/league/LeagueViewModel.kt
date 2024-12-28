package com.football.score.league

import androidx.activity.result.launch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.common.result.Result
import com.football.domain.domain.LeagueUseCase
import com.football.model.League
import com.football.model.Leagues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LeagueViewModel @Inject constructor(private val leagueUseCase: LeagueUseCase): ViewModel() {

    private val _leagues = MutableStateFlow<List<Leagues.Response?>?>(emptyList())
    val leagues: StateFlow<List<Leagues.Response?>?> = _leagues

     fun fetchLeagues() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                leagueUseCase.getLeagues(hashMapOf()).collectLatest {
                    when(it){
                        is Result.Error -> {

                        }
                        is Result.Loading -> {

                        }
                        is Result.Success -> {
                            _leagues.value =it.data.response

                        }
                    }

                }
            } catch (e: Exception) {
                // Handle the error, e.g., log it, show a message to the user
                println("Error fetching leagues: ${e.message}")
                // You might want to update the StateFlow with an error state
                // _leagues.value = ErrorState(e)
            }
        }
    }

}