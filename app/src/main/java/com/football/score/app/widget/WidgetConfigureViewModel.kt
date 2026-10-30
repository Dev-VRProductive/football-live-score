package com.football.score.app.widget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.common.extensions.recordException
import com.football.common.result.Result
import com.football.domain.domain.MatchUseCase
import com.football.model.Fixtures
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

sealed interface WidgetConfigureUiIntent {
    data object LoadMatches : WidgetConfigureUiIntent
}

/**
 * Backs [WidgetConfigureActivity] — the picker shown when a widget is added straight from the
 * system's own "Widgets" tray. Delegates fixture retrieval and fallback to [MatchUseCase].
 */
@HiltViewModel
class WidgetConfigureViewModel @Inject constructor(
    private val matchUseCase: MatchUseCase
) : ViewModel() {

    private val errorHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "WidgetConfigureViewModel coroutine error")
        throwable.recordException()
        _matches.value = Result.Error(Exception(throwable))
    }

    private val _matches = MutableStateFlow<Result<List<Fixtures.Response>>>(Result.Loading())
    val matches = _matches.asStateFlow()

    init {
        loadMatches()
    }

    fun loadMatches() {
        viewModelScope.launch(errorHandler) {
            _matches.value = Result.Loading()
            val today = LocalDate.now().toString()
            val timezone = ZoneId.systemDefault().toString()
            _matches.value = matchUseCase.getWidgetMatches(today, timezone)
        }
    }

    fun onIntent(intent: WidgetConfigureUiIntent) {
        when (intent) {
            is WidgetConfigureUiIntent.LoadMatches -> loadMatches()
        }
    }
}
