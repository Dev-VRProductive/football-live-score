package com.football.score.matches.ui.list

import androidx.lifecycle.ViewModel
import com.football.domain.domain.MatchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class MatchViewModel @Inject constructor(private val matchUseCase: MatchUseCase) : ViewModel() {
    val dates = matchUseCase.get20Dates()


    fun getMatches(date: String) = matchUseCase.getFixtures(
        hashMapOf(
            "date" to date, "timezone" to ZoneId.systemDefault()
        )
    )


}