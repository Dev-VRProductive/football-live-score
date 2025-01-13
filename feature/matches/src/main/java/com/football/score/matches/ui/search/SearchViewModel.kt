package com.football.score.matches.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.football.common.extensions.SearchRoute
import com.football.common.result.Result
import com.football.domain.domain.LeagueUseCase
import com.football.domain.domain.PlayerUseCase
import com.football.domain.domain.TeamUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    val savedStateHandle: SavedStateHandle,
    private val leagueUseCase: LeagueUseCase,
    private val teamUseCase: TeamUseCase,
    private val playerUseCase: PlayerUseCase
) : ViewModel() {
    private var _items = MutableSharedFlow<List<Any?>>()
    val items: Flow<List<Any?>> get() = _items

    private var _error = MutableSharedFlow<Boolean>()
    val error: Flow<Boolean> get() = _error

    val search= savedStateHandle.toRoute<SearchRoute>()
    fun searchLeague(league: String) {
        viewModelScope.launch {
            if (league.isNotEmpty() && league.length > 3) {
                leagueUseCase.getLeagues(hashMapOf("search" to league)).collectLatest {

                    when(it){
                        is Result.Error -> {
                            _error.emit(true)
                        }

                        is Result.Loading -> {

                        }
                        is Result.Success -> {
                            it.data.response?.let {
                                it1 -> _items.emit(it1)
                                _error.emit(false)

                            }
                        }
                    }


                }
            } else {
                _items.emit(emptyList())

            }

        }

    }

    fun searchTeam(team: String) {
        viewModelScope.launch {
            if (team.isNotEmpty() && team.length > 3) {
                teamUseCase.getTeams(hashMapOf("search" to team)).collectLatest {
                    when (it) {
                        is Result.Success -> {
                            val response = it.data.response
                            if (response?.isEmpty() == true) {
                                _error.emit(true)

                            } else {
                                _items.emit(response!!)
                                _error.emit(false)
                            }

                        }

                        is Result.Error -> {
                            _error.emit(true)
                        }

                        is Result.Loading -> {

                        }
                    }
                }
            } else {
                _items.emit(emptyList())

            }

        }

    }

    fun searchPlayer(player: String) {
        viewModelScope.launch {
            if (player.isNotEmpty() && player.length > 3) {

                playerUseCase.getProfile(hashMapOf("search" to player)).collectLatest {
                    when (it) {
                        is Result.Success -> {
                            val response = it.data.response
                            if (response?.isEmpty() == true) {
                                _error.emit(true)

                            } else {
                                _items.emit(response!!)
                                _error.emit(false)
                            }

                        }

                        is Result.Error -> {
                            _error.emit(true)
                        }

                        is Result.Loading -> {

                        }
                    }
                }
            } else {
                _items.emit(emptyList())
                //  _error.emit(false)
            }

        }

    }

    fun getType(type: String, chipItems: List<String>):String{
        return when(type){
            "Teams"-> chipItems.first()
            "Leagues"->chipItems[1]
            else -> chipItems[2]
        }
    }
}
